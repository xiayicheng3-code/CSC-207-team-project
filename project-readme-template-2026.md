# Research Paper Manager

## Team Information

### Team Members
- Yicheng Xia
- Haixin Wang
- Tony Shi
- Yixin Xu
- William Chen

---

## Project Description

Students and researchers can find papers about a gene, keep notes on what they read, and explore recorded relationships between genes.

### Domain

Academic research

---

## User Stories

## 1. Search the Paper

### User Story 1.1  Search Papers
As a bioinformatics student, I want to find research papers about genes of interest, so that I can conduct my research in an organized manner.

### User Story 1.2  Adjust Search Result Count
As a bioinformatics student, I want to change the number of papers shown on the search results page, so that I can control how many papers I review at once.

### User Story 1.3  View Paper Details
As a researcher, I want to view a paper's URL, title, authors, and abstract, so that I can determine whether the paper is relevant to my research.

## 2. Build Personal Paper Library

### User Story 2.1  Save Papers
As a researcher, I want to save links to research papers, so that I can easily access them again in the future.

### User Story 2.2  Remove Papers
As a researcher, I want to remove papers from my saved collection, so that I can keep my research library focused on the most relevant and useful literature.

### User Story 2.3  Organize Papers by Gene
As a bioinformatics student, I want to organize papers based on different genes, so that I can learn about their relationships with my genes of interest.

### User Story 2.4  View Saved Papers
As a researcher, I want to view all my saved papers, so that I can easily access and review my research collection.

### User Story 2.5  View Papers by Gene
As a researcher, I want to view my saved papers under different gene categories, so that I can find literature associated with a specific gene.

## 3. Gene Interaction Management

### User Story 3.1  Add Genes
As a bioinformatics student, I want to add genes of interest to my collection, so that I can organize and explore their biological relationships.

### User Story 3.2  Remove Genes
As a bioinformatics student, I want to remove genes from my collection, so that I can keep my gene collection relevant to my research.

### User Story 3.3  Open Genes in Genome Browser
As a bioinformatics student, I want to open genes in the UCSC Genome Browser, so that I can explore their genomic locations and related information.

### User Story 3.4  Create Gene Relationships
As a researcher, I want to create relationships between different genes, so that I can record and organize their biological interactions.

### User Story 3.5  Edit Gene Relationships
As a researcher, I want to edit existing gene relationships, so that I can update the information based on new research findings.

### User Story 3.6  Remove Gene Relationships
As a researcher, I want to remove existing gene relationships, so that I can correct inaccurate or outdated information.

### User Story 3.7  Visualize Gene Relationships
As a bioinformatics student, I want to visualize relationships between genes in a graph, so that I can better understand how different genes interact with each other.

## 4. PDF Management

### User Story 4.1  Upload PDFs
As a researcher, I want to upload research papers in PDF format, so that I can store and manage my research materials in one place.

### User Story 4.2 Associate PDFs with Papers
As a researcher, I want to associate uploaded PDFs with papers in my personal library, so that I can easily access the full text of my saved papers.

### User Story 4.3 Open PDFs
As a researcher, I want to open uploaded PDFs, so that I can read the full text of research papers.

### User Story 4.4 Delete PDFs
As a researcher, I want to delete uploaded PDFs, so that I can remove unnecessary files from my research library.

## Optional User Stories (If Time Permits)

### User Story 4.5 Extract Text from PDFs
As a researcher, I want to extract text from uploaded PDFs, so that I can easily access and use information from research papers.

### User Story 4.6 View PDFs Inside the Application
As a researcher, I want to view uploaded PDFs directly within the application, so that I can read research papers without opening an external PDF reader.

## 5. Comment on a Paper

### User Story 5.1 Add Comments
As a researcher, I want to write comments under a paper's abstract, so that I can keep track of what the paper is talking about and share key information extracted from it.

### User Story 5.2 Edit Comments
As a researcher, I want to edit my previous comments, so that I can correct mistakes or update information based on new findings.

### User Story 5.3  Delete Comments
As a researcher, I want to delete my previous comments, so that I can remove outdated or irrelevant information.

### User Story 5.4  View Comments
As a researcher, I want to view comments under research papers, so that I can review previously recorded information and learn from other researchers' discussions.

## 6. Manage User Account

### User Story 6.1 Create Account
As a user, I want to create an account, so that my personal research records can be kept private and secure.

### User Story 6.2 Log In
As a user, I want to log into my account, so that I can access my saved papers, comments, and other research records.

### User Story 6.3 Log Out
As a user, I want to log out of my account, so that the next person opening the application cannot access or modify my personal research records.

---

## Proposed MVP and contributors

These roles reflect contributions on this branch and the division discussed by the team. The team still needs to confirm which stories it will demonstrate.

