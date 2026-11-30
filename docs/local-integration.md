# Team integration

For setup, use the [run instructions](../README.md#run-the-app). `TeamIntegrationMain` uses the team's paper search. `AccountDemoMain` provides sample papers and a fictional six-gene network for offline demonstrations. Each entry point has a separate graph cache.

## How the features connect

- **Accounts and comments.** One session supplies the active username. The search result's URL is the comment thread ID. Opening a result passes its title and abstract to the comments screen. A new login receives a fresh search screen, so a late result from an earlier session cannot replace its results.
- **Gene management and graph.** The **Manage genes** tab calls `GeneController` to add a gene or record a relationship. `GeneInteractor` saves to the signed-in user's DAOs, and `GenePresenter` updates the screen through `GeneViewModel`. **Gene graph → Refresh** uses `TeamGeneGraphDataAccessObject` to read those same DAOs. It displays each gene as a node and each relationship as a labeled edge. Directed edges point from the left gene to the right gene.
- **Account and restart behavior.** Switching accounts selects a separate pair of stores. Signing back into the first account restores its collection during the same app run. Restarting the app clears these in-memory stores.
- **Graph storage.** Refresh reads the source and saves a snapshot under the account. If that source fails later, the graph can show the saved snapshot with a warning. An empty collection is a successful result and replaces an older snapshot.

## What the team still needs to connect

| Feature | Next integration step |
| --- | --- |
| Personal library | Use persistent paper records for save/remove, tags, and browsing. Agree how a saved paper refers to the URL used by comments. URL variants currently have separate comment threads. |
| Gene management | Extend the current add and record workflows with removal, relationship editing, and the genome-browser action. |
| Related papers | Let the library look up saved papers for the selected gene's stable ID. A tag or co-mention alone cannot establish a gene relationship. |
| PDFs | Connect uploaded files to their saved paper and implement the documented open/delete workflows. |

Haixin's feature branch added the entity and DAO contracts the graph reads. The team's paper-saving changes are tracked separately. [Gene PR #18](https://github.com/xiayicheng3-code/CSC-207-team-project/pull/18) · [Save-paper PR #19](https://github.com/xiayicheng3-code/CSC-207-team-project/pull/19)

## Verification

Run `mvn clean test`. `TeamIntegrationFlowTest` follows a paper from search into private and shared comments, checks persistence, and switches accounts. `GeneManagementGraphFlowTest` records a relationship in the management tab and checks it in the refreshed graph. `GeneGraphFlowTest` exercises the graph with the team's gene records and with sample records. Tests use temporary files and deterministic search sources.

A clean Java 11 build on November 30 passed all 184 tests, including the management-to-graph flow and validation of rejected saves. An earlier JaCoCo run, before the management tab was added, measured 575 of 701 executable lines across the entities and use cases (82.0%).

For a live demo, search for `BRCA1`, open a result, add a note, then restart and open the same paper again. On November 30 the desktop returned ten results and opened a selected arXiv paper in Safari. Europe PMC timed out in two separate source checks that day. Search can display results from the responding source without announcing the other source's failure.

### Code style

The November 30 review used Checkstyle 10.26.1 and the CSC207 copy of Google Checks on production Java. Before the review it reported 6,066 findings. After the comments and app wiring cleanup it reported 5,539, including 4,277 indentation findings. Existing course-style package names such as `use_case` also trigger the Google package-name rule. The full report can be regenerated from the project root.

```sh
java -jar "$CHECKSTYLE_JAR" -c "$COURSE_NOTES/code/checkstyle/google_checks.xml" \
  -f xml -o target/checkstyle-report.xml src/main/java
```

Set `CHECKSTYLE_JAR` to the 10.26.1 all-in-one jar and `COURSE_NOTES` to the course notes checkout. Run the Maven build first to create `target/`. [CSC207 style instructions](https://github.com/CSC207-UofT/207-course-notes/blob/main/code-style-and-documentation.md)
