import ExpoModulesCore
import PhotosUI
import SwiftUI

/// The picker's settings and selection, shared by the Expo view and the SwiftUI picker.
@available(iOS 17.0, *)
final class PickerModel: ObservableObject {
  @Published var selection: [PhotosPickerItem] = [] {
    didSet { onSelectionChange?(selection) }
  }
  @Published var selectionLimit = 10
  @Published var orderedSelection = false
  @Published var filter: PHPickerFilter? = .any(of: [.images, .videos])

  var onSelectionChange: (([PhotosPickerItem]) -> Void)?
}

@available(iOS 17.0, *)
struct InlinePicker: View {
  @ObservedObject var model: PickerModel

  var body: some View {
    PhotosPicker(
      selection: $model.selection,
      maxSelectionCount: model.selectionLimit,
      selectionBehavior: model.orderedSelection ? .continuousAndOrdered : .continuous,
      matching: model.filter,
      preferredItemEncoding: .current,
      photoLibrary: .shared()
    ) {
      EmptyView()
    }
    .photosPickerStyle(.inline)
    // No Cancel/Add bar or toolbar: the selection is reported as it changes.
    .photosPickerDisabledCapabilities(.selectionActions)
    .photosPickerAccessoryVisibility(.hidden, edges: .all)
    .ignoresSafeArea()
  }
}

class ExpoEmbeddedPhotoPickerView: ExpoView {
  let onSelectionChange = EventDispatcher()
  let onError = EventDispatcher()

  // Typed as Any so the class itself doesn't need iOS 17.
  private var model: Any?
  private var hostingController: UIViewController?
  /// Copied assets by item identifier, so a re-sent selection doesn't copy files again.
  private var assets: [String: [String: Any]] = [:]
  private var loadGeneration = 0

  required init(appContext: AppContext? = nil) {
    super.init(appContext: appContext)
    clipsToBounds = true
    guard #available(iOS 17.0, *) else {
      return
    }
    let model = PickerModel()
    model.onSelectionChange = { [weak self] items in
      self?.selectionChanged(items)
    }
    let controller = UIHostingController(rootView: InlinePicker(model: model))
    controller.view.backgroundColor = .clear
    controller.view.frame = bounds
    controller.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
    addSubview(controller.view)
    self.model = model
    self.hostingController = controller
  }

  override func didMoveToWindow() {
    super.didMoveToWindow()
    // Attach the hosting controller to the screen's view controller so the picker gets
    // appearance and safe area updates.
    guard let controller = hostingController else {
      return
    }
    if window != nil, controller.parent == nil, let parent = parentViewController() {
      parent.addChild(controller)
      controller.didMove(toParent: parent)
    } else if window == nil, controller.parent != nil {
      controller.willMove(toParent: nil)
      controller.removeFromParent()
    }
  }

  func setSelectionLimit(_ limit: Int) {
    guard #available(iOS 17.0, *), let model = model as? PickerModel else {
      return
    }
    model.selectionLimit = max(1, limit)
  }

  func setOrderedSelection(_ ordered: Bool) {
    guard #available(iOS 17.0, *), let model = model as? PickerModel else {
      return
    }
    model.orderedSelection = ordered
  }

  func setMediaTypes(_ types: [String]) {
    guard #available(iOS 17.0, *), let model = model as? PickerModel else {
      return
    }
    var filters: [PHPickerFilter] = []
    if types.contains("images") {
      filters.append(.images)
    }
    if types.contains("videos") {
      filters.append(.videos)
    }
    model.filter = filters.isEmpty ? nil : .any(of: filters)
  }

  func deselect(_ ids: [String]) {
    guard #available(iOS 17.0, *), let model = model as? PickerModel else {
      return
    }
    let removed = Set(ids)
    model.selection.removeAll { removed.contains($0.itemIdentifier ?? "") }
  }

  @available(iOS 17.0, *)
  private func selectionChanged(_ items: [PhotosPickerItem]) {
    loadGeneration += 1
    let generation = loadGeneration
    Task { @MainActor in
      var records: [[String: Any]] = []
      for item in items {
        let id = item.itemIdentifier ?? UUID().uuidString
        if let cached = assets[id] {
          records.append(cached)
          continue
        }
        do {
          let record = try await Self.copy(item, id: id)
          assets[id] = record
          records.append(record)
        } catch {
          onError(["message": "Could not copy a picked item: \(error.localizedDescription)"])
        }
        // A newer selection replaced this one while it was loading.
        if generation != loadGeneration {
          return
        }
      }
      let selected = Set(items.compactMap(\.itemIdentifier))
      assets = assets.filter { selected.contains($0.key) }
      onSelectionChange(["assets": records])
    }
  }

  @available(iOS 17.0, *)
  private static func copy(_ item: PhotosPickerItem, id: String) async throws -> [String: Any] {
    let isVideo = item.supportedContentTypes.contains { $0.conforms(to: .movie) }
    let url: URL?
    if isVideo {
      url = try await item.loadTransferable(type: PickedMovieFile.self)?.url
    } else {
      url = try await item.loadTransferable(type: PickedImageFile.self)?.url
    }
    guard let url else {
      throw NSError(domain: "ExpoEmbeddedPhotoPicker", code: 1, userInfo: [
        NSLocalizedDescriptionKey: "The item has no file to copy"
      ])
    }
    return await PickedFiles.asset(id: id, url: url, isVideo: isVideo)
  }

  private func parentViewController() -> UIViewController? {
    var responder: UIResponder? = self
    while let next = responder?.next {
      if let controller = next as? UIViewController {
        return controller
      }
      responder = next
    }
    return nil
  }
}
