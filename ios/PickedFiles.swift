import AVFoundation
import CoreTransferable
import ImageIO
import UniformTypeIdentifiers

/// Receives the original file for a picked photo and copies it into the cache directory,
/// because the file PhotosPicker hands over is deleted when the import ends.
struct PickedImageFile: Transferable {
  let url: URL

  static var transferRepresentation: some TransferRepresentation {
    FileRepresentation(importedContentType: .image) { received in
      PickedImageFile(url: try PickedFiles.copyToCache(received.file))
    }
  }
}

/// The same for videos.
struct PickedMovieFile: Transferable {
  let url: URL

  static var transferRepresentation: some TransferRepresentation {
    FileRepresentation(importedContentType: .movie) { received in
      PickedMovieFile(url: try PickedFiles.copyToCache(received.file))
    }
  }
}

enum PickedFiles {
  static var directory: URL {
    FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0]
      .appendingPathComponent("expo-embedded-photo-picker", isDirectory: true)
  }

  static func copyToCache(_ source: URL) throws -> URL {
    try FileManager.default.createDirectory(at: directory, withIntermediateDirectories: true)
    // A folder per copy keeps the original file name without clashing with other picks.
    let folder = directory.appendingPathComponent(UUID().uuidString, isDirectory: true)
    try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
    let destination = folder.appendingPathComponent(originalName(of: source))
    try FileManager.default.copyItem(at: source, to: destination)
    return destination
  }

  /// The system sometimes hands over a copy named `IMG_0005-<UUID>.jpeg`; drop that suffix.
  static func originalName(of url: URL) -> String {
    let name = url.lastPathComponent
    let pattern = "-[0-9A-F]{8}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{12}(?=\\.[^.]+$|$)"
    return name.replacingOccurrences(of: pattern, with: "", options: [.regularExpression, .caseInsensitive])
  }

  /// The record JS gets for a copied file.
  static func asset(id: String, url: URL, isVideo: Bool) async -> [String: Any] {
    let fileSize = (try? url.resourceValues(forKeys: [.fileSizeKey]))?.fileSize
    var width: Int?
    var height: Int?
    var duration: Double?
    if isVideo {
      (width, height, duration) = await videoInfo(url)
    } else {
      (width, height) = imageSize(url)
    }
    return [
      "id": id,
      "uri": url.absoluteString,
      "type": isVideo ? "video" : "image",
      "mimeType": orNull(UTType(filenameExtension: url.pathExtension)?.preferredMIMEType),
      "fileName": url.lastPathComponent,
      "fileSize": orNull(fileSize),
      "width": orNull(width),
      "height": orNull(height),
      "duration": orNull(duration)
    ]
  }

  /// Pixel size as the image displays, with the EXIF orientation applied.
  private static func imageSize(_ url: URL) -> (Int?, Int?) {
    guard let source = CGImageSourceCreateWithURL(url as CFURL, nil),
      let properties = CGImageSourceCopyPropertiesAtIndex(source, 0, nil) as? [CFString: Any],
      let width = properties[kCGImagePropertyPixelWidth] as? Int,
      let height = properties[kCGImagePropertyPixelHeight] as? Int
    else {
      return (nil, nil)
    }
    let orientation = properties[kCGImagePropertyOrientation] as? Int ?? 1
    // Orientations 5–8 are rotated by 90°.
    return orientation >= 5 ? (height, width) : (width, height)
  }

  private static func videoInfo(_ url: URL) async -> (Int?, Int?, Double?) {
    let asset = AVURLAsset(url: url)
    let duration = try? await asset.load(.duration).seconds
    guard let track = try? await asset.loadTracks(withMediaType: .video).first,
      let (size, transform) = try? await track.load(.naturalSize, .preferredTransform)
    else {
      return (nil, nil, duration)
    }
    let rect = CGRect(origin: .zero, size: size).applying(transform)
    return (Int(abs(rect.width).rounded()), Int(abs(rect.height).rounded()), duration)
  }

  private static func orNull<T>(_ value: T?) -> Any {
    return value.map { $0 as Any } ?? NSNull()
  }
}
