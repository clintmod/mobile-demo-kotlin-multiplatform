# mobile-demo-kotlin-multiplatform

A tiny Kotlin Multiplatform app that ships through the same pipelines as [the Flutter one](https://github.com/clintmod/mobile-demo-flutter). They're in [mobile-workflows](https://github.com/clintmod/mobile-workflows).

The app shows its own version, build number and commit, so you can trace what's on the phone back to the code. The logic is shared Kotlin, and each platform has its own screen.

| Folder | What's in it |
|---|---|
| [sharedLogic](sharedLogic) | The shared Kotlin code and its tests |
| [androidApp](androidApp) | The Android app, in Jetpack Compose |
| [iosApp](iosApp) | The iOS app, in SwiftUI. Xcode runs Gradle to build the shared code, so there's no CocoaPods |

That's the layout [Kotlin recommends](https://kotlinlang.org/docs/multiplatform/multiplatform-project-recommended-structure.html) for apps with native screens. Since version 9, the Android Gradle plugin needs the Android app in a module of its own.

| File | When it runs |
|---|---|
| [check.yml](.github/workflows/check.yml) | Every pull request, and again on `main` after the merge |
| [release.yml](.github/workflows/release.yml) | When someone tags `main` with a version, like `v1.0.0` |
| [test-pipelines.yml](.github/workflows/test-pipelines.yml) | Before a change to the shared pipelines merges. `mise run test-release` in that repo starts it |

What this app keeps for itself: its ID, in `Appfile`, where its certificates live, in `Matchfile`, and the lines in [build.gradle.kts](androidApp/build.gradle.kts) that read the version and the signing key. Its [Fastfile](fastlane/Fastfile) is two lines.

## Trying it

```sh
mise install       # Ruby and Java, at the versions this app uses
mise run setup     # gems
mise run check     # what a pull request runs: format, lint, tests and a debug build of each app
```

[mise](https://mise.jdx.dev) installs the tools and runs the tasks. Both are in [mise.toml](mise.toml). It can't install Xcode. The version CI uses is in [.xcode-version](.xcode-version).

To run the Android app, use `./gradlew :androidApp:installDebug`. For the iOS app, open `iosApp/iosApp.xcodeproj`. Xcode doesn't see the Java that mise installs, so it needs one installed for the whole Mac.

**Kotlin stays on 2.4 for now.** Kotlin 2.5 can't build for iOS on an Intel Mac. CI runs on Apple Silicon, so this only matters on a laptop.

Every library is pinned, with a checksum, and so is Kotlin's compiler for iOS. After an update to Gradle, Kotlin or the Android plugin, run `mise run checksums` on a Mac, or the build will refuse the new files.

## Releasing

`mise run release v1.0.0` tags `main`, and the tag starts the release. The tag is the version, so there's no file to raise first.

Both platforms get the same version and build number. After the scan, iOS waits for someone to approve the `beta` environment, then goes to TestFlight. **Android stops after the scan,** because this app has no Play listing.
