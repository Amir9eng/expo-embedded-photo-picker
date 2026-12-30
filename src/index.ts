import ExpoEmbeddedPhotoPickerModule from './ExpoEmbeddedPhotoPickerModule';

export { default as EmbeddedPhotoPicker } from './EmbeddedPhotoPicker';
export * from './ExpoEmbeddedPhotoPicker.types';

/**
 * `true` where the embedded picker can show: iOS 17 and later, and Android 14 and later with
 * the photo picker update (SDK extension 15), which Google Play system updates deliver.
 */
export function isAvailable(): boolean {
  return ExpoEmbeddedPhotoPickerModule.isAvailable();
}
