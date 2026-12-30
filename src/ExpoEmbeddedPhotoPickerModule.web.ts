import { registerWebModule, NativeModule } from 'expo';

// ExpoEmbeddedPhotoPickerModule is not available on the web platform.
class ExpoEmbeddedPhotoPickerModule extends NativeModule<{}> {}

export default registerWebModule(ExpoEmbeddedPhotoPickerModule, 'ExpoEmbeddedPhotoPickerModule');
