# Changelog

## 0.1.0

First release.

- `<EmbeddedPhotoPicker />`: a photo and video picker inside your own screen, with no photo library permission. SwiftUI `PhotosPicker` in its inline style on iOS 17 and later; the Android embedded photo picker on Android 14 and later with SDK extension 15.
- `onSelectionChange` with the whole selection as cached `file://` copies, with size, dimensions, MIME type and video duration.
- `selectionLimit`, `mediaTypes` and `orderedSelection` on both platforms; `accentColor`, `expanded` and `onSelectionComplete` on Android.
- `deselect(ids)` through a ref, and `isAvailable()`.
