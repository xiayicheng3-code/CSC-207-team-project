# Team Project

Please keep this up-to-date with information about your project throughout the term.

The readme should include information such as:
- a summary of what your application is all about
- a list of the user stories, along with who is responsible for each one
- information about the API(s) that your project uses 
- screenshots or animations demonstrating current functionality

By keeping this README up-to-date,
your team will find it easier to prepare for the final presentation
at the end of the term.

User stories: 
1. As a bioinformatics student, I want to know how many research papers is about both gene A and gene B, so that I can plan my research.
2. As a bioinformatics student, I want to keep track of papers I had read and sort their relationship based on gene segments mentioned.

## Local team integration — November 30

Run `app.TeamIntegrationMain` to use the shared login session, the team's paper
search screen, and comments on actual search results. Select a search result and
click **Comments**. The result's URL identifies its comments; its title and abstract
are passed directly to the comments screen. Saved-paper library navigation is not
connected yet.

The gene graph now has an adapter for the team's `Gene` and `GeneInteraction`
entities. This entry point starts with empty account-specific collections: gene
management and relationship storage still need to supply their records. No sample
relationships are inserted. `AccountDemoMain` remains available for the original
fictional graph demonstration.

Open this folder as a Maven project with Java 11 or newer. The integration folder
has its own local `data/` directory, so create a test account on its first run.
See [the step-by-step local integration guide](docs/local-integration.md) for
setup, what is connected, and the next integration boundaries. Run `mvn test`
to check both the team's existing tests and William's tests together.

## Original account demo — William Chen

A standalone Java Swing account demo implements signup, login, and logout, adapted
from the course's Clean Architecture login example. Accounts are saved locally
with salted password hashes. Integration with the shared paper workspace is pending.

Open this repository as a Maven project in IntelliJ with Java 11 and run
`app.AccountDemoMain`. Run `mvn test` for the automated tests.

See [the account demo guide](docs/account-demo.md) for setup, use cases, a meeting
demonstration, integration decisions, and course source attribution.

## Paper comments demo — William Chen

Running `app.AccountDemoMain` now opens the comments workspace after login.
It supports adding, viewing, editing, and deleting comments on two sample papers,
with separate private-note and shared-comment views. Only authors can edit/delete
their own comments. Both modes are available for the team's policy discussion.

Comments persist locally in JSON; shared comments are shared between accounts on
this computer, not synchronized between computers. Real paper search/library
integration is still pending. Gene visualization is available in a separate tab.

See [the comments guide](docs/comments-demo.md) for demo steps, use cases,
storage details, and the connection to teammates' paper records.

## Gene graph demo — William Chen

Run `app.AccountDemoMain`, log in, and open **Gene graph**. The visualization
implements story 3.7 using a clearly labeled fictional network. Select a gene to
inspect its connections in a compact details card. The dark graph uses circular
nodes and a settling layout; drag nodes or pan the canvas, zoom, Fit, Rearrange,
or pause motion. Gene and relationship editing remain with the teammate handling stories
3.1–3.6.

The last loaded graph is saved per account in a local JSON cache. If the graph
source becomes unavailable, the saved snapshot can be displayed with a notice.
Node positions and zoom are temporary. The demo does not retrieve biological
data or infer interactions from paper mentions.

See [the gene graph guide](docs/gene-graph-demo.md) for the use case, teammate
integration contract, current limitations, and meeting notes. Run `mvn test`
for the account, comment, and graph checks. Full integration with the team's
paper and gene features is still pending.

The selected-gene card also offers **View related papers**, currently a clearly
labeled fictional preview. A small navigation interface lets the paper-library
teammate connect their own screen using the selected gene's stable ID.
See [meeting preparation and unpublished issue drafts](docs/meeting-preparation.md)
for the proposed agreement and remaining integration work.
