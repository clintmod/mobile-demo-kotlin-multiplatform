import Testing

@testable import iosApp

/// The shared code has its own tests. These check that the values get from Info.plist to it.
struct BuildInfoTests {
  @Test func readsWhatThePipelinePassed() {
    let info = buildInfo(from: [
      "CFBundleShortVersionString": "1.2.3",
      "CFBundleVersion": "1790000000",
      "GitCommit": "abcdef1234567890",
    ])
    #expect(info.version == "1.2.3")
    #expect(info.builtAt == "2026-09-21T14:13:20Z")
    #expect(info.shortCommit == "abcdef1")
  }

  @Test func aBuildWithoutACommitIsLocal() {
    #expect(buildInfo(from: ["CFBundleVersion": "1", "GitCommit": ""]).isLocal)
    #expect(buildInfo(from: [:]).isLocal)
  }
}
