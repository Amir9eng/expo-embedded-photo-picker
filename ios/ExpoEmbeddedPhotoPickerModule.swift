import ExpoModulesCore

public class ExpoEmbeddedPhotoPickerModule: Module {
  public func definition() -> ModuleDefinition {
    Name("ExpoEmbeddedPhotoPicker")

    Function("hello") {
      return "Hello world! 👋"
    }

    View(ExpoEmbeddedPhotoPickerView.self) {
    }
  }
}
