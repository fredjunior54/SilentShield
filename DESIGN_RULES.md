# SilentShield Android Design Rules

## Platform and anchor

Use Material You (Android Expressive), as in LocalBell, for this phone-first Android 14+ app. Use fixed Catppuccin Mocha in both system modes; wallpaper colors must not override the brand palette. Use balanced density and standard Material component feedback.

## Theme tokens

- `Color.kt`: Use Catppuccin Mocha Base and Mantle for backgrounds, Text for content, Mauve for primary actions, and Red for errors. Use Text for “Silent” and the named Mocha Blue token for “Shield” in the wordmark. Use Material color roles and theme tokens, not inline colors.
- `Type.kt`: Use Material roles with the Android system sans-serif family and the 12, 14, 16, 22, 28, 32, and 48 sp scale.
- `Shape.kt`: Use the five Material shape roles at 4, 8, 12, 16, and 28 dp.
- `Spacing.kt`: Use the 4 dp spacing grid, named artwork bounds, and a minimum 48 dp touch target.
- `Theme.kt`: Provide the shared tokens and use standard Material motion.

## Components

- Keep the logo centered above the blocking switch. Give setting rows the full content width, with a leading icon and label on the left and the control on the right. Make the entire switch row interactive.
- Use Material Symbols Outlined for icons. Use a Material dialog for About, icon buttons in the app bar, and text buttons in the dialog.
- Avoid decorative gradients, arbitrary dimensions, infinite decorative motion, and filler copy. Keep visible text and accessibility labels in English resources.
- Preserve edge-to-edge insets, contrast, and predictive back. Verify the fixed palette in both system modes.

## Verification

Run `cd app && ./gradlew detektDesign lint spotlessCheck testDebugUnitTest`. Run the token audit before UI work and the UI audit after screen changes.
