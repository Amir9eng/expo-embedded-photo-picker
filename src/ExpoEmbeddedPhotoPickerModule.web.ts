import { NativeModule, registerWebModule } from 'expo';

// Browsers have no embedded photo picker.
class ExpoEmbeddedPhotoPickerModule extends NativeModule {
  isAvailable(): boolean {
    return false;
  }
}

export default registerWebModule(ExpoEmbeddedPhotoPickerModule, 'ExpoEmbeddedPhotoPicker');
