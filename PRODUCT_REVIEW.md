# ShareBox product review and implementation plan

Reviewed November 27, 2026 from the Android source, manifest, Room queries, and transfer documentation. The inventory records workflows present in the code. Live third-party integrations require separate device and service testing.

## Feature inventory

| Area | Workflows in the source |
| --- | --- |
| Capture | Android share sheet and selected text, pasted or manually entered links and notes, single and multiple images, files, clipboard shortcuts, optional notification capture |
| Library | Home shortcuts and recent items, library search, box list and picker, box creation and editing, passcode prompts, browsing and search within a box, tags, link previews, image and text viewers, file opening, checklist items and reminders |
| Item actions | Share to another app, copy, move between boxes, edit or tag, move to Trash and restore, likes and comments |
| Discover | Feeds and search paths for TikTok, Pinterest, Unsplash, and Zing News, with actions to save supported results to a box |
| Downloads | Dedicated Downloads screen, share-sheet download entry, downloading files and images, and source-specific video resolution for Facebook, TikTok, and YouTube |
| Transfer | Local Room library, import and export of complete .sharebox packages, explicit Firebase publication and code-based import, offline copies of legacy cloud files, revision checks and independent copies |
| Account and settings | Profile, sign-in and sign-out, member and invite screens, onboarding, appearance, network preferences, download image quality, recent item count, notification capture |

Member, invite, like, and comment screens are present in the source. The portable transfer workflow publishes snapshots on demand. See [local transfer behavior and constraints](docs/local-transfers.md).

## Comparable apps and websites

| Product | Feature overlap | Candidate improvement for ShareBox |
| --- | --- | --- |
| Linkora | Local-first Android share capture, folders and tags, offline HTML, and optional self-hosted sync | Use it as the closest comparison for sharing into a box and retrieving content offline. [Linkora project](https://github.com/LinkoraApp/Linkora) |
| Raindrop.io | Bookmarks, collections, tags, full-text search, duplicate and broken-link detection | Improve retrieval and add duplicate prompts at capture. [Raindrop.io features](https://raindrop.io/) |
| Linkwarden | Mobile and web bookmarking, shared collections, tags, preserved copy of webpages | Explore offline reading after clarifying retention, storage limits, and which items users want archived. [Linkwarden documentation](https://docs.linkwarden.app/usage/overview), [Linkwarden project](https://github.com/linkwarden/linkwarden) |
| Wakelet | Visual collections of links, files, images, notes, and videos, with browser capture and collaboration links | Add browser capture and explore a view-only box preview after defining who can see each box. [Wakelet](https://wakelet.com/), [Wakelet browser extension](https://wakelet.com/site/browser-extension) |
| JDownloader | Dedicated download controls and pause behavior | Make source failures and retry controls visible in Downloads. [JDownloader controls](https://jdownloader.org/knowledge/wiki/gui/mainpanel) |

## Delivery plan

1. **This change.** Stabilize the mixed View Binding and Compose screens. Restore opening and managing saved items from box detail. Make box search include notes and handle rapid edits, large results, and failed loads. Repair create and edit so box metadata and passcode settings are saved together. Keep the transfer entry point accessible after unlocking.
2. **Improve capture and retrieval.** Detect likely duplicate links at capture and let users keep both. Add content-type and tag filters, then add box actions for frequently repeated moves and tagging. Measure successful saves and time to reopen a saved item.
3. **Improve portability and Downloads.** Add bookmark HTML import/export for interoperability, strengthen failed-download recovery, and clarify provider errors. Verify package sharing, revisions, and download behavior on Android devices.
4. **Expand access after the core workflow is stable.** Prototype browser capture. Evaluate demand for offline page snapshots, read-only web previews, and live collaboration before choosing their sync and access-control models.

## Device acceptance checks for this change

- Create a box, edit its description, and verify both fields persist.
- Set, keep, replace, and remove a passcode. Cancel the unlock prompt and check that the box's content is never shown.
- Open a saved note, link, photo, and file. Use an item's overflow menu and confirm the list updates after a change.
- Search for a word found only in an item's note. Try literal percent and underscore characters, type several queries quickly, and clear the query.
- Open a box with more than one page. Load more, refresh, and search again.
- Open the transfer screen from an unlocked box.

## Verification completed

- The dev debug APK built successfully. All 11 production-flavor debug unit tests passed, including three box-state regression tests.
- A SQLite smoke test checked note and content matching, literal wildcard characters, box scoping, and page order.
- On the Android emulator, a test box was created, its description was reopened in the editor, and the Transfers screen opened. A note saved through the Android share intent could be found by its note and opened from the result. A passcode was saved, the reopened box hid its contents, and the correct code restored access.
- Live Discover feeds, download providers, and Firebase publication remain to be verified.
