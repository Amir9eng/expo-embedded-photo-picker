import {
  EmbeddedPhotoPicker,
  isAvailable,
  type EmbeddedPhotoPickerRef,
  type MediaType,
  type PickedAsset,
} from 'expo-embedded-photo-picker';
import { useRef, useState } from 'react';
import {
  Image,
  Platform,
  Pressable,
  ScrollView,
  StatusBar,
  StyleSheet,
  Switch,
  Text,
  View,
} from 'react-native';

export default function App() {
  const picker = useRef<EmbeddedPhotoPickerRef>(null);
  const [assets, setAssets] = useState<PickedAsset[]>([]);
  const [log, setLog] = useState<string[]>([]);
  const [single, setSingle] = useState(false);
  const [ordered, setOrdered] = useState(false);
  const [videos, setVideos] = useState(true);
  const [expanded, setExpanded] = useState(false);

  const mediaTypes: MediaType[] = videos ? ['images', 'videos'] : ['images'];
  const addLog = (line: string) => setLog((lines) => [line, ...lines].slice(0, 6));

  return (
    <View style={styles.container}>
      <View style={styles.top}>
        <Text style={styles.header}>expo-embedded-photo-picker</Text>
        <Text style={styles.hint}>isAvailable(): {String(isAvailable())}</Text>

        <View style={styles.options}>
          <Option label="Single" value={single} onChange={setSingle} />
          <Option label="Ordered" value={ordered} onChange={setOrdered} />
          <Option label="Videos" value={videos} onChange={setVideos} />
          {Platform.OS === 'android' ? (
            <Option label="Expanded" value={expanded} onChange={setExpanded} />
          ) : null}
        </View>

        <Text style={styles.bold}>
          Selected: {assets.length}
          {assets.length ? '  (tap one to remove it)' : ''}
        </Text>
        <ScrollView horizontal style={styles.strip} contentContainerStyle={styles.stripContent}>
          {assets.map((asset, index) => (
            <Pressable key={asset.id} onPress={() => picker.current?.deselect([asset.id])}>
              <Image source={{ uri: asset.uri }} style={styles.thumb} />
              <Text style={styles.badge}>
                {ordered ? index + 1 : asset.type === 'video' ? '▶' : ''}
              </Text>
            </Pressable>
          ))}
        </ScrollView>
        {assets[0] ? (
          <Text style={styles.hint} numberOfLines={2}>
            {assets[0].fileName} · {assets[0].width}×{assets[0].height} ·{' '}
            {Math.round((assets[0].fileSize ?? 0) / 1024)} KB · {assets[0].mimeType}
            {assets[0].duration ? ` · ${assets[0].duration.toFixed(1)} s` : ''}
          </Text>
        ) : null}
        {log.map((line, index) => (
          <Text key={index} style={styles.log}>
            {line}
          </Text>
        ))}
      </View>

      <EmbeddedPhotoPicker
        ref={picker}
        style={styles.picker}
        mediaTypes={mediaTypes}
        selectionLimit={single ? 1 : 10}
        orderedSelection={ordered}
        expanded={expanded}
        accentColor="#1f6feb"
        onSelectionChange={({ nativeEvent }) => {
          setAssets(nativeEvent.assets);
          addLog(`onSelectionChange: ${nativeEvent.assets.length} selected`);
        }}
        onSelectionComplete={() => addLog('onSelectionComplete')}
        onError={({ nativeEvent }) => addLog(`onError: ${nativeEvent.message}`)}
      />
      <StatusBar barStyle="dark-content" />
    </View>
  );
}

function Option({
  label,
  value,
  onChange,
}: {
  label: string;
  value: boolean;
  onChange: (value: boolean) => void;
}) {
  return (
    <View style={styles.option}>
      <Text>{label}</Text>
      <Switch value={value} onValueChange={onChange} />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#fff' },
  top: { paddingHorizontal: 16, paddingTop: 60, gap: 6 },
  header: { fontSize: 22, fontWeight: '600' },
  hint: { color: '#666' },
  bold: { fontWeight: '600', marginTop: 4 },
  options: { flexDirection: 'row', flexWrap: 'wrap', gap: 12 },
  option: { flexDirection: 'row', alignItems: 'center', gap: 4 },
  strip: { flexGrow: 0, minHeight: 72 },
  stripContent: { gap: 6 },
  thumb: { width: 72, height: 72, borderRadius: 8, backgroundColor: '#eee' },
  badge: {
    position: 'absolute',
    right: 4,
    top: 4,
    color: '#fff',
    fontWeight: '700',
    textShadowColor: '#000',
    textShadowRadius: 3,
  },
  log: { fontSize: 12, color: '#444' },
  picker: { flex: 1, marginTop: 8 },
});
