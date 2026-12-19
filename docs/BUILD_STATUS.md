# Android build status

Updated: 2026-12-19

## Latest source

- Branch: `main`
- Latest merged feature: PR [#1 — Improve Persian game story and voting clarity](https://github.com/mehditofighi73/rumour-kitchen-android/pull/1)
- Merge commit: [037ca925aece90cf31cb3148c0a382825616359a](https://github.com/mehditofighi73/rumour-kitchen-android/commit/037ca925aece90cf31cb3148c0a382825616359a)
- Changes: curated Persian rumor prompts; removed the inactive witness role while retaining legacy save compatibility; constraint-matched suggestions; all players must vote in all three phases before advancing; related UI copy and tests updated.

## Latest CI build

- Workflow run: [#50447141312](https://github.com/mehditofighi73/rumour-kitchen-android/actions/runs/50447141312)
- APK packaging: succeeded.
- Unit tests: 23 executed; 21 passed and 2 Robolectric tests failed before their test logic ran.
- Failing tests: `ExampleRobolectricTest` and `PersistenceRobolectricTest`.
- Failure: `UnsupportedOperationException` at Robolectric `DefaultSdkProvider.java:170`, with both tests configured for SDK 36.
- APK artifact: `rumour-kitchen-debug-apk` (artifact ID: `17292888090`), created 2026-12-19; expires 2027-01-18.
- Test report artifact: `android-test-reports` (artifact ID: `17293247107`).

## Follow-up fix under review

- PR [#2 — Fix Robolectric tests on supported Android SDK](https://github.com/mehditofighi73/rumour-kitchen-android/pull/2) changes only the two Robolectric test configurations from SDK 36 to SDK 35.
- App compileSdk and targetSdk remain 36.
- PR #2 is open; do not treat it as merged or validated until its CI run completes.

## Release status

The artifact is a Debug APK for testing, not an official production release. A production release must be built and signed with the project's permanent release keystore. Do not use this debug-signed APK to update an installed release if signature compatibility is required.

## Download

Open the latest workflow run above, scroll to **Artifacts**, and download `rumour-kitchen-debug-apk`. GitHub Actions artifacts expire; publish a GitHub Release asset for a durable public download.
