# Team integration

For setup, use the [run instructions](../README.md#run-the-app). `TeamIntegrationMain` uses the team's paper search. `AccountDemoMain` provides sample papers and a fictional six-gene network for offline demonstrations. Each entry point has a separate graph cache.

## How the features connect

- **Accounts and comments.** One session supplies the active username. The search result's URL is the comment thread ID. Opening a result passes its title and abstract to the comments screen. A new login receives a fresh search screen, so a late result from an earlier session cannot replace its results.
- **Graph input.** The team adapter reads the signed-in user's genes and interactions. Node and edge IDs come from the team entities. Renaming a gene keeps its connections. A directed relationship points from its left gene to its right gene. Separate records between the same pair keep their individual labels. An isolated gene also gets a node.
- **Graph storage.** Refresh reads the source and saves a snapshot under the account. If that source fails later, the graph can show the saved snapshot with a warning. An empty collection is a successful result and replaces an older snapshot.

## What the team still needs to connect

| Feature | Next integration step |
| --- | --- |
| Personal library | Use persistent paper records for save/remove, tags, and browsing. Agree how a saved paper refers to the URL used by comments. URL variants currently have separate comment threads. |
| Gene management | Share the **same** per-user gene collection between the management screen and the graph. Supply that user's recorded interactions as the second adapter input. In this branch the gene collection starts empty and the interaction provider returns an empty list. |
| Related papers | Let the library look up saved papers for the selected gene's stable ID. A tag or co-mention alone cannot establish a gene relationship. |
| PDFs | Connect uploaded files to their saved paper and implement the documented open/delete workflows. |

Haixin's feature branch added the entity and DAO contracts the graph reads. The team's paper-saving changes are tracked separately. [Gene PR #18](https://github.com/xiayicheng3-code/CSC-207-team-project/pull/18) · [Save-paper PR #19](https://github.com/xiayicheng3-code/CSC-207-team-project/pull/19)

## Verification

Run `mvn clean test`. `TeamIntegrationFlowTest` follows a paper from search into private and shared comments, checks persistence, and switches accounts. `GeneGraphFlowTest` exercises the graph with the team's gene records and with sample records. Tests use temporary files and deterministic search sources.

On November 30 a clean Java 11 build passed all 132 tests. A separate JaCoCo run measured 575 of 701 executable lines across the entities and use cases (82.0%). The signup, login, logout, comments, and gene visualization use cases covered all 228 of their executable lines.

For a live demo, search for `BRCA1`, open a result, add a note, then restart and open the same paper again. On November 30 the desktop returned ten results and opened a selected arXiv paper in Safari. Europe PMC timed out in two separate source checks that day. Search can display results from the responding source without announcing the other source's failure.

### Code style

The November 30 review used Checkstyle 10.26.1 and the CSC207 copy of Google Checks on production Java. Before the review it reported 6,066 findings. After the comments and app wiring cleanup it reported 5,539, including 4,277 indentation findings. Existing course-style package names such as `use_case` also trigger the Google package-name rule. The full report can be regenerated from the project root.

```sh
java -jar "$CHECKSTYLE_JAR" -c "$COURSE_NOTES/code/checkstyle/google_checks.xml" \
  -f xml -o target/checkstyle-report.xml src/main/java
```

Set `CHECKSTYLE_JAR` to the 10.26.1 all-in-one jar and `COURSE_NOTES` to the course notes checkout. Run the Maven build first to create `target/`. [CSC207 style instructions](https://github.com/CSC207-UofT/207-course-notes/blob/main/code-style-and-documentation.md)
