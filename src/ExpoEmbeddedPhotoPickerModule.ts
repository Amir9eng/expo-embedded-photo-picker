import { NativeModule, requireNativeModule } from 'expo';

declare class ExpoEmbeddedPhotoPickerModule extends NativeModule {
  isAvailable(): boolean;
}

export default requireNativeModule<ExpoEmbeddedPhotoPickerModule>('ExpoEmbeddedPhotoPicker');
