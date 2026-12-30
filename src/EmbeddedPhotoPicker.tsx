import { requireNativeView } from 'expo';
import { forwardRef } from 'react';
import { processColor, type ProcessedColorValue } from 'react-native';

import type {
  EmbeddedPhotoPickerProps,
  EmbeddedPhotoPickerRef,
} from './ExpoEmbeddedPhotoPicker.types';

type NativeProps = Omit<EmbeddedPhotoPickerProps, 'accentColor'> & {
  accentColor?: ProcessedColorValue | null;
};

const NativeView = requireNativeView<NativeProps>('ExpoEmbeddedPhotoPicker');

/**
 * The system photo picker, inside your own layout. Give it a height.
 * Check `isAvailable()` first and fall back to a full-screen picker where it returns `false`.
 */
const EmbeddedPhotoPicker = forwardRef<EmbeddedPhotoPickerRef, EmbeddedPhotoPickerProps>(
  function EmbeddedPhotoPicker({ accentColor, ...props }, ref) {
    return (
      <NativeView
        // @ts-expect-error: the native view exposes deselect() through its ref.
        ref={ref}
        {...props}
        accentColor={accentColor == null ? undefined : processColor(accentColor)}
      />
    );
  }
);

export default EmbeddedPhotoPicker;
