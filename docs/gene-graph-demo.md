# Gene relationship visualization — William Chen

This implements user story **3.7**: display genes and their recorded relationships
in a graph. It is a local Swing demonstration connected to the account workspace.
Gene creation, editing, removal, relationship management, and Genome Browser
navigation belong to the teammate implementing stories 3.1–3.6.

## Open it for the meeting

1. Close the running Research Paper Manager window.
2. Run `app.AccountDemoMain` again in IntelliJ.
3. Log in using an existing local account.
4. Select **Gene graph**, beside **Paper comments**.
5. Select Gene A in the graph or the dropdown to show its recorded connections.
6. Drag a node, drag the background to pan, or scroll to zoom. **Fit** shows the
   entire graph; **Rearrange** restarts its natural layout. **Motion on/off**
   controls the settling animation.
7. Select a gene and click **View related papers** to open a fictional preview
   of the proposed connection to the teammate's saved-paper feature. This is
   not a query of the actual saved-paper library.

The sample has six fictional genes, five example relationships, and one isolated
gene. The heading and description explicitly identify it as demo data. Gene F
shows the no-connections state. A line is an undirected recorded relationship;
an arrow is a directed recorded relationship. Labels describe the supplied
relationship, and the details panel shows its full label and endpoints.

These examples are not biological findings. The visualization does not infer
interactions from paper co-mentions, calculate gene interactions, or call an API.

## Use-case specification

- **Actor:** a signed-in researcher.
- **Precondition:** the application has a graph source for the current account.
- **Trigger:** select Gene graph or Refresh.
- **Main flow:** load a validated snapshot of the account's genes and
  relationships, save the snapshot locally, prepare display data, and draw nodes
and edges. Selecting a gene highlights its connections and shows its details.
- **Postcondition:** the graph is visible and its latest successfully saved
  snapshot is available on disk. Gene and relationship records are unchanged.
- **Empty data:** show an empty graph and zero counts. An isolated gene remains
  visible even when it has no relationships.
- **Source unavailable:** show this account's cached snapshot with an explicit
  notice that it may be out of date. If none exists, show an error with Refresh
  available. Never substitute another account's snapshot.
- **Cache save fails:** keep the fresh graph visible and explain that the
  snapshot was not saved.
- **Logout:** clear the displayed graph and selection. A new account starts on
  Paper comments and loads its own graph when it opens Gene graph.

## Before and after views

- Before opening the tab: the signed-in workspace shows Paper comments, with
  Gene graph available as the second tab.
- After opening: a dark graph canvas displays small circular gene nodes with
  subtle links. A compact toolbar provides gene selection, layout/zoom controls,
  and a motion toggle. Node labels sit below the dots; relationship labels stay
  in tooltips and selection details to reduce clutter.
- After selecting a node: its connections are highlighted, and a floating card
  shows the selected gene's ID, description, and connection list. Close the card
  or click the background to clear selection. Panning preserves the selection.
- Alternative views show an empty network or an explicitly labeled cached
  snapshot when the source cannot be reached.

The automated Swing previews are generated at
`target/graph-previews/workspace-graph-overview.png` and
`target/graph-previews/workspace-graph.png`. The student walkthrough can be
completed later; automated checks are separate from that manual demonstration.

## How to explain the code

1. **View:** `GeneGraphView` receives button and selection events;
   `GeneGraphPanel` paints the graph and handles visual movement/zoom.
2. **Controller:** `VisualizeGenesController` creates the input data and calls
   the interactor.
3. **Interactor:** `VisualizeGenesInteractor` loads data through a source
   interface and saves/falls back to a cache through another interface.
4. **Presenter:** `VisualizeGenesPresenter` converts the result into display
   data and updates `GeneGraphViewModel`.
5. **View model:** notifies the view to redraw. The inner graph entity and use
   case do not depend on Swing or file storage.

The visual styling is inspired by the supplied Obsidian screenshot, implemented
locally with Java Swing and Graphics2D. It does not copy Obsidian's source code
or depend on an Obsidian plugin.

