# Research Paper Manager

A Java desktop app for students and researchers exploring genes in the literature. Search for a gene, open a paper, and keep a private note or discuss it with another account on the same computer. The gene graph displays relationships recorded in a user's collection.

## Run the app

1. Open this Maven project in IntelliJ and select Java 11.
2. Run `app.TeamIntegrationMain` with the project root as the working directory.
3. Create a local account, sign in, and search for a gene such as `BRCA1`. Select a result and choose **Comments**. Restart the app and open the same paper to see your saved note.

Run `mvn test` from the project root for the automated tests. The tests use temporary data and can run offline once Maven has downloaded the dependencies.

## Features on this branch

| Area | What you can try |
| --- | --- |
| Account and comments | Sign up, log in, and log out. Add, read, edit, or delete a note on a paper. Only its author can change it. Private and shared comments have separate views. |
| Paper search | Look up papers through arXiv and Europe PMC, adjust the result count, filter by gene, view details, open the paper, or copy its link. |
| Gene management and graph | In **Manage genes**, add two genes, select them, and give their relationship a name. Choose a direction if needed and save. In **Gene graph**, click **Refresh** and select a gene to inspect the connection. Each account has its own collection for the current app run. |
| Still to integrate | A persistent saved-paper library, editing and removing gene records, gene-to-paper navigation, and PDF management. |

Run `app.AccountDemoMain` to explore the fictional six-gene demo. Selecting Gene A highlights its neighbors and shows each relationship. Gene F stays visible even though it has no connections.

| Open the graph | Select Gene A |
| --- | --- |
| ![Six-gene demo network](docs/images/workspace-graph-overview.png) | ![Gene A and its two recorded connections](docs/images/workspace-graph.png) |

The original research goals include finding papers about two genes and tracking how previously read papers relate to a gene. A paper mentioning two genes provides a search result. A line in the graph represents a separately recorded relationship.

See the [user stories, contributor roles, and design diagrams](project-readme-template-2026.md), the [integration guide](docs/local-integration.md), and the [account demo's course-code attribution](docs/account-demo.md#course-source-credit).
