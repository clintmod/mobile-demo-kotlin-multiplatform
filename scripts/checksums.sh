#!/usr/bin/env bash
# Records the checksum of every library and build plugin, and of Kotlin's compiler for iOS. Gradle
# then refuses any file that doesn't match. Run it on a Mac after changing a Gradle, Kotlin or
# Android version, and check the diff: only what you updated should change.
set -euo pipefail
cd "$(dirname "$0")/.."

[ "$(uname)" = Darwin ] || { echo "Run this on a Mac, or the iOS files would be missing" >&2; exit 1; }

file=gradle/verification-metadata.xml
rm -f "$file"

# Gradle skips files it already has cached details for, so start with empty caches, for Kotlin's iOS
# compiler too. That means downloading everything again, about 2 GB.
caches=$(mktemp -d)
export GRADLE_USER_HOME="$caches/gradle" KONAN_DATA_DIR="$caches/konan"
# What's built with one copy of Kotlin's iOS compiler can't be used with another, so clean up on both sides.
delete_builds() { rm -rf androidApp/build sharedLogic/build; }
trap 'delete_builds; rm -rf "${caches:?}"' EXIT
delete_builds

./gradlew --no-daemon --write-verification-metadata sha256 \
  testAndroidHostTest :androidApp:lintDebug :androidApp:testDebugUnitTest :androidApp:assembleDebug :androidApp:bundleRelease \
  linkDebugTestIosX64 linkDebugTestIosSimulatorArm64 linkReleaseFrameworkIosArm64

# add_file GROUP NAME FILE REPOSITORY: downloads a file that Gradle didn't need here, and records it.
add_file() {
  local group=$1 name=$2 artifact=$3 repository=$4 version sum
  grep -q "\"$artifact\"" "$file" && return
  version=$(version_of "$name")
  sum=$(curl -fsSL "$repository/${group//.//}/$name/$version/$artifact" | shasum -a 256 | cut -d' ' -f1)
  NAME=$name ARTIFACT=$artifact SUM=$sum perl -0pi -e \
    's|(<component group="[^"]*" name="$ENV{NAME}"[^>]*>\n)|$1         <artifact name="$ENV{ARTIFACT}">\n            <sha256 value="$ENV{SUM}" origin="Downloaded by scripts/checksums.sh"/>\n         </artifact>\n|' "$file"
  grep -q "\"$artifact\"" "$file" || { echo "Couldn't add $artifact to $file" >&2; exit 1; }
}

version_of() { sed -nE "s/.*name=\"$1\" version=\"([^\"]+)\".*/\1/p" "$file"; }

# These two are a different file on each kind of computer, and Gradle only saw this one's. Add the
# others, so the same list works on any Mac and in CI.
for os in linux osx; do
  add_file com.android.tools.build aapt2 "aapt2-$(version_of aapt2)-$os.jar" https://dl.google.com/dl/android/maven2
done
for mac in macos-aarch64 macos-x86_64; do
  add_file org.jetbrains.kotlin kotlin-native-prebuilt "kotlin-native-prebuilt-$(version_of kotlin-native-prebuilt)-$mac.tar.gz" https://repo1.maven.org/maven2
done
echo "Recorded $(grep -c '<artifact ' "$file") files in $file"
