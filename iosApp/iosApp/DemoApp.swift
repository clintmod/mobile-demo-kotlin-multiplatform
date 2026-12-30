import SharedLogic
import SwiftUI

@main
struct DemoApp: App {
  var body: some Scene {
    WindowGroup {
      BuildInfoView(info: buildInfo(from: Bundle.main.infoDictionary ?? [:]))
    }
  }
}

/// The pipeline passes the values to Xcode, which writes them in Info.plist.
func buildInfo(from info: [String: Any]) -> BuildInfo {
  BuildInfo(
    version: info["CFBundleShortVersionString"] as? String ?? "",
    number: Int64(info["CFBundleVersion"] as? String ?? "") ?? 0,
    commit: info["GitCommit"] as? String ?? ""
  )
}
