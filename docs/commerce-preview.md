# Slide Quest commerce preview

Players choose Google Sign-In with Cloud Firestore or a local save on the current phone. The local save is written atomically to Android's no-backup folder. It is not restored after app removal, data clearing, or moving to another phone. Cloud and local progress remain separate. The previous Room save is not imported. The cloud option uses Firebase Spark within its free quotas.

## Firebase setup

1. Use one Cloud Firestore database on the Spark plan and enable the Google provider in Firebase Authentication.
2. For the debug APK, register `com.aistudio.slidequest.vkmrzp.preview`. It installs alongside the existing Android app. Add SHA-1 and SHA-256 for the certificate that signs the test APK. Set `SLIDE_DEBUG_KEYSTORE_PATH` to the debug keystore location during local builds. Never commit a keystore.
3. Download the updated `google-services.json` into `app/` in your build environment. Confirm that the Google Services plugin generates the Web client ID for Credential Manager.
4. Deploy the updated `firestore.rules` to that database. New cloud saves are kept under `slideQuestPlayers/{uid}`. No paid backend or Firebase Cloud Functions are used.
5. Sign in on a physical device, complete a level, and confirm the result and balances using the same account on a second device.

## Preview build

- The first clear of a campaign level grants five gold. A completed rewarded test ad can add another five gold once per level. Hints use cards, with one free use each UTC day. Undo consumes one card and keeps the used-move count unchanged.
- The store exchanges gold and gems, sells cards, unlocks themes, and refills hearts. The debug-only test bundle grants one hour of unlimited hearts, 100 gold, 15 gems, and suppression of test interstitials. No real charge takes place.
- The debug build uses Google's rewarded and interstitial test units. Confirm consent and availability on the test device. An AdMob app ID for consent testing can be supplied using Gradle property `slideAdMobAppId`. Placements never request production ads in this version. The first three levels never show an interstitial.
- This preview uses an account-scoped, client-managed game wallet. Before charging for any product, replace test purchases and client grants with trusted verification for paid entitlements. Production AdMob, real billing and daily missions are outside this preview.

## Manual checks

- Complete a level on the last move. Exhaust the budget without solving and verify that the board locks and offers one gold-funded continue.
- Spend an undo card and confirm the remaining moves do not increase. Request a hint on a board with no useful hint and confirm the card balance does not fall.
- Close a rewarded test ad early and verify that no bonus was granted. Finish a reward and retry the result to verify that it cannot be doubled again.
- Confirm that a disconnected client shows the reconnect state and does not claim a cloud save.
