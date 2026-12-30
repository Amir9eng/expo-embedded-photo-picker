import { requireNativeView } from 'expo';
import * as React from 'react';

import { ExpoEmbeddedPhotoPickerViewProps } from './ExpoEmbeddedPhotoPicker.types';

const NativeView: React.ComponentType<ExpoEmbeddedPhotoPickerViewProps> = requireNativeView('ExpoEmbeddedPhotoPicker');

export default function ExpoEmbeddedPhotoPickerView(props: ExpoEmbeddedPhotoPickerViewProps) {
  return <NativeView {...props} />;
}