| Contributor | User goal | Status in this version |
| --- | --- | --- |
| Yicheng Xia | Find papers about a gene and inspect a result (1.1–1.3). | Search and details are available in the signed-in workspace. |
| Yixin Xu | Keep a personal reading list and find saved papers by gene (2.1–2.5). | Save and remove components exist. The persistent library, tagging, and library screen still need to be connected. |
| Haixin Wang | Collect genes and maintain relationships between them (3.1–3.6). | Both of Haixin's in-memory DAOs serve the management screen and graph. Users can add genes and record directed or undirected relationships. Removal, relationship editing, and the genome-browser action remain pending. |
| Tony Shi | Attach a PDF to a paper and retrieve it later (4.1–4.4). | PDF entity and workflow plan exist. Upload, attach, open, and delete are pending. |
| William Chen | Keep notes on papers under an account (5.1–5.4, 6.1–6.3) and explore recorded gene relationships (3.7). | Accounts and comments work on search results. The graph displays supplied records. The interactive demo has fictional records. |

### A researcher revisits a paper

1. Sign in, search for a gene, and select a paper.
2. Open its comments and add a private note. The note appears under that paper. A blank note prompts the researcher to enter text.
3. Sign out, restart the app, and sign in again. Open the same paper to read or edit the note. A different account can read shared comments and sees only its own private notes.

### A researcher explores a gene

1. Sign in and use **Manage genes** to add two genes. Select them as the left and right endpoints, name the relationship, choose whether it is directed, and save it.
2. Open **Gene graph**, click **Refresh**, and select a gene. The details show the relationship label and both endpoints. An arrow points from the gene chosen as the left endpoint to the one chosen as the right endpoint. Different labels between the same pair remain separate.
3. Switch accounts to see a separate collection. Returning to the first account during the same app run restores its records. Restarting clears the gene and relationship stores. A saved graph snapshot can be shown if a source read fails.

## APIs and storage

- arXiv supplies preprint metadata and abstracts through its Atom search API. Europe PMC supplies biomedical paper metadata and, when available, text-mined annotations. [arXiv API](https://info.arxiv.org/help/api/user-manual.html) · [Europe PMC API](https://europepmc.org/RestfulWebService)
- NCBI E-utilities was proposed for gene normalization. The current search code uses local extraction rules and Europe PMC annotations.
- Accounts and salted password hashes, paper comments, and per-account graph snapshots are saved under `data/`. Comments use the paper URL as their identifier. The proposed persistent paper library would associate each saved paper with its link, PDF path, and gene tags.

## Design diagrams

### Graph dependencies

The graph use case owns the interfaces for reading a collection, caching a snapshot, and presenting the result. The concrete data adapters and presenter implement these interfaces. Swing drawing and file paths are outside the use case.

```mermaid
classDiagram
    VisualizeGenesController --> VisualizeGenesInputBoundary
    VisualizeGenesInteractor ..|> VisualizeGenesInputBoundary
    VisualizeGenesInteractor --> GeneGraphDataAccessInterface
    VisualizeGenesInteractor --> GeneGraphCacheInterface
    VisualizeGenesInteractor --> VisualizeGenesOutputBoundary
    TeamGeneGraphDataAccessObject ..|> GeneGraphDataAccessInterface
    FileGeneGraphCache ..|> GeneGraphCacheInterface
    VisualizeGenesPresenter ..|> VisualizeGenesOutputBoundary
    VisualizeGenesPresenter --> GeneGraphViewModel
    GeneGraphView --> GeneGraphViewModel
    GeneGraphView --> VisualizeGenesController
```

### What happens when the researcher opens the graph

```mermaid
sequenceDiagram
    participant V as GeneGraphView
    participant C as VisualizeGenesController
    participant I as VisualizeGenesInteractor
    participant S as TeamGeneGraphDataAccessObject
    participant F as FileGeneGraphCache
    participant P as VisualizeGenesPresenter
    participant M as GeneGraphViewModel
    V->>C: execute(username)
    C->>I: execute(input)
    I->>S: loadForUser(username)
    S-->>I: GeneGraph with nodes and edges
    I->>F: save(username, graph)
    I->>P: prepareSuccessView(output)
    P->>M: show graph details
    M-->>V: notify registered listener to redraw
```

### Design choices

- **Single responsibility.** The comments use cases check visibility and authorship. The presenter formats an author's name, timestamp, and excerpt. Changing how a date appears therefore leaves the permission rules alone.
- **Dependency inversion.** The graph interactor asks its source interface for one account's graph. The same use case works with the team's genes, a fictional demo, or a test source that simulates a read failure.
- **Template Method.** In `AbstractCommentInteractor`, the final `execute` method checks the session and paper, calls `perform`, and presents the visible comments. Add, edit, delete, and view each implement their own step. This gives all four operations the same visibility rules.
- **Adapter.** The team graph adapter maps each `Gene.getId()` to a node. Each `GeneInteraction` supplies its own ID, left and right gene IDs, label, and direction. A renamed gene keeps its connections because its ID stays the same.

[Run the app](README.md#run-the-app) · [Graph walkthrough](docs/gene-graph-demo.md) · [Integration guide](docs/local-integration.md)
