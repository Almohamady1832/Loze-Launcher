# Building Loze Launcher

The project is a thin layer over Zalith Launcher 2. Two ways to build it:

## 1. From this repository (already merged)

```bash
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew :ZalithLauncher:assembleDebug -Darch=arm64
```

`-Darch` takes `arm64`, `arm`, `x86`, `x86_64`, or `all`. One ABI at a time keeps the APK standalone
instead of producing splits.

Needs: JDK 21, Android SDK platform 37.2 with build-tools 37.0.0, NDK 25.2.9519653, and Rust with
`cargo-ndk` plus the four Android targets (the `PetLib` module is written in Rust).

## 2. From the upstream tag plus the overlay

The repository `Almohamady1832/loze-launcher-build` keeps the build separate: it checks out
Zalith Launcher 2 at tag `2.9.2` and copies `overlay/` over it. That is how the published APKs are built,
and it keeps the difference from upstream readable as a diff.

## Signing

Release builds are signed with a key that is not in this repository. The build reads it from four
environment variables: `LOZE_KEYSTORE_FILE`, `LOZE_STORE_PASSWORD`, `LOZE_KEY_PASSWORD`, `LOZE_KEY_ALIAS`.
Without them the release variant builds unsigned, and Android will not install it.

Every published release must use the same key, or an update will refuse to install over the previous one.
