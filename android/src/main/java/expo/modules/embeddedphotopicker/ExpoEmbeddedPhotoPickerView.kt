// EmbeddedPhotoPickerView is still marked experimental in androidx.photopicker 1.0.0-beta01.
@file:OptIn(androidx.photopicker.embedded.ExperimentalPhotoPickerApi::class)

package expo.modules.embeddedphotopicker

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.widget.photopicker.EmbeddedPhotoPickerFeatureInfo
import android.widget.photopicker.EmbeddedPhotoPickerProviderFactory
import android.widget.photopicker.EmbeddedPhotoPickerSession
import androidx.photopicker.embedded.EmbeddedPhotoPickerView
import expo.modules.kotlin.AppContext
import expo.modules.kotlin.viewevent.EventDispatcher
import expo.modules.kotlin.views.ExpoView
import java.util.concurrent.Executors

class ExpoEmbeddedPhotoPickerView(context: Context, appContext: AppContext) : ExpoView(context, appContext) {
  // The picker is a SurfaceView inside a ViewGroup, so let Android lay it out.
  override val shouldUseAndroidLayout = true

  private val onSelectionChange by EventDispatcher()
  private val onSelectionComplete by EventDispatcher()
  private val onError by EventDispatcher()

  var selectionLimit = 10
  var orderedSelection = false
  var mediaTypes = listOf("images", "videos")
  var accentColor: Int? = null
  var expanded = false

  private var picker: EmbeddedPhotoPickerView? = null
  private var session: EmbeddedPhotoPickerSession? = null
  /** The settings the current picker was opened with; a change opens a new one. */
  private var openedWith: String? = null

  /** Selected URIs in the order the user picked them. */
  private val order = mutableListOf<Uri>()
  private val copied = mutableMapOf<Uri, Map<String, Any?>>()
  private var pendingCopies = 0
  private val copyExecutor = Executors.newSingleThreadExecutor()

  /** Called once all props of an update are set. */
  fun applyProps() {
    // The session needs the window's host token, so wait until the view is attached.
    if (!ExpoEmbeddedPhotoPickerModule.isPickerAvailable() || !isAttachedToWindow) {
      return
    }
    val settings = "$selectionLimit|$orderedSelection|$mediaTypes|$accentColor"
    if (settings != openedWith) {
      openedWith = settings
      openPicker()
    }
    notifyExpanded(expanded)
  }

  @SuppressLint("NewApi")
  private fun notifyExpanded(value: Boolean) {
    session?.notifyPhotoPickerExpanded(value)
  }

  /** Replaces the picker with one that uses the current settings. Clears the selection. */
  @SuppressLint("NewApi")
  private fun openPicker() {
    picker?.let { removeView(it) }
    session = null
    val hadSelection = order.isNotEmpty()
    order.clear()
    copied.clear()
    if (hadSelection) {
      emitSelection()
    }

    val view = EmbeddedPhotoPickerView(context)
    view.setProvider(EmbeddedPhotoPickerProviderFactory.create(context))
    view.addEmbeddedPhotoPickerStateChangeListener(listener)
    addView(view, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    picker = view
    // Setting the feature info opens the session.
    view.setEmbeddedPhotoPickerFeatureInfo(featureInfo())
  }

  @SuppressLint("NewApi")
  private fun featureInfo(): EmbeddedPhotoPickerFeatureInfo {
    val mimeTypes = mediaTypes.mapNotNull {
      when (it) {
        "images" -> "image/*"
        "videos" -> "video/*"
        else -> null
      }
    }.ifEmpty { listOf("image/*", "video/*") }
    return EmbeddedPhotoPickerFeatureInfo.Builder()
      .setMaxSelectionLimit(selectionLimit.coerceIn(1, MediaStore.getPickImagesMaxLimit()))
      .setMimeTypes(mimeTypes)
      .setOrderedSelection(orderedSelection)
      .apply { accentColor?.let { setAccentColor(it.toLong() or 0xFF000000L and 0xFFFFFFFFL) } }
      .build()
  }

  @SuppressLint("NewApi")
  fun deselect(ids: List<String>) {
    val uris = order.filter { it.toString() in ids }
    if (uris.isEmpty()) {
      return
    }
    // Revoking from the app's side doesn't call onUriPermissionRevoked, so update here.
    session?.requestRevokeUriPermission(uris)
    order.removeAll(uris)
    uris.forEach { copied.remove(it) }
    emitSelection()
  }

  private val listener = object : EmbeddedPhotoPickerView.EmbeddedPhotoPickerStateChangeListener {
    override fun onSessionOpened(newSession: EmbeddedPhotoPickerSession) {
      session = newSession
      notifyExpanded(expanded)
    }

    override fun onSessionError(throwable: Throwable) {
      onError(mapOf("message" to "The photo picker failed: ${throwable.message}"))
    }

    override fun onUriPermissionGranted(uris: List<Uri>) {
      val added = uris.filter { it !in order }
      order.addAll(added)
      pendingCopies += added.size
      for (uri in added) {
        copyExecutor.execute {
          val record = try {
            PickedFiles.copy(context, uri)
          } catch (e: Exception) {
            post { onError(mapOf("message" to "Could not copy a picked item: ${e.message}")) }
            null
          }
          post {
            pendingCopies -= 1
            if (record != null && uri in order) {
              copied[uri] = record
            }
            if (pendingCopies == 0) {
              emitSelection()
            }
          }
        }
      }
    }

    override fun onUriPermissionRevoked(uris: List<Uri>) {
      order.removeAll(uris)
      uris.forEach { copied.remove(it) }
      if (pendingCopies == 0) {
        emitSelection()
      }
    }

    override fun onSelectionComplete() {
      onSelectionComplete(mapOf<String, Any>())
    }
  }

  private fun emitSelection() {
    onSelectionChange(mapOf("assets" to order.mapNotNull { copied[it] }))
  }

  override fun onAttachedToWindow() {
    super.onAttachedToWindow()
    // Props may have arrived before the view was attached, and the picker closes its
    // session when detached, so open a fresh one each time.
    openedWith = null
    applyProps()
  }

  override fun onDetachedFromWindow() {
    super.onDetachedFromWindow()
    session = null
  }
}
