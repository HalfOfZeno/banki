# Banki

Body Anki: a native Android calisthenics, plyometrics and badminton tracker with a home-screen widget. Package `com.yogi.tracker`.

- `assets/` the app (HTML/JS, `app.js` logic, `fx.js` animations)
- `src/` Java: widget, shared rules (`Logic.java`, mirrors `app.js`), FX renderer
- `tests/` rules tests (Java), app tests (Playwright), JS/Java migration parity check

## Build
Ubuntu packages: aapt, apksigner, zipalign, dalvik-exchange, android-sdk-platform-23, a JDK.

    keytool -genkeypair -keystore tracker.keystore -alias tracker -keyalg RSA -validity 10000
    KEYSTORE_PASS=... ./build.sh

The signing key is not in the repo. Updates install over an existing build only if signed with the same key.

## Rules in brief
Cycle: push, pull, legs, push, pull, badminton, rest. Working sets are max minus 2; the last set of each block is a failure finisher, and sets past the plan are burst sets with bonus points. Retest every 14 days (7 for pull). Deload every 6th week.
