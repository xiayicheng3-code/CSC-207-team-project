# Local integration guide — November 30, 2026

## Saved work and branches

- Original folder: `CSC-207-team-project`, branch `william/account-use-cases`.
- Original work checkpoint: `39e4e98` (accounts, comments, graph, tests, and guides).
- Integration folder: sibling `CSC-207-team-project-integration`.
- Integration branch: `william/team-integration-20261130`, based on shared `main`
  at `a14ec78` (PR #18), with the local work reapplied in commit `7b78984`.
- The two folders use separate working files. The original demo and its local
  account/comment data remain in the original folder.
- No pushes, remote branch changes, or GitHub pull-request merges were performed.
  The unmerged save-paper UI in PR #19 is not included.

## Open and run in IntelliJ

1. Choose **File → Open** and select `CSC-207-team-project-integration` inside
   `Documents/ChatGPT/CSC207`. Open it as a separate project window.
2. Allow Maven to load `pom.xml`. Use Java 11 or newer.
3. Check that the branch shown at the top is `william/team-integration-20261130`.
4. Open `TeamIntegrationMain.java` (Command + Shift + O on Mac, then type its name).
5. Run its `main` method with the green triangle.
6. Create a test account, then log in. This folder has a separate `data/`
   directory; accounts from the original folder are not copied automatically.
7. On **Search papers**, enter a query such as `BRCA1` and click **Search**.
   This requests public results from the team's arXiv/Europe PMC adapters.
8. Select a result and click **Comments**. The comments tab opens with that
   result's title and abstract. Add a private note or shared comment.
9. Return to Search to open another result. Comments remain attached to the
   selected paper's URL. Logging out clears the paper choices, list, and draft.

For the existing fictional graph and sample-paper demonstration, run
`AccountDemoMain` in the original folder. It retains the original demo data.

## Connected in this first pass

- A single account session controls the signed-in workspace.
- The team's existing search use case, API adapters, presenter, and view run
  inside that workspace.
- A small optional navigation callback opens William's comments screen for a
  selected search result. Search does not depend on comment classes.
- Comments use the result's unchanged nonblank URL as their paper ID, matching
  the current library's URL identity. Titles and abstracts are kept for display.
  URL variants still count as different papers; canonical DOI/URL migration is
  a future team decision, not silently performed here.
- Each login creates a new search module. A request finishing in an old module
  cannot replace the next account's search results.
- The graph adapter converts supplied `Gene`/`GeneInteraction` collections,
  preserving IDs, isolated genes, and directed left-to-right relationships.
- Entity source paths and packages now consistently use lowercase `entity`,
  removing the mixed `Entity`/`entity` paths that can be hidden by macOS.
- Maven combines the team's HTTP dependency and the local test/build settings.

## Still to connect

1. **Paper library:** integrate the team's save/remove screens and persistent
   storage after agreeing how full paper metadata is retained. Opening comments
   currently does not save a paper into the library.
2. **Gene collection:** `TeamIntegrationMain` currently creates an empty in-memory
   team gene DAO for each account. Gene CRUD must populate/reuse these collections.
   There is no relationship repository in the current shared code, so the graph's
   relationship provider is empty. The new adapter is ready for those records.
3. **Gene → saved papers:** agree how stable gene IDs map to the library's current
   name-based tags. The integrated entry point does not show fictional related papers.
4. **Persistence:** account/comment files persist locally. Gene DAOs and the team's
   current paper library remain in memory. A graph snapshot is only a display cache.

The integrated graph uses `data/team-gene-graphs.json`, separate from the fictional
demo cache. Empty graphs are expected until the gene-management source is connected.

## Verification

On November 30, the combined suite passed 128 tests with no failures or errors.
After bounding the abstract display for long search results, the 10 affected
account/comments/navigation checks passed again. Headless screen previews were
inspected. Live external API availability was not checked in this integration pass.

Run `mvn test` from the integration folder. Tests use temporary account/comment
files and deterministic search sources, without querying the public APIs.
`TeamIntegrationFlowTest` exercises login → search → comments, switching papers,
local comment persistence, logout cleanup, shared/private visibility, and a late
result from an old session. Focused tests check navigation cancellation and the
gene-entity adapter. A manual live-API run is a separate check.
