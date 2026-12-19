# Android build status

Updated: 2026-12-19

## Current build

- Branch: `main`
- Source commit: [2d845a6e2355b62fd5f43e0ef5c240109f465d6f](https://github.com/mehditofighi73/rumour-kitchen-android/commit/2d845a6e2355b62fd5f43e0ef5c240109f465d6f)
- Workflow run: [#50424644965](https://github.com/mehditofighi73/rumour-kitchen-android/actions/runs/50424644965)
- APK artifact: `rumour-kitchen-debug-apk` (artifact ID: `17282684667`)
- APK type: Debug APK (not a signed production/release build)
- APK size: 25,061,182 bytes (approximately 23.9 MiB)
- Artifact ZIP size: 24,218,422 bytes
- Artifact expiry: 2027-01-18
- Workflow run date: 2026-12-19

## CI status

- APK packaging job: succeeded; APK artifact uploaded.
- Unit tests: 19 passed, 2 failed.
- The two failures are Robolectric tests (`ExampleRobolectricTest` and `PersistenceRobolectricTest`) reporting `UnsupportedOperationException` from `DefaultSdkProvider.java:170`. These failures are recorded as unresolved test-environment compatibility issues; they are not treated as proof that game logic is broken.

## Important release note

This build is for installation/testing only. It is not an official release APK. A production release must be built and signed with the project's permanent release keystore. Do not replace an existing installed release with this debug-signed build if update-signature compatibility is required.

## Download

The APK is attached to the GitHub Actions run as the `rumour-kitchen-debug-apk` artifact. Open the workflow run above, scroll to **Artifacts**, and download it. GitHub Actions artifacts expire; publish a GitHub Release asset for a durable public download.
