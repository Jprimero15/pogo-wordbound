Pogo: Wordbound stable debug signing key
==========================================

This PKCS#12 keystore is intentionally public and is used only to sign the
Android debug variant so that successive CI APKs have a stable signing
certificate and can be installed as updates with adb install -r.

Alias: pogo-debug
Store password: android
Key password: android

NEVER use this debug key for production/release distribution. Release signing
must use a separate private key supplied through protected CI secrets.
