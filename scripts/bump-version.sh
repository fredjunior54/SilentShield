#!/usr/bin/env bash
set -euo pipefail

fail() { printf 'Error: %s\n' "$*" >&2; exit 1; }
usage() { fail 'Usage: scripts/bump-version.sh [patch|minor|major] "type: summary" -- path [path ...]'; }

bump='patch'
case ${1:-} in patch|minor|major) bump=$1; shift ;; esac
[[ $# -ge 3 && $2 == -- ]] || usage
subject=$1
[[ $subject =~ ^(feat|fix|docs|chore|refactor):\ .+ && ${#subject} -le 72 && $subject != *$'\n'* ]] || usage
shift 2

cd "$(git rev-parse --show-toplevel)"
root=$PWD
[[ $(git branch --show-current) == main ]] || fail 'Check out main before bumping.'
head=$(git rev-parse HEAD)
origin=git@github.com:fredjunior54/SilentShield.git
[[ $(git remote get-url origin) == "$origin" && $(git remote get-url --push --all origin) == "$origin" ]] ||
    fail 'Origin must point only to SilentShield on GitHub over SSH.'

gradle=app/app/build.gradle.kts
readme=README.md
metadata=("$gradle" "$readme")
paths=("$@")
for path in "${paths[@]}"; do
    case $path in
        ''|..|../*|./*|/*|*//*|*/../*|*/..|*$'\n'*|.git|.git/*|dist|dist/*|.env*|*/.env*|*.keystore|*.jks|*.pem|*.key|*.p12|*/local.properties)
            fail "Unsupported path: $path" ;;
    esac
    [[ ! -d $path && ! -L $path ]] || fail "Select individual files: $path"
done

read_version() { sed -nE 's/^[[:space:]]*versionName = "([0-9]+\.[0-9]+\.[0-9]+)"$/\1/p'; }
read_code() { sed -nE 's/^[[:space:]]*versionCode = ([0-9]+)$/\1/p'; }
read_readme() { sed -nE 's@^<p align="center"><strong>Version ([0-9]+\.[0-9]+\.[0-9]+)</strong></p>$@\1@p'; }
export GIT_LITERAL_PATHSPECS=1
work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT
index=$work/index
GIT_INDEX_FILE=$index git read-tree "$head"
GIT_INDEX_FILE=$index git add -A -- "${paths[@]}"
selected=$(GIT_INDEX_FILE=$index git write-tree)
GIT_INDEX_FILE=$index git diff --cached --check "$head" -- "${paths[@]}"
[[ $selected != "$(git rev-parse "$head^{tree}")" ]] || { printf 'No selected changes; nothing to bump.\n'; exit 0; }

for path in "${metadata[@]}"; do
    if ! grep -Fxq -- "$path" < <(printf '%s\n' "${paths[@]}"); then
        if ! git diff --quiet "$head" -- "$path" || ! git diff --cached --quiet "$head" -- "$path" ||
            ! git ls-files --error-unmatch -- "$path" >/dev/null; then
            fail "Select or set aside changes to $path."
        fi
        paths+=("$path")
    fi
done

if git cat-file -e "$head:$gradle" 2>/dev/null; then
    current=$(git show "$head:$gradle" | read_version)
    code=$(git show "$head:$gradle" | read_code)
else
    current=0.0.0
    code=1
    [[ $bump == patch ]] || fail 'Bootstrap must use a patch bump.'
fi
[[ $current =~ ^(0|[1-9][0-9]{0,8})\.(0|[1-9][0-9]{0,8})\.(0|[1-9][0-9]{0,8})$ &&
   $code =~ ^[1-9][0-9]{0,9}$ && $code -lt 2100000000 ]] || fail 'Invalid current version.'
IFS=. read -r major minor patch <<< "$current"
case $bump in
    patch) patch=$((patch + 1)) ;;
    minor) minor=$((minor + 1)); patch=0 ;;
    major) major=$((major + 1)); minor=0; patch=0 ;;
esac
[[ $major -lt 1000000000 && $minor -lt 1000000000 && $patch -lt 1000000000 ]] || fail 'Version component overflow.'
version=$major.$minor.$patch
ref=refs/tags/v$version
if git show-ref --verify --quiet "$ref"; then fail "Local tag already exists: $ref"; fi
remote_tag=$(git ls-remote --refs origin "$ref")
[[ -z $remote_tag ]] || fail "Remote tag already exists: $ref"
remote_head=$(git ls-remote --exit-code origin refs/heads/main)
git merge-base --is-ancestor "${remote_head%%$'\t'*}" "$head" || fail 'Fetch and reconcile origin/main before bumping.'

mkdir "$work/tree"
GIT_INDEX_FILE=$index git checkout-index --all --prefix="$work/tree/"
(
    cd "$work/tree"
    [[ $(read_version < "$gradle") == "$current" && $(read_code < "$gradle") == "$code" &&
       $(read_readme < "$readme") == "$current" ]] || fail 'The selected version fields must match the current version.'
    sed -i -E "s/(versionName = )\"[^\"]+\"/\1\"$version\"/; s/(versionCode = )[0-9]+/\1$((code + 1))/" "$gradle"
    sed -i -E "s#^(<p align=\"center\"><strong>Version )[0-9.]+(</strong></p>)\$#\1${version}\2#" "$readme"
    [[ $(read_version < "$gradle") == "$version" && $(read_code < "$gradle") == "$((code + 1))" &&
       $(read_readme < "$readme") == "$version" ]] || fail 'Could not synchronize version fields.'
    cd app
    env -u SILENTSHIELD_KEYSTORE -u KEYSTORE_PASSWORD -u KEY_ALIAS -u KEY_PASSWORD \
        ./gradlew testDebugUnitTest detektDesign lint spotlessCheck assembleDebug
)

[[ $(git rev-parse HEAD) == "$head" && $(git branch --show-current) == main ]] || fail 'Checkout changed during validation.'
GIT_INDEX_FILE=$index git read-tree "$head"
GIT_INDEX_FILE=$index git add -A -- "${paths[@]}"
[[ $(GIT_INDEX_FILE=$index git write-tree) == "$selected" ]] || fail 'Selected files changed during validation.'
for path in "${metadata[@]}"; do
    cp "$work/tree/$path" "$root/$path"
done
GIT_INDEX_FILE=$index git add -A -- "${metadata[@]}"
expected=$(GIT_INDEX_FILE=$index git write-tree)
git add -A -- "${paths[@]}"
git diff --cached --check -- "${paths[@]}"
git diff --cached --name-only -- "${paths[@]}"
git commit --only -m "$subject" -- "${paths[@]}"
[[ $(git rev-parse 'HEAD^{tree}') == "$expected" ]] || fail 'The committed tree differs from the tested tree; not pushing.'
git push origin HEAD:refs/heads/main
printf 'Bumped to %s. Fred Junior can publish with scripts/publish-release.sh.\n' "$version"
