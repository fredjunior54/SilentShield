#!/usr/bin/env bash
set -euo pipefail

fail() { printf 'Error: %s\n' "$*" >&2; exit 1; }
status() { printf '%s\n' "$*" >&2; }

upload_apk() (
    set +x
    local endpoint=$1 path=$2 token response
    token=$(gh auth token --hostname github.com) || fail 'Could not obtain GitHub authorization.'
    [[ -n $token && $token != *$'\n'* && $token != *$'\r'* ]] || fail 'Invalid GitHub authorization.'
    response=$(curl -q --http1.1 --proto '=https' --connect-timeout 10 --max-time 900 \
        --progress-bar --show-error --fail --output /dev/null --write-out '%{http_code}' \
        --header @- --header 'Expect:' --header 'Content-Type: application/vnd.android.package-archive' \
        --data-binary "@$path" "$endpoint?name=${path##*/}" <<< "Authorization: Bearer $token") || return 1
    [[ $response == 201 ]]
)

build_signed_apk() (
    local source=$1 signing_dir aliases
    local -a keys
    signing_dir=${ANDROID_SIGNING_DIR:-"$HOME/ansible-Arch-Linux/android-signing"}
    case $signing_dir in
        \$HOME/*) signing_dir=$HOME/${signing_dir#\$HOME/} ;;
    esac
    if [[ -z ${SILENTSHIELD_KEYSTORE:-} ]]; then
        [[ -d $signing_dir ]] || fail 'Set ANDROID_SIGNING_DIR to the local signing directory.'
        shopt -s nullglob
        keys=("$signing_dir"/*.jks "$signing_dir"/*.keystore "$signing_dir"/*.p12)
        [[ ${#keys[@]} -eq 1 ]] || fail 'Expected exactly one .jks, .keystore, or .p12 in ANDROID_SIGNING_DIR.'
        SILENTSHIELD_KEYSTORE=${keys[0]}
    fi
    [[ -f $SILENTSHIELD_KEYSTORE && -r $SILENTSHIELD_KEYSTORE ]] || fail 'The signing keystore is not readable.'
    SILENTSHIELD_KEYSTORE=$(realpath -- "$SILENTSHIELD_KEYSTORE")
    if [[ -z ${KEYSTORE_PASSWORD:-} && -r $signing_dir/release-password ]]; then
        KEYSTORE_PASSWORD=$(<"$signing_dir/release-password")
    fi
    [[ -n ${KEYSTORE_PASSWORD:-} ]] || fail 'Provide KEYSTORE_PASSWORD or the local release-password file.'
    export SILENTSHIELD_KEYSTORE KEYSTORE_PASSWORD

    if [[ -z ${KEY_ALIAS:-} ]]; then
        aliases=$(keytool -J-Duser.language=en -J-Duser.country=US -list -keystore "$SILENTSHIELD_KEYSTORE" \
            -storepass:env KEYSTORE_PASSWORD 2>/dev/null | sed -nE 's/^([^,]+),.*PrivateKeyEntry.*/\1/p') ||
            fail 'Could not unlock the keystore; check the local signing configuration.'
        [[ -n $aliases && $aliases != *$'\n'* ]] || fail 'Set KEY_ALIAS when the keystore does not have exactly one private key.'
        KEY_ALIAS=$aliases
    fi
    export KEY_ALIAS KEY_PASSWORD=${KEY_PASSWORD:-$KEYSTORE_PASSWORD}
    cd "$source/app"
    ./gradlew assembleRelease --no-daemon
)

