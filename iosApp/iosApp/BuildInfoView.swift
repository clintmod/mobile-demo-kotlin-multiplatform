import DeviceKit
import SharedLogic
import SwiftUI

struct BuildInfoView: View {
  let info: BuildInfo

  var body: some View {
    NavigationStack {
      List {
        if info.isLocal {
          Text("Local build")
        } else {
          LabeledContent("Version", value: info.version)
          LabeledContent("Build number", value: String(info.number))
          LabeledContent("Built at", value: info.builtAt)
          LabeledContent("Commit", value: info.shortCommit)
          // The model, like "iPhone 16 Pro". iOS itself only says "iPhone".
          LabeledContent("Device", value: Device.current.description)
        }
      }
      .navigationTitle("KMP Pipeline Demo")
    }
  }
}
