# Shared Boxes

Shared boxes are opt-in and start empty. In Android, open **Shared boxes** from the Home toolbar and sign in. Create a box, then add notes, web links, or attachments. An existing library item can be copied into an owned shared box through **More options → Publish to shared box** and a publication confirmation.

For an invitation, the recipient opens **Shared boxes**, signs in, and copies their member ID. The owner pastes it under **Members → Invite**. The recipient opens the box from the same **Shared boxes** screen. Members can read the feed and write comments while the owner controls publication and membership. Removing access applies to future Firebase reads and writes. Recipients can explicitly save attachments to their devices.

The feed loads 20 posts per page. Threads show up to 100 recent comments. Files are limited to 512 KiB each. Larger photos are resized on the device to fit the same limit. Attachments share the Realtime Database access rules for their post. No separate Storage download URLs are created for these attachments.

## Firebase setup

Merge the `sharedBoxes` and `sharedBoxInbox` branches from [the Realtime Database rules](shared-boxes.database.rules.example) into the active rules for each Firebase environment that will use the feature. Existing rules for unrelated features belong in the merged document. Firebase grants a read or write when any ancestor allows it, so verify that the merged root has no broad grant covering these branches. [Firebase Realtime Database rules](https://firebase.google.com/docs/database/security/core-syntax)

To verify locally, start Firebase Auth on port 9199 and Realtime Database on port 9190 with the demo project `demo-sharebox`. Use the example rules as the database rules file for this isolated project. Then run `python3 scripts/test_shared_box_rules.py` from the repository. The test creates disposable accounts on the Auth emulator and exercises owner, invitee, outsider, and revoked member access.
