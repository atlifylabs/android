# Heim on Android

Heim manages the home on the owner's phone. Lytt and Skriv stay standalone. Each requests access to its own collection in **Settings → Heim → Connect to Heim**. Verify the app and permission in Heim. Leave sync paused or enable it separately. Direct connections keep working without a home.

## Integration

- Subclass `HomeAccessActivity` as `.HomeAccess`. Use the app's appearance preference. Launch the activity explicitly with `StartActivityForResult` and no intent filter.
- Only the manager exports this activity. Its native adapter calls `Home::manager_action` in Heim's private directory. Only its own activity can start `backup` or `recover`.
- Each client declares a private activity, queries the matching Heim package and implements the three client operations in `Home::phone_action`. Issue a `link` request from the client. The committed profile stays inside that app's sandbox.
- Both peers check package family and signing identity. Heim uses the actual calling package, validates the requested collection and requires a tap before approval. A mismatched signer, build family or unsupported application cannot join. Use the same protected signing key for the three release APKs.
- Only the public locator, temporary request and approval identifier travel between processes. The recipient proves control of its endpoint to the node to collect its own encrypted grant. Interrupted requests can be resumed or discarded.
- Recovery uses the Android document picker. Store the encrypted file off the phone and the separate code somewhere else. Never put either in an intent, log or clipboard. A new owner installation can reconnect apps to their original collections on the same running home. Keep independent backups of the node and app data.

Run `gradle :heim:testReleaseUnitTest :heim:assembleRelease`. For device checks use a disposable home. Exercise a declined request, an interrupted handoff, owner replacement and the old owner's loss of access. See the [Heim clients guide](https://github.com/atlifylabs/heim/blob/feat/atlify-home/clients/README.md).
