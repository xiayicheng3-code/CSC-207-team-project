# Paper comments — William Chen

This demo implements user stories 5.1–5.4: add, edit, delete, and view comments on a paper.
It uses the account feature for the current username. Gene visualization (3.7) is
available in the neighboring **Gene graph** tab; see [its guide](gene-graph-demo.md).

## Run it

Open the repository as a Maven project in IntelliJ with Java 11, reload Maven after the dependency change if prompted, and run `app.AccountDemoMain`.
Log in using your existing local account, or create a new account.

The demo supplies two clearly labeled example paper records. It does not retrieve actual papers or implement teammates' paper-search/library features.

## Demonstration

1. Select **Demo paper: BRCA1 research** and keep **Private notes** selected.
2. Write a note in the editor and click **Add**. The saved note appears in the list.
3. Change the text of the selected note and click **Save changes**.
4. Switch to the second paper. The first paper's notes do not appear there.
5. Return to the first paper. Select your note and click **Delete**. Cancel once to show that it stays, then confirm to remove it.
6. Switch the view to **Shared comments** and add a comment.
7. Log out and create/log in to a second account.
8. The second account's private view does not show the first account's notes. Its shared view shows shared comments.
9. Select the other author's shared comment. It can be read, but **Save changes** and **Delete** are disabled.
10. Click **New** to write a comment as the second user.
11. Close and restart the application to demonstrate that saved comments persist.

**New** clears the selection and starts a new draft. **Refresh** reloads the current paper/view from the running application's storage object.
Unsaved text is checked before switching papers, switching visibility views, selecting another comment, refreshing, or starting a new draft.
Logout clears the current list, selection, and draft.

## Visibility decision for the team

Both views are available because the group has not chosen one final policy.

- **Private notes:** only comments with PRIVATE visibility authored by the current user are returned.
- **Shared comments:** comments with SHARED visibility are visible to all signed-in accounts using this same local data file.
- A comment's visibility is saved when it is created. Switching views never publishes a private note.
- In either view, only the original author can edit or delete their comment.
- The author is taken from the active session, not from a text field supplied by the user.
- Shared comments are local to this installation. This implementation does not synchronize comments between teammates' computers.

The team may keep both views, keep one, or later change the storage adapter. Private notes should not be converted into shared comments merely by changing a view or a default.

## Use-case specifications

### Add a comment (5.1)

- **Actor:** a signed-in researcher.
- **Preconditions:** a paper and a visibility view are selected.
- **Trigger:** enter text and select **Add**.
- **Main flow:** validate the session and text; take the author from the session; create a unique comment ID; attach the paper ID and visibility; save; show the updated list.
- **Alternative flows:** blank text, more than 2000 characters after trimming, no session, no selected paper/view, or a storage failure produces an error and no success result.
- **Postcondition:** the comment is stored with its author, paper ID, visibility, and timestamps.

### Edit a comment (5.2)

- **Actor:** the comment's author.
- **Preconditions:** a comment in the selected paper/view is selected.
- **Trigger:** change the editor text and select **Save changes**.
- **Main flow:** confirm the current user's ownership and the comment's paper/view; validate the new text; update the text and edit time; save and refresh the list.
- **Alternative flows:** invalid text, another user's comment, the wrong paper/view, a missing comment, no session, or a storage failure produces an error.
- **Postcondition:** text and updated time change; ID, author, paper, visibility, and creation time stay the same.

### Delete a comment (5.3)

- **Actor:** the comment's author.
- **Preconditions:** an owned comment is selected in its paper/view.
- **Trigger:** select **Delete** and confirm.
- **Main flow:** validate session, ownership, and scope; delete; save the revised collection; refresh the list and clear the editor.
- **Alternative flows:** cancellation makes no change; unauthorized, missing, or out-of-scope selections are rejected; storage errors are shown.
- **Postcondition:** the selected comment is absent, including after restarting the app.

### View comments (5.4)

- **Actor:** a signed-in researcher.
- **Preconditions:** a paper and view are selected.
- **Trigger:** open the workspace, change paper/view, or select **Refresh**.
- **Main flow:** load comments for that paper; apply visibility/author filtering; sort by creation time and ID; prepare display entries with editability flags; update the list.
- **Alternative flows:** an empty result shows an empty-state message; a missing session/paper/view or storage failure is reported.
- **Postcondition:** only comments authorized for that user, paper, and view are displayed.

The integration test shows both screens using sample papers and a disposable account. [Before opening comments](images/search-results.png) · [After adding a private note](images/paper-comments.png)

## Code structure

- `entity/Comment.java`: immutable comment data and text/metadata invariants.
- `entity/CommentVisibility.java`: PRIVATE and SHARED visibility.
- `use_case/comments/`: four separate interactors, shared request/output types, and data/session interfaces.
- `interface_adapter/comments/`: controller, presenter, and view model used by the shared comments screen.
- `view/CommentsView.java`: Swing controls and user interaction.
- `data_access/FileCommentDataAccessObject.java`: JSON persistence and atomic file replacement.
- `app/CommentsModule.java`: assembly and the sample paper records.

The same shared controller/presenter supports four independent comment actions. It delegates each operation to its own interactor.
Use-case authorization checks remain active even if a caller bypasses the UI's disabled buttons.

## Data and integration

Comments are stored in `data/comments.json`, ignored by Git. A record contains:

- `id`: unique comment identifier
- `paperId`: the stable ID supplied by the paper feature
- `author`: the current account's username
- `text`: the comment body
- `visibility`: PRIVATE or SHARED
- `createdAt` and `updatedAt`: UTC timestamps

The file has a schema version and a comments array. Malformed or unsupported files are rejected rather than silently replaced.
The repository is intended for one running instance; simultaneous writers from separate app processes and cross-device sharing are not implemented.

A custom file location can be set with the Java VM option `-Dcsc207.comments.file=/absolute/path/comments.json`.

To connect real papers, supply `PaperDetails` records (ID, title, abstract) to `CommentsModule.create`.
The comment logic stores only the ID. Keep that ID stable between search results, saved papers, and restarts.
Demo IDs begin with `demo:` so their notes cannot accidentally attach to a real paper.

Before merging, agree on the paper IDs, user identity, main workspace layout, and whether both visibility modes remain in the MVP.
The current demo adds a separate comment JSON store; the earlier project plan proposed storing comments inside each paper's JSON.
The `CommentDataAccessInterface` makes it possible to adapt that storage arrangement without rewriting the comment use cases.

The JSON library version is the same one used in the course login example's Maven configuration.
This feature does not introduce an external research-paper API integration.

## Verification

Run `mvn test`.

The suite also includes account and graph tests. Comment checks cover the following behaviors.
- all four comment use cases independently of Swing and real storage;
- ownership, private/shared separation, paper scoping, missing sessions, invalid text, and storage failures;
- JSON saving/reloading, edits/deletions surviving restart, Unicode/newlines, duplicate IDs, and malformed files;
- the real comments buttons, delete cancellation, draft cancellation, and read-only selection;
- the account-to-comments flow across two users, logout cleanup, and reopening saved data.

Screen previews are generated under `target/comment-previews/` by the tests.
The [integration guide](local-integration.md) describes opening a live search result in this comments screen.
