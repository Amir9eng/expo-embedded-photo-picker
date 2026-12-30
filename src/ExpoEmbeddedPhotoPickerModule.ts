import { NativeModule, requireNativeModule } from 'expo';

declare class ExpoEmbeddedPhotoPickerModule extends NativeModule<{}> {
  hello(): string;
}

export default requireNativeModule<ExpoEmbeddedPhotoPickerModule>('ExpoEmbeddedPhotoPicker');
