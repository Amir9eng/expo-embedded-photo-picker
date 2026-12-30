package expo.modules.embeddedphotopicker

import android.os.Build
import android.os.ext.SdkExtensions
import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition

class ExpoEmbeddedPhotoPickerModule : Module() {
  companion object {
    /** The embedded picker needs Android 14 with the photo picker's SDK extension 15. */
    fun isPickerAvailable(): Boolean =
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
        SdkExtensions.getExtensionVersion(Build.VERSION_CODES.UPSIDE_DOWN_CAKE) >= 15
  }

  override fun definition() = ModuleDefinition {
    Name("ExpoEmbeddedPhotoPicker")

    Function("isAvailable") {
      isPickerAvailable()
    }

    View(ExpoEmbeddedPhotoPickerView::class) {
      Events("onSelectionChange", "onSelectionComplete", "onError")

      Prop("selectionLimit") { view: ExpoEmbeddedPhotoPickerView, limit: Int? ->
        view.selectionLimit = limit ?: 10
      }

      Prop("orderedSelection") { view: ExpoEmbeddedPhotoPickerView, ordered: Boolean? ->
        view.orderedSelection = ordered ?: false
      }

      Prop("mediaTypes") { view: ExpoEmbeddedPhotoPickerView, types: List<String>? ->
        view.mediaTypes = types ?: listOf("images", "videos")
      }

      Prop("accentColor") { view: ExpoEmbeddedPhotoPickerView, color: Int? ->
        view.accentColor = color
      }

      Prop("expanded") { view: ExpoEmbeddedPhotoPickerView, expanded: Boolean? ->
        view.expanded = expanded ?: false
      }

      OnViewDidUpdateProps { view: ExpoEmbeddedPhotoPickerView ->
        view.applyProps()
      }

      AsyncFunction("deselect") { view: ExpoEmbeddedPhotoPickerView, ids: List<String> ->
        view.deselect(ids)
      }.runOnQueue(expo.modules.kotlin.functions.Queues.MAIN)
    }
  }
}
