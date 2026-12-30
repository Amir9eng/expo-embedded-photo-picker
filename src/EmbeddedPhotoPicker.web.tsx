import { forwardRef } from 'react';
import { View } from 'react-native';

import type {
  EmbeddedPhotoPickerProps,
  EmbeddedPhotoPickerRef,
} from './ExpoEmbeddedPhotoPicker.types';

// The web has no embedded photo picker; render an empty box of the same size.
const EmbeddedPhotoPicker = forwardRef<EmbeddedPhotoPickerRef, EmbeddedPhotoPickerProps>(
  function EmbeddedPhotoPicker({ style }, _ref) {
    return <View style={style} />;
  }
);

export default EmbeddedPhotoPicker;
