import DeviceKit
import SharedLogic
import SwiftUI
import Testing

@testable import iosApp

/// These put the real screen up in the simulator, and read it the way VoiceOver would.
/// One at a time, because they share the simulator's screen.
@MainActor
@Suite(.serialized)
struct BuildInfoViewTests {
  @Test func showsWhichBuildItIs() async throws {
    let info = BuildInfo(version: "1.2.3", number: 1_790_000_000, commit: "abcdef1234567890")
    let expected: Set = [
      "KMP Pipeline Demo",
      "Version, 1.2.3",
      "Build number, 1790000000",
      "Built at, \(info.builtAt)",
      "Commit, abcdef1",
      "Device, \(Device.current.description)",
    ]
    let screen = try await read(BuildInfoView(info: info), waitingFor: expected)
    #expect(expected.subtracting(screen) == [])
    #expect(!screen.contains("Local build"))
  }

  @Test func saysSoWhenTheBuildNumberIsNoTime() async throws {
    let info = BuildInfo(version: "1.2.3", number: 42, commit: "abcdef1")
    let expected: Set = ["Build number, 42", "Built at, Unknown"]
    let screen = try await read(BuildInfoView(info: info), waitingFor: expected)
    #expect(expected.subtracting(screen) == [])
  }

  @Test func aLocalBuildShowsNoDetails() async throws {
    let info = BuildInfo(version: "0.0.0", number: 1, commit: "")
    let expected: Set = ["KMP Pipeline Demo", "Local build"]
    let screen = try await read(BuildInfoView(info: info), waitingFor: expected)
    #expect(expected.subtracting(screen) == [])
    #expect(!screen.contains { $0.hasPrefix("Version") || $0.hasPrefix("Built at") })
  }

  /// Every text on the screen. A row is one text: the label, a comma and the value.
  private func read(_ view: some View, waitingFor expected: Set<String>) async throws -> Set<String>
  {
    try turnOnAccessibility()
    let scene = try #require(UIApplication.shared.connectedScenes.first as? UIWindowScene)
    let window = UIWindow(windowScene: scene)
    window.rootViewController = UIHostingController(rootView: view)
    window.makeKeyAndVisible()
    defer { window.isHidden = true }

    // The title and the rows don't come at the same moment, and a busy CI machine can take a while.
    let deadline = Date.now.addingTimeInterval(30)
    var texts = labels(in: window)
    while !expected.isSubset(of: texts) && Date.now < deadline {
      try await Task.sleep(for: .milliseconds(100))
      texts = labels(in: window)
    }
    return texts
  }

  private func labels(in object: NSObject) -> Set<String> {
    var found: Set<String> = []
    if let label = object.accessibilityLabel { found.insert(label) }
    for case let element as NSObject in object.accessibilityElements ?? [] {
      found.formUnion(labels(in: element))
    }
    for subview in (object as? UIView)?.subviews ?? [] {
      found.formUnion(labels(in: subview))
    }
    return found
  }

  /// SwiftUI only describes its screen while something like VoiceOver is on. Apple has no public
  /// way for a unit test to say so. This is the switch its own UI tests use. It's only in the tests,
  /// never in the app.
  private func turnOnAccessibility() throws {
    let library = dlopen("/usr/lib/libAccessibility.dylib", RTLD_NOW)
    let function = try #require(dlsym(library, "_AXSSetAutomationEnabled"))
    typealias SetEnabled = @convention(c) (Int32) -> Void
    unsafeBitCast(function, to: SetEnabled.self)(1)
  }
}
