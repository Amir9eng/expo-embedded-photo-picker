import type { ColorValue, StyleProp, ViewStyle } from 'react-native';

export type MediaType = 'images' | 'videos';

/** A photo or video the user selected, copied into the app's cache directory. */
export type PickedAsset = {
  /** Identifies the item while it's selected. Pass it to `deselect()`. */
  id: string;
  /** A `file://` copy in the cache directory, yours to keep or move. */
  uri: string;
  type: 'image' | 'video';
  mimeType: string | null;
  fileName: string | null;
  /** In bytes. */
  fileSize: number | null;
  width: number | null;
  height: number | null;
  /** In seconds, for videos. */
  duration: number | null;
};

export type SelectionChangeEvent = {
  /** The whole selection, in the order the user selected it. */
  assets: PickedAsset[];
};

export type PickerErrorEvent = {
  message: string;
};

export type EmbeddedPhotoPickerProps = {
  style?: StyleProp<ViewStyle>;
  /**
   * What the picker shows.
   * @default ['images', 'videos']
   */
  mediaTypes?: MediaType[];
  /**
   * The most items the user can select. Use 1 for a single photo.
   * @default 10
   */
  selectionLimit?: number;
  /**
   * Show the selection order as numbers (1, 2, 3) instead of checkmarks, and report assets
   * in that order.
   * @default false
   */
  orderedSelection?: boolean;
  /** Android only: the picker's accent color. */
  accentColor?: ColorValue;
  /**
   * Android only: show the picker expanded (full height, with albums) instead of the
   * collapsed photo grid.
   * @default false
   */
  expanded?: boolean;
  /** Called with the whole selection every time it changes, once the files are copied. */
  onSelectionChange?: (event: { nativeEvent: SelectionChangeEvent }) => void;
  /** Android only: the user tapped the picker's "Done" button. */
  onSelectionComplete?: () => void;
  /** The picker failed to load or a file couldn't be copied. */
  onError?: (event: { nativeEvent: PickerErrorEvent }) => void;
};

/** Call these through a ref to the picker. */
export type EmbeddedPhotoPickerRef = {
  /** Removes items from the selection, by `PickedAsset.id`. */
  deselect(ids: string[]): Promise<void>;
};
