# William's meeting preparation

Prepared November 17, 2026. This is a local discussion document. The three issue
drafts below have not been published to GitHub, and the implementation has not
been merged into the team's project.

## What is ready to show

| William's assigned work | Current status | Still needs the team |
| --- | --- | --- |
| Accounts, stories 6.1–6.3 | Signup, login, logout, local account persistence, shared session | Connect that session to the team's complete workspace |
| Paper comments, stories 5.1–5.4 | Add, view, edit, delete; author checks; local persistence; private and shared views | Real paper IDs/records and final visibility policy |
| Gene visualization, story 3.7 | Read-only graph, selection/details, motion/layout/zoom, per-account saved snapshots | Real gene/relationship records and agreed IDs |

All three are implemented locally on `william/account-use-cases`, not merged.
The paper and graph demos use labeled example data, not retrieved research data
or biological findings. Shared comments currently work between accounts using
the same local installation, not between teammates' computers.

Basic account and comment actions have already been tried manually. Further
manual checks are deferred at William's request. Automated checks are separate
from the manual walkthrough; use the latest test output when reporting results.

GitHub's `main` was checked on November 17 and remains at
[`9c555802`](https://github.com/xiayicheng3-code/CSC-207-team-project/tree/9c5558022bb217f82bb2670aaac0106b2435a839).
The other branch remains `yihantonyshi-patch-1` at `64af1024`. Neither checked
version supplies Java Gene/Paper entities or a shared data contract. This does
not tell us what teammates have on their own computers.

## The most useful decisions to make together

1. **Use the same gene IDs everywhere.** A graph node and a saved paper's gene
   tag should refer to the same stable identifier. Keep the display label
   separate: renaming a label must not break existing links. Agree on the
   identifier source/namespace and how aliases are normalized.
2. **Connect saved papers to genes through those IDs.** Proposed record fields
   are a stable paper ID, title/metadata, and a collection of gene IDs. One paper
   can have several genes; one gene can have several papers. For example, the
   fictional paper `demo:paper-1` could carry `DEMO-A` and `DEMO-B` tags.
3. **Keep ownership clear.** The paper-library teammate owns saving/tagging and
   filtering papers (2.3/2.5); the gene-management teammate owns genes and
   relationships (3.1–3.6). William displays the supplied graph (3.7) and can
   consume a read-only related-paper list for the selected gene. This does not
   transfer those teammates' use cases to William.
4. **Agree on a small read-only connection.** Selecting a graph gene can ask the
   library's controller to open that user's matching saved papers. Pass the stable
   gene ID and display label; the library obtains the user from the shared session.
   Define the empty-result and loading-error behavior.
   A source failure must not be shown as "no related papers." A paper tag is not
   evidence of a biological interaction, so matching tags must not create graph
   relationship edges automatically.
5. **Decide comment visibility and storage.** Private, shared, or both remains an
   open team decision. The demo currently supports both without converting
   private notes into shared comments. Also choose whether comments stay in a
   separate store or are mapped into each paper's saved record.
6. **Choose integration owners and review order.** Agree on the common session,
   main window, and who supplies each adapter. Review overlapping `app`, `entity`,
   and navigation changes before combining branches. Integration, review, and
   remaining manual checks precede a merge.

For graph integration, the existing entry point is
`GeneGraphDataAccessInterface.loadForUser(String username)`. It returns a
read-only `GeneGraph` snapshot; teammates can map their own entities into it.
For comments, `PaperDetails` supplies the paper ID, title, and abstract. These
are current local adapter contracts, not a requirement that teammates replace
their entities.

The proposed graph-to-paper hook is
`interface_adapter.visualize_genes.RelatedPapersNavigator.openForGene(String geneId, String geneLabel)`.
The selected-gene button calls that hook. The library teammate can connect it to
their story 2.5 controller/view while retaining their own Paper entity, storage,
and display data. The stable ID identifies the gene; the label is only for display.
The current user must come from the shared session, never from the gene label.
`app/DemoRelatedPapersNavigator` is a fictional meeting preview of that connection;
it does not query real papers or add paper-tagging operations. This interface is
a local proposal awaiting team agreement.

The graph cache saves node/edge data, labels, and directions. Confirm whether
the team also wants visual positions and zoom saved; those are not currently
persisted. The team's real external API integration is still separate work.

## A short meeting flow

1. Run `app.AccountDemoMain`, log in, and show the two workspace tabs.
2. Show a comment and the gene graph, identifying both as sample-data demos.
3. Explain one feature's path: view → controller → interactor → presenter →
   view model → updated screen.
4. Agree on the decisions above and record who will connect each pair of modules.
5. Schedule the remaining manual walkthrough and an integrated demo before merge.

Detailed guides: [accounts](account-demo.md), [comments](comments-demo.md), and
[gene visualization](gene-graph-demo.md).

## Local GitHub issue draft 1

**Title:** Implement and integrate account signup, login, and logout (6.1–6.3)

**Description**

Owner: William Chen. Implement the account flow using the course Clean
Architecture structure so the application can identify the active user and
clear that session on logout. The local Swing implementation includes signup
validation, credential checking, password hashing, and saved accounts. It was
adapted from the course login example with source credit in `docs/account-demo.md`.

Status: implemented locally on `william/account-use-cases`; not merged. The local
account session is connected to comments and visualization demos. Connection to
the team's complete application is pending. Basic manual account checks were
performed; remaining manual integration checks are deferred.

**Acceptance checklist**

- [x] Local signup validates inputs and rejects duplicate usernames.
- [x] Local login rejects invalid credentials and identifies the signed-in user.
- [x] Logout clears the session and returns to login; accounts survive restart.
- [x] Passwords are stored as salted hashes, and account use cases have automated checks.
- [ ] Team modules use the agreed shared session and signed-in workspace.
- [ ] Complete the remaining manual checks in the integrated application.
- [ ] Obtain teammate review and merge only after approval.

## Local GitHub issue draft 2

**Title:** Implement and integrate paper comments with author permissions (5.1–5.4)

**Description**

Owner: William Chen. Let a signed-in user add, read, edit, and delete comments
attached to a stable paper ID. Only the comment's author can edit or delete it.
The local Swing demo includes JSON persistence and separate private-note and
shared-comment views so the team can evaluate both options.

Status: implemented locally; not merged. Current papers are labeled examples,
not retrieved research papers. The final visibility policy remains open.
Shared comments are local to one installation. Integration with real paper
records/storage and the remaining manual checks are pending.

**Acceptance checklist**

- [x] Local add, view, edit, and delete operations validate input and use the active session.
- [x] Comments are scoped to their paper; only the author can edit/delete them.
- [x] Private notes and shared comments stay separate when switching views.
- [x] Local saved comments survive restart; automated checks cover permissions and persistence.
- [ ] Agree on private/shared/both and the final persistence arrangement.
- [ ] Connect the team's stable paper IDs and actual paper records.
- [ ] Complete deferred manual checks, including another account's view and an integrated restart.
- [ ] Obtain teammate review and merge only after approval.

## Local GitHub issue draft 3

**Title:** Implement and integrate gene relationship visualization (3.7)

**Description**

Owner: William Chen. Display the current user's gene collection and recorded
relationships as an interactive graph. Selecting a gene shows its details and
connections. The local implementation includes a dark graph canvas, node dragging,
panning, zoom, a settling layout, and per-account saved graph snapshots.

Status: implemented locally; not merged. The network uses fictional genes and
example relationships, not biological findings. The gene-management teammate
retains ownership of stories 3.1–3.6. The paper-library teammate retains stories
2.3/2.5. The proposed `RelatedPapersNavigator.openForGene(geneId, geneLabel)` hook
lets the team's library controller open the active user's saved papers for that
stable gene ID. Its local demo navigator is fictional. It must not create
inferred biological edges or take over paper tagging. The proposal needs team
agreement; real data integration and remaining manual checks are pending.

**Acceptance checklist**

- [x] Local graph displays supplied genes/relationships, including isolated genes and empty collections.
- [x] Selecting a gene highlights connections and displays its recorded details.
- [x] Visual movement and zoom do not modify gene or relationship records.
- [x] Graph snapshots are saved per account; fallback data is explicitly labeled as potentially stale.
- [x] Logout clears the graph; automated checks cover data/session boundaries.
- [ ] Agree on stable gene IDs, relationship endpoints, direction, and source ownership.
- [ ] Connect the real gene-management adapter and agree on the read-only related-paper connection.
- [ ] Confirm whether persisted graph content is sufficient or visual positions must also be saved.
- [ ] Complete the deferred manual graph and integrated-data walkthrough.
- [ ] Obtain teammate review and merge only after approval.

These drafts are proposed project tracking text, not a course-mandated issue
format. No issue, message, pull request, push, or merge is created by this document.
