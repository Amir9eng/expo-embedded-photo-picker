# expo-embedded-photo-picker

A photo picker that lives inside your own screen, like the gallery strip in a chat app, for Expo and React Native. **No photo library permission** on iOS or Android: the system draws the picker, and your app only gets the photos and videos the user selects.

- **`<EmbeddedPhotoPicker />`**: a view you place and size like any other. It reports the selection every time it changes, so there's no "open picker, wait, close" round trip.
- iOS uses SwiftUI's `PhotosPicker` in its inline style. Android uses the [embedded photo picker](https://developer.android.com/training/data-storage/shared/photo-picker#embedded) (`androidx.photopicker`).
- Selected items are copied into your app's cache and returned as `file://` URIs with size, dimensions, MIME type and video duration.

<p align="center">
  <img src="https://raw.githubusercontent.com/Amir9eng/expo-embedded-photo-picker/main/docs/ios-video.png" alt="Example app on iOS with the inline photo grid below and a selected 4-second video reported above it" width="200">
  &nbsp;
  <img src="https://raw.githubusercontent.com/Amir9eng/expo-embedded-photo-picker/main/docs/android-multi.png" alt="Example app on Android 17 with three photos selected in the embedded picker and shown in a strip above it" width="200">
  &nbsp;
  <img src="https://raw.githubusercontent.com/Amir9eng/expo-embedded-photo-picker/main/docs/android-ordered.png" alt="Example app on Android 17 with ordered selection, showing numbers 1 and 2 on the selected photos" width="200">
  &nbsp;
  <img src="https://raw.githubusercontent.com/Amir9eng/expo-embedded-photo-picker/main/docs/android-expanded-video.png" alt="Example app on Android 17 with the picker expanded, showing Photos and Collections tabs and a selected video" width="200">
  <br>
  <sub>The iOS 27 Simulator and the Android 17 emulator. The photos are Apple's simulator samples and generated test patterns.</sub>
</p>

```tsx
import { useRef, useState } from 'react';
import {
  EmbeddedPhotoPicker,
  EmbeddedPhotoPickerRef,
  PickedAsset,
  isAvailable,
} from 'expo-embedded-photo-picker';

export function Composer() {
  const picker = useRef<EmbeddedPhotoPickerRef>(null);
  const [assets, setAssets] = useState<PickedAsset[]>([]);

  if (!isAvailable()) {
    return <FallbackButton />; // for example expo-image-picker
  }
  return (
    <EmbeddedPhotoPicker
      ref={picker}
      style={{ height: 320 }}
      selectionLimit={5}
      onSelectionChange={(e) => setAssets(e.nativeEvent.assets)}
    />
  );
}

// Remove one from the selection, for example from your own preview strip:
await picker.current?.deselect([asset.id]);
```

## Installation

```bash
npx expo install expo-embedded-photo-picker
npx expo run:ios     # or run:android
```

Bare React Native: install [`expo`](https://docs.expo.dev/bare/installing-expo-modules/) first, then `npx pod-install`.

No permissions, Info.plist keys or config plugin are needed. It doesn't work in Expo Go.

## Platforms

|             | Where it shows                                                                                                                                                              |
| ----------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **iOS**     | iOS 17 and later. The package installs on iOS 16.4, where `isAvailable()` is `false` and the view is empty.                                                                 |
| **Android** | Android 14 and later with the photo picker update (SDK extension 15), which Google Play system updates deliver. Elsewhere `isAvailable()` is `false` and the view is empty. |
| **Web**     | Not supported: `isAvailable()` is `false` and the view is empty.                                                                                                            |

Check `isAvailable()` and show your own fallback, such as `expo-image-picker`, where it's `false`.

### Differences between the platforms

- **Changing settings.** On Android, changing `selectionLimit`, `orderedSelection`, `mediaTypes` or `accentColor` opens a new picker, which clears the selection: you get an `onSelectionChange` with no assets. On iOS the selection stays.
- **Android only:** `accentColor`, `expanded` (the full-height picker with the Photos and Collections tabs) and `onSelectionComplete` (the user tapped the picker's Done button).
- **File names.** iOS gives the original name, like `IMG_0005.jpeg`. Android gives a name made from the item's media ID, like `24.jpg`.

## API

### `<EmbeddedPhotoPicker />`

Give it a size with `style`, for example `{ flex: 1 }` or `{ height: 320 }`.

| Prop                  | Type                       | Default                |                                                                                      |
| --------------------- | -------------------------- | ---------------------- | ------------------------------------------------------------------------------------ |
| `mediaTypes`          | `('images' \| 'videos')[]` | `['images', 'videos']` | What the picker shows.                                                               |
| `selectionLimit`      | `number`                   | `10`                   | The most items the user can select. Use `1` for a single photo.                      |
| `orderedSelection`    | `boolean`                  | `false`                | Show numbers instead of checkmarks, and report assets in the order they were picked. |
| `accentColor`         | `ColorValue`               |                        | Android only.                                                                        |
| `expanded`            | `boolean`                  | `false`                | Android only: the full-height picker with albums.                                    |
| `onSelectionChange`   | `(event) => void`          |                        | `event.nativeEvent.assets` is the whole selection, once its files are copied.        |
| `onSelectionComplete` | `() => void`               |                        | Android only: the user tapped Done.                                                  |
| `onError`             | `(event) => void`          |                        | `event.nativeEvent.message`: the picker failed or a file couldn't be copied.         |

```ts
type PickedAsset = {
  id: string; // pass to deselect()
  uri: string; // file:// copy in the cache directory
  type: 'image' | 'video';
  mimeType: string | null;
  fileName: string | null;
  fileSize: number | null; // bytes
  width: number | null;
  height: number | null;
  duration: number | null; // seconds, for videos
};
```

Width and height take the photo's orientation into account.

### `ref.deselect(ids: string[]): Promise<void>`

Removes items from the selection, by `PickedAsset.id`. The picker clears their checkmarks, and `onSelectionChange` fires with what's left.

### `isAvailable(): boolean`

Whether the picker can show on this device.

## Files and privacy

The app gets access to an item only while it's selected. So the module copies each selected item into `Caches/expo-embedded-photo-picker/` (iOS) or `cacheDir/expo-embedded-photo-picker/` (Android) as soon as it's picked, and `uri` points at that copy. Move the files you keep; the system may clear the cache folder.

Large videos take a moment to copy, so `onSelectionChange` fires once the copy is done.

## Example app

```bash
git clone https://github.com/Amir9eng/expo-embedded-photo-picker && cd expo-embedded-photo-picker
npm install && cd example && npm install
npx expo run:ios     # or run:android
```

Pick photos, tap one in the strip to deselect it, and try the Single, Ordered, Videos and (on Android) Expanded switches.

## Tested

- **iOS 27.3 Simulator (iPhone 17):** several photos, deselecting from the strip, ordered selection and a 4-second video.
- **Android 17 emulator (API 37):** several photos, deselecting from the strip, ordered selection, expanded mode, a 4-second video and single selection.
- Not yet tested on real devices.

## License

MIT
