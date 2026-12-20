# Contributing

1. Keep gameplay logic in `:core`.
2. Keep Android lifecycle and platform integration in `:android`.
3. Use Kotlin and Gradle Kotlin DSL.
4. Add tests for deterministic gameplay rules.
5. Run `gradle :core:testDebugUnitTest`, `gradle :android:lintDebug`, and `gradle :android:assembleDebug`.
6. Update the README or docs when build and architecture conventions change.
7. Never commit local SDK paths, signing keys, secrets, or generated build outputs.
