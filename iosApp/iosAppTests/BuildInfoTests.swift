import Foundation
import Testing

@testable import iosApp

/// The shared code has its own tests. These call it from Swift, so they fail if the values don't get
/// from Info.plist to Kotlin, or the answers don't get back.
struct BuildInfoTests {
  @Test func readsWhatThePipelinePassed() {
    let info = buildInfo(from: [
      "CFBundleShortVersionString": "1.2.3",
      "CFBundleVersion": "1790000000",
      "GitCommit": "abcdef1234567890",
    ])
    #expect(!info.isLocal)
    #expect(info.version == "1.2.3")
    #expect(info.number == 1_790_000_000)
    #expect(info.shortCommit == "abcdef1")
  }

  /// Apple's own date code works out what the shared Kotlin code should say.
  @Test func theBuildTimeIsInTheTimeZoneOfThePhone() {
    let expected = DateFormatter()
    expected.locale = Locale(identifier: "en_US_POSIX")
    expected.dateFormat = "d MMM yyyy, HH:mm '(UTC'xxx')'"

    let info = buildInfo(from: ["CFBundleVersion": "1790000000", "GitCommit": "abcdef1"])
    #expect(info.builtAt == expected.string(from: Date(timeIntervalSince1970: 1_790_000_000)))
  }

  @Test(arguments: ["", "1.2.3", "abc", "99999999999999999999"])
  func aBuildNumberThatIsNoNumberHasNoBuildTime(number: String) {
    let info = buildInfo(from: ["CFBundleVersion": number, "GitCommit": "abcdef1"])
    #expect(info.number == 0)
    #expect(info.builtAt == "Unknown")
  }

  @Test func aBuildWithoutACommitIsLocal() {
    #expect(buildInfo(from: ["CFBundleVersion": "1", "GitCommit": ""]).isLocal)
    #expect(buildInfo(from: [:]).isLocal)
  }

  @Test func valuesOfTheWrongTypeCountAsMissing() {
    let info = buildInfo(from: [
      "CFBundleShortVersionString": 1,
      "CFBundleVersion": 1,
      "GitCommit": 1,
    ])
    #expect(info.version == "")
    #expect(info.number == 0)
    #expect(info.isLocal)
  }
}
