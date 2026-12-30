package expo.modules.embeddedphotopicker

import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition

class ExpoEmbeddedPhotoPickerModule : Module() {
  override fun definition() = ModuleDefinition {
    Name("ExpoEmbeddedPhotoPicker")

    Function("hello") {
      "Hello world! 👋"
    }

    View(ExpoEmbeddedPhotoPickerView::class) {
    }
  }
}
