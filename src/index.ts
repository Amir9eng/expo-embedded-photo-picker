// Reexport the native module. On web, it will be resolved to ExpoEmbeddedPhotoPickerModule.web.ts
// and on native platforms to ExpoEmbeddedPhotoPickerModule.ts
export { default } from './ExpoEmbeddedPhotoPickerModule';
export { default as ExpoEmbeddedPhotoPickerView } from './ExpoEmbeddedPhotoPickerView';
export * from './ExpoEmbeddedPhotoPicker.types';