The layout uses spring attraction along relationships and repulsion between
nodes. Motion settles and stops, can be paused, and stops while the graph is
hidden. The graph canvas only changes on-screen positions. Dragging, panning,
zooming, and selection never create, delete, or modify gene relationships.

## Contract for the gene-management teammate

Implement `GeneGraphDataAccessInterface.loadForUser(String username)` and pass
that adapter into `GeneGraphModule.create`, replacing
`DemoGeneGraphDataAccessObject` in the application builder. This method should
return a `GeneGraph` snapshot of the account's actual collection, including:

| Data | Fields |
| --- | --- |
| Graph | title, description, sample flag, nodes, edges |
| Gene node | stable ID, display label, description |
| Relationship edge | stable ID, source gene ID, target gene ID, label, directed flag |

The teammate can retain their own Gene/Relationship entities and map them to
these snapshot types. There is no need to replace their storage or CRUD logic.
IDs must be unique within their node/edge lists, and every relationship endpoint
must refer to a supplied node. Empty networks, self-links, and multiple edges
between the same genes are supported. Direction is used only when the source
explicitly supplies it. The adapter must return only the active account's
authorized graph.

The app obtains the username from the existing login session. The graph input
boundary is an internal application API, not an authenticated remote endpoint.
Do not pass an arbitrary username entered by an end user.

The present source and cache operations are small local reads/writes. If the
team replaces the source with slow network work, move loading to a background
worker and keep view updates on Swing's event thread.

## Saved graph and limitations

### Proposed connection to saved papers

The graph calls `RelatedPapersNavigator.openForGene(geneId, geneLabel)` when the
selected-gene button is clicked. The ID is passed unchanged; the label is for
display only. The default meeting application injects
`app.DemoRelatedPapersNavigator`, which shows fixed, explicitly fictional paper
examples. Gene F has no example papers. The preview does not save papers, add
tags, or invent biological relationships.

The paper-library teammate can replace this navigator with their story 2.5
controller/view and read the current user from the shared session. They retain
their own Paper entity, storage, and filtering rules. The graph does not need
to know those details, which limits dependencies between the two features.
The navigator is optional; when omitted, the related-paper button is disabled.

This hook and the choice to expose it from the graph are local proposals to
agree on at the meeting. See [meeting preparation](meeting-preparation.md) for
the integration decisions and local GitHub issue drafts.

### Graph cache

- Default cache file: `data/gene-graphs.json`, ignored by Git.
- Set `-Dcsc207.graph.cache=/absolute/path/gene-graphs.json` to use another file.
- The versioned JSON file contains a graph snapshot for each username.
- The cache stores graph content (nodes, edges, labels, directions), not
  temporary node positions, selected nodes, or zoom settings. Reopening lays
  out the graph again.
- A fresh source result is preferred. A cached snapshot is used only when the
  source reports a loading failure. The demo source is always available.
- A malformed cache is not silently overwritten; a fresh graph can still be
  viewed with a save warning.
- This is local persistence for one running application, not cloud sharing.
- The force layout is intended for small networks; larger datasets may need
  filtering or a more scalable layout algorithm.

## Decisions for tomorrow's meeting

William's account, comments, and visualization demos are implemented locally.
Before integration, agree on:

1. The real gene and relationship data fields and stable identifiers supplied
   by the gene-management teammate.
2. The real paper IDs and metadata supplied to the comments module.
3. Whether comments remain private, shared, or support both modes.
4. How these tabs fit the team's main workspace and shared login session.
5. Whether the graph persistence requirement includes the visual arrangement,
   in addition to the saved graph content already implemented.

The team's external API integration and other members' features remain separate
work. Review and test the integrated application before merging. No remote push
or merge is part of preparing this local demo.

## Internal verification

`mvn test` runs the project checks. Graph coverage includes snapshot validation,
fresh loads, per-account cache separation and reloads, cache/source errors,
fallback notices, empty data, and the signed-in graph screen and logout flow.