[[ $# == 0 ]] || fail 'Usage: scripts/publish-release.sh'
cd "$(git rev-parse --show-toplevel)"
root=$PWD
repo=fredjunior54/SilentShield
origin=git@github.com:$repo.git
[[ $(git remote get-url origin) == "$origin" && $(git remote get-url --push --all origin) == "$origin" ]] ||
    fail 'Origin must point only to SilentShield on GitHub over SSH.'
# Publish the latest pushed snapshot, not the caller's checkout or uncommitted files.
git fetch --no-tags origin refs/heads/main
commit=$(git rev-parse 'FETCH_HEAD^{commit}')
metadata=$(git show "$commit:app/app/build.gradle.kts")
version=$(sed -nE 's/^[[:space:]]*versionName = "([0-9]+\.[0-9]+\.[0-9]+)"$/\1/p' <<< "$metadata")
code=$(sed -nE 's/^[[:space:]]*versionCode = ([0-9]+)$/\1/p' <<< "$metadata")
[[ $version =~ ^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$ && $code =~ ^[1-9][0-9]*$ ]] ||
    fail 'origin/main does not contain valid Android version fields.'
tag=v$version
ref=refs/tags/$tag
apk=silentshield-$version.apk
api() { gh api --hostname github.com "$@"; }

lookup_release() {
    api --paginate --slurp "repos/$repo/releases?per_page=100" |
        jq -ce --arg tag "$tag" '
            if type != "array" or any(.[]; type != "array") then error("Unexpected release list")
            else [.[][] | select(.tag_name == $tag)] |
                if length > 1 then error("Multiple releases match the tag") else first // {} end
            end'
}
exit_if_published() {
    if jq -e '.draft == false' <<< "$release" >/dev/null; then
        local url
        url=$(jq -er '.html_url' <<< "$release") || fail 'Published release has no URL.'
        printf '%s is already published: %s\n' "$tag" "$url"
        exit 0
    fi
}
release=$(lookup_release) || fail 'Could not check GitHub release state.'
exit_if_published

cache=$(git rev-parse --absolute-git-dir)/silentshield-releases
mkdir -p "$cache"
exec 9>"$cache/lock"
flock -n 9 || fail 'Another publication is in progress.'
release=$(lookup_release) || fail 'Could not check GitHub release state.'
exit_if_published
id=$(jq -r '.id // empty' <<< "$release")
if [[ $release != '{}' ]]; then
    jq -e '.draft == true and .prerelease == false' <<< "$release" >/dev/null &&
        [[ $id =~ ^[0-9]+$ ]] || fail 'Unexpected release metadata.'
fi

remote=$(git ls-remote origin "$ref" "$ref^{}")
if [[ -n $remote ]]; then
    target=$(awk -v ref="$ref" '$2 == ref { direct = $1 } $2 == ref "^{}" { peeled = $1 } END { print (peeled ? peeled : direct) }' <<< "$remote")
    [[ $target == "$commit" ]] || fail 'Remote tag points to another commit.'
fi
if git show-ref --verify --quiet "$ref"; then
    [[ $(git rev-parse "$ref^{commit}") == "$commit" ]] || fail 'Local tag points to another commit.'
fi

sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
retained=$cache/$tag
if [[ ! -e $retained ]]; then
    jq -e '(.assets // []) | length == 0' <<< "$release" >/dev/null ||
        fail 'Recover the retained APK before retrying a draft that already has assets.'
    [[ -d $sdk ]] || fail 'Set ANDROID_HOME to the Android SDK.'
    shopt -s nullglob
    signers=("$sdk"/build-tools/*/apksigner)
    [[ ${#signers[@]} -gt 0 ]] || fail 'Install Android SDK build tools.'
    signer=$(printf '%s\n' "${signers[@]}" | sort -V | tail -n 1)
    aapt=${signer%/*}/aapt
    [[ -x $signer && -x $aapt ]] || fail 'Android SDK signing or inspection tool is not executable.'

    work=$(mktemp -d "$cache/work.XXXXXXXX")
    trap 'rm -rf -- "$work"' EXIT
    mkdir "$work/source" "$work/verified"
    git archive "$commit" | tar -x -C "$work/source"
    status "Building the signed APK for $tag ($commit)."
    build_signed_apk "$work/source"
    built=$work/source/app/app/build/outputs/apk/release/app-release.apk
    [[ -f $built ]] || fail 'Gradle did not produce the signed APK.'
    "$signer" verify "$built"
    package=$("$aapt" dump badging "$built")
    expected="package: name='io.github.fredjunior54.silentshield' versionCode='$code' versionName='$version'"
    [[ $package == "$expected"* ]] || fail 'APK package or version does not match the release commit.'
    cp "$built" "$work/verified/$apk"
    printf '%s\n' "$commit" > "$work/verified/commit"
    (cd "$work/verified" && sha256sum -- "$apk" > SHA256SUMS)
    mv -T "$work/verified" "$retained"
else
    status "Reusing the verified APK for $tag."
fi
[[ -d $retained && ! -L $retained && -f $retained/commit && -f $retained/SHA256SUMS &&
   -f $retained/$apk && ! -L $retained/$apk && $(<"$retained/commit") == "$commit" ]] ||
    fail 'Retained APK does not belong to the selected commit.'
checksum=$(cd "$retained" && sha256sum -- "$apk")
[[ $checksum == "$(<"$retained/SHA256SUMS")" ]] || fail 'Retained APK checksum mismatch.'
digest=sha256:${checksum%% *}

matches() {
    jq -e --arg tag "$tag" --arg name "$apk" --arg digest "$digest" '
        .tag_name == $tag and .prerelease == false and (.assets | length <= 1) and
        all(.assets[]; .name == $name and .state == "uploaded" and .digest == $digest)
    ' >/dev/null
}
if [[ -n $id ]]; then matches <<< "$release" || fail 'Draft contains unexpected assets.'; fi

mkdir -p dist
[[ ! -L dist ]] || fail 'dist must be a regular directory.'
for old in "$root"/dist/silentshield-*.apk; do
    name=${old##*/}
    if [[ $name =~ ^silentshield-[0-9]+\.[0-9]+\.[0-9]+\.apk$ && $name != "$apk" ]]; then
        [[ -f $old && ! -L $old ]] || fail "Unexpected artifact path: $old"
        rm -- "$old"
    fi
done
scratch=$(mktemp "$root/dist/.apk.XXXXXXXX")
cp "$retained/$apk" "$scratch"
mv -T "$scratch" "$root/dist/$apk"

if [[ -z $remote ]]; then
    if ! git show-ref --verify --quiet "$ref"; then git tag -a "$tag" "$commit" -m "Release $tag"; fi
    git push origin "$ref:$ref"
fi
if [[ -z $id ]]; then
    status "Creating release draft $tag."
    release=$(api --method POST "repos/$repo/releases" -f "tag_name=$tag" -f "target_commitish=$commit" \
        -F draft=true -F generate_release_notes=true)
    id=$(jq -er --arg tag "$tag" 'select(.draft == true and .tag_name == $tag) | .id' <<< "$release")
    [[ $id =~ ^[0-9]+$ ]] || fail 'Unexpected draft ID.'
    matches <<< "$release" || fail 'Draft contains unexpected assets.'
fi
endpoint="https://uploads.github.com/repos/$repo/releases/$id/assets"
[[ $(jq -er .upload_url <<< "$release") == "$endpoint{?name,label}" ]] || fail 'Unexpected upload URL.'
if jq -e '.assets | length == 0' <<< "$release" >/dev/null; then
    status "Uploading $apk ($(stat -c '%s' -- "$retained/$apk") bytes)."
    upload_apk "$endpoint" "$retained/$apk" ||
        fail "Upload failed for $tag. Rerun the publisher to resume the draft."
    status "GitHub accepted $apk."
fi

release=$(api "repos/$repo/releases/$id")
if ! matches <<< "$release" || ! jq -e '.draft == true and (.assets | length == 1)' <<< "$release" >/dev/null; then
    fail 'Draft must contain exactly one APK with the expected checksum.'
fi
status "Publishing $tag."
api --method PATCH "repos/$repo/releases/$id" -F draft=false -f make_latest=true >/dev/null
release=$(api "repos/$repo/releases/$id")
if ! matches <<< "$release" || ! jq -e '.draft == false and (.assets | length == 1)' <<< "$release" >/dev/null; then
    fail 'Public release could not be verified.'
fi
jq -er .html_url <<< "$release"

serial=${SILENTSHIELD_ADB_WIFI_DEVICE:-}
if [[ -n $serial ]]; then
    adb=$sdk/platform-tools/adb
    if [[ ! -x $adb ]] || ! timeout 15 "$adb" -s "$serial" get-state >/dev/null 2>&1 9>&- ||
        ! timeout 120 "$adb" -s "$serial" install -r "$retained/$apk" 9>&-; then
        status 'The release is public; the Wi-Fi ADB installation did not complete.'
    fi
fi
