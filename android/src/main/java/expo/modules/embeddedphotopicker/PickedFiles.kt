package expo.modules.embeddedphotopicker

import android.content.Context
import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.util.UUID

/** Copies picked media into the cache directory and describes them for JS. */
internal object PickedFiles {
  fun directory(context: Context) = File(context.cacheDir, "expo-embedded-photo-picker")

  /**
   * Copies the item now, while the app still holds the read grant: the picker revokes it
   * when the user deselects the item.
   */
  fun copy(context: Context, uri: Uri): Map<String, Any?> {
    val resolver = context.contentResolver
    var fileName: String? = null
    var fileSize: Long? = null
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use {
      if (it.moveToFirst()) {
        fileName = it.getString(0)
        fileSize = if (it.isNull(1)) null else it.getLong(1)
      }
    }
    val mimeType = resolver.getType(uri)
    val isVideo = mimeType?.startsWith("video/") == true
    // A folder per copy keeps the original file name without clashing with other picks.
    val folder = File(directory(context), UUID.randomUUID().toString()).apply { mkdirs() }
    val file = File(folder, safeName(fileName, isVideo))
    resolver.openInputStream(uri)?.use { input ->
      file.outputStream().use { output -> input.copyTo(output) }
    } ?: throw IllegalStateException("Could not open $uri")

    val (width, height, duration) = if (isVideo) videoInfo(file) else imageInfo(file)
    return mapOf(
      "id" to uri.toString(),
      "uri" to Uri.fromFile(file).toString(),
      "type" to if (isVideo) "video" else "image",
      "mimeType" to mimeType,
      "fileName" to file.name,
      "fileSize" to (fileSize ?: file.length()).toDouble(),
      "width" to width,
      "height" to height,
      "duration" to duration
    )
  }

  private fun safeName(name: String?, isVideo: Boolean): String {
    val cleaned = name?.replace(Regex("""[/\\]"""), "_")?.takeIf { it.isNotBlank() }
    return cleaned ?: if (isVideo) "video.mp4" else "image.jpg"
  }

  /** Pixel size as the image displays, with the EXIF orientation applied. */
  private fun imageInfo(file: File): Triple<Int?, Int?, Double?> {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, options)
    if (options.outWidth <= 0 || options.outHeight <= 0) {
      return Triple(null, null, null)
    }
    val rotated = try {
      when (ExifInterface(file.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
        ExifInterface.ORIENTATION_ROTATE_90, ExifInterface.ORIENTATION_ROTATE_270,
        ExifInterface.ORIENTATION_TRANSPOSE, ExifInterface.ORIENTATION_TRANSVERSE -> true
        else -> false
      }
    } catch (e: Exception) {
      false
    }
    return if (rotated) {
      Triple(options.outHeight, options.outWidth, null)
    } else {
      Triple(options.outWidth, options.outHeight, null)
    }
  }

  private fun videoInfo(file: File): Triple<Int?, Int?, Double?> {
    val retriever = MediaMetadataRetriever()
    return try {
      retriever.setDataSource(file.path)
      val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull()
      val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull()
      val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
      val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toDoubleOrNull()
      val sideways = rotation == 90 || rotation == 270
      Triple(if (sideways) height else width, if (sideways) width else height, durationMs?.div(1000))
    } catch (e: Exception) {
      Triple(null, null, null)
    } finally {
      retriever.release()
    }
  }
}
