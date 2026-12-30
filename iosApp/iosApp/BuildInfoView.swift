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
        }
      }
      .navigationTitle("KMP Pipeline Demo")
    }
  }
}
