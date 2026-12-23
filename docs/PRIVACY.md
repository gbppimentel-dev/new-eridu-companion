# privacy

## account and network

Account-backed sections need internet. The app contacts official account/record services and Enka for showcase data; artwork is limited to allowed game-asset hosts. It has no companion analytics, advertising or automatic diagnostic-upload service.

Login is performed on official web pages. The native bridge is not exposed there. Validated cookies are encrypted using AndroidKeyStore-backed storage. Private cookies, account snapshots and signing credentials are not included in this repository or release bundle. Disconnect clears stored authentication; Android and remote identity providers have their own cookie/session behavior.

## local observation

Solo Snake Duel uses visible board frames on the device. The companion discards each frame after analysis. The latest local routine status can contain the linked account ID, mode, estimated score, peak length, pickups and completed rounds. The results summary keeps up to ten completed run IDs and score estimates in memory for the current account. The companion sends controller inputs only during a session you start. It does not open the rewards menu or spend currency.

The app processes visible ZZZ display frames locally for HUD/UID text and portrait matching. Production observation does not save a frame history or send frames to a recognition server. Passive controller events, frame timestamps and available playtime statistics support the lower-screen interface.

The optional Paired Home helper uses privileged task metadata and reads Cocoon's configured companion assignments. It stores package/task identifiers, a boot marker and a hashed intent identity in its private directory. It does not capture screen content or read game save files. Its session-end safeguard can stop the captured companion after the captured game task and process have ended.

The local development daily routine uses these transient observations to verify controller actions after an explicit Start. It stores the selected plan, account-scoped trigger/completion times, task summaries and measured durations locally. It writes real gamepad events only while the linked game remains visible and the opt-in run is active. A Stop request or manual controller override ends the run. No routine frames or raw OCR transcript are uploaded or retained.

## stored records and reports

**Compiler** is an optional third-party website. Opening it makes a web request. Its dedicated WebView has no companion JavaScript bridge, account cookies or login access. Its separate browser data directory retains the site bag. The website receives the disc export only when you confirm **Use Scan** in its file picker. The companion serves a single private, read-only copy for up to 60 seconds. It removes the temporary file on expiry, replacement or closing Compiler, and cleans up any interrupted transfer when the Compiler process starts again. The imported bag stays in Compiler. You can also save a ZOD file to Downloads. Avoid public UID lookup and sharing feedback attachments unless you intend to disclose that data. The built-in offline optimizer does not need this website.

The optional Storage scan sends controller inputs while active and saves upgraded disc stats in private app storage for the linked account. The calculator uses that snapshot, saved agent details and the selected filters locally. It keeps a plan and tracked build per agent and one latest result per account. **Sync Gear** and **Check Gear** retrieve the selected agent from HoYoLAB. The local calculator has no network access. Both optional file exports remain in Downloads until you remove them.

Saved account records and UI preferences remain in private Android app storage. The Android manifest disables application backup. Release signing keys stay outside Git/CI.

Documentation screenshots use synthetic fixtures. Original private device captures, full account responses, UIDs, nicknames, cookies, source databases and development signing files are excluded from the source export. Before posting an issue, remove private identifiers and login data. There is no automatic report upload.
