package data_access;

import entity.GeneGraph;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.visualize_genes.GeneGraphStorageException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FileGeneGraphCacheTest {
    @TempDir Path directory;

    private GeneGraph graph(String title) {
        return new GeneGraph(title, "Second line\nUnicode: α 中文", true,
                List.of(new GeneGraph.Node("a", "Gene A", "Description A"),
                        new GeneGraph.Node("b", "Gene B", "Description B"),
                        new GeneGraph.Node("isolated", "Gene C", "No edges")),
                List.of(new GeneGraph.Edge("one", "a", "b", "Example \"link\"", true),
                        new GeneGraph.Edge("two", "b", "a", "Undirected", false)));
    }

    @Test
    void graphSnapshotSurvivesRestartWithLabelsDirectionsAndIsolatedNodes() {
        Path file = directory.resolve("nested/graphs.json");
        new FileGeneGraphCache(file).save("Alice", graph("Alice graph"));
        GeneGraph reloaded = new FileGeneGraphCache(file).load("Alice");
        assertEquals("Alice graph", reloaded.getTitle());
        assertEquals("Second line\nUnicode: α 中文", reloaded.getDescription());
        assertTrue(reloaded.isSample());
        assertEquals(3, reloaded.getNodes().size());
        assertEquals("isolated", reloaded.getNodes().get(2).getId());
        assertEquals("Description A", reloaded.getNodes().get(0).getDescription());
        assertEquals("Example \"link\"", reloaded.getEdges().get(0).getLabel());
        assertEquals("a", reloaded.getEdges().get(0).getSourceId());
        assertEquals("b", reloaded.getEdges().get(0).getTargetId());
        assertTrue(reloaded.getEdges().get(0).isDirected());
        assertFalse(reloaded.getEdges().get(1).isDirected());
    }

    @Test
    void savingOneUsersLatestGraphPreservesOtherUsersAndMissingMeansNoSnapshot() {
        FileGeneGraphCache cache = new FileGeneGraphCache(directory.resolve("graphs.json"));
        assertNull(cache.load("Alice"));
        cache.save("Alice", graph("Old Alice"));
        cache.save("Bob", graph("Bob graph"));
        cache.save("Alice", graph("New Alice"));
        assertEquals("New Alice", cache.load("Alice").getTitle());
        assertEquals("Bob graph", cache.load("Bob").getTitle());
        assertNull(cache.load("Carol"));
    }

    @Test
    void malformedCacheIsReadLazilyAndNeverSilentlyOverwritten() throws Exception {
        Path file = directory.resolve("graphs.json");
        Files.writeString(file, "broken JSON");
        FileGeneGraphCache cache = assertDoesNotThrow(() -> new FileGeneGraphCache(file));
        assertThrows(GeneGraphStorageException.class, () -> cache.load("Alice"));
        assertThrows(GeneGraphStorageException.class, () -> cache.save("Alice", graph("New graph")));
        assertEquals("broken JSON", Files.readString(file));
    }

    @Test
    void unsupportedSchemaAndInvalidGraphTopologyAreRejected() throws Exception {
        Path file = directory.resolve("graphs.json");
        Files.writeString(file, "{\"version\":2,\"snapshots\":[]}");
        FileGeneGraphCache cache = new FileGeneGraphCache(file);
        assertThrows(GeneGraphStorageException.class, () -> cache.load("Alice"));
        Files.delete(file);
        cache.save("Alice", graph("Graph"));
        String damaged = Files.readString(file).replace("\"targetId\": \"b\"", "\"targetId\": \"missing\"");
        assertTrue(damaged.contains("\"missing\""));
        Files.writeString(file, damaged);
        assertThrows(GeneGraphStorageException.class, () -> cache.load("Alice"));
        assertThrows(GeneGraphStorageException.class, () -> cache.save("Alice", graph("Replacement")));
        assertEquals(damaged, Files.readString(file));
    }

    @Test
    void blockedStoragePathReportsFailureWithoutChangingExistingFile() throws Exception {
        Path blocked = directory.resolve("blocked");
        Files.writeString(blocked, "Existing file");
        FileGeneGraphCache cache = new FileGeneGraphCache(blocked.resolve("graphs.json"));
        assertThrows(GeneGraphStorageException.class, () -> cache.save("Alice", graph("Graph")));
        assertEquals("Existing file", Files.readString(blocked));
    }
}
