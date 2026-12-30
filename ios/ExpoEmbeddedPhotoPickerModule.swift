import ExpoModulesCore

public class ExpoEmbeddedPhotoPickerModule: Module {
  public func definition() -> ModuleDefinition {
    Name("ExpoEmbeddedPhotoPicker")

    Function("isAvailable") { () -> Bool in
      if #available(iOS 17.0, *) {
        return true
      }
      return false
    }

    View(ExpoEmbeddedPhotoPickerView.self) {
      Events("onSelectionChange", "onSelectionComplete", "onError")

      Prop("selectionLimit") { (view, limit: Int?) in
        view.setSelectionLimit(limit ?? 10)
      }

      Prop("orderedSelection") { (view, ordered: Bool?) in
        view.setOrderedSelection(ordered ?? false)
      }

      Prop("mediaTypes") { (view, types: [String]?) in
        view.setMediaTypes(types ?? ["images", "videos"])
      }

      AsyncFunction("deselect") { (view: ExpoEmbeddedPhotoPickerView, ids: [String]) in
        view.deselect(ids)
      }.runOnQueue(.main)
    }
  }
}
