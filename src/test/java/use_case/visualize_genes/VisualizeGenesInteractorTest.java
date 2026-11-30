package use_case.visualize_genes;

import entity.GeneGraph;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class VisualizeGenesInteractorTest {
    private final MemoryCache cache = new MemoryCache();
    private final Output output = new Output();

    private GeneGraph graph(String title) {
        return new GeneGraph(title, "", false, List.of(new GeneGraph.Node("a", "Gene A", "")), List.of());
    }

    private VisualizeGenesInteractor interactor(GeneGraphDataAccessInterface source) {
        return new VisualizeGenesInteractor(source, cache, output);
    }

    @Test
    void missingAccountNeverTouchesSourceOrCache() {
        VisualizeGenesInteractor useCase = interactor(user -> { fail("No account must not read a graph"); return null; });
        useCase.execute(null);
        useCase.execute(new VisualizeGenesInputData(null));
        useCase.execute(new VisualizeGenesInputData("  "));
        assertEquals(3, output.failures);
        assertNull(output.data);
        assertEquals(0, cache.reads);
        assertEquals(0, cache.writes);
    }

    @Test
    void freshGraphIsDisplayedAndCachedForTheRequestedAccount() {
        GeneGraph fresh = graph("Fresh");
        interactor(user -> { assertEquals("Alice", user); return fresh; })
                .execute(new VisualizeGenesInputData("Alice"));
        assertSame(fresh, output.data.getGraph());
        assertSame(fresh, cache.saved.get("Alice"));
        assertEquals("Alice", output.data.getUsername());
        assertFalse(output.data.isCached());
        assertEquals(0, output.failures);
    }

    @Test
    void successfulEmptyGraphReplacesAnOlderNonemptySnapshot() {
        cache.saved.put("Alice", graph("Older graph"));
        GeneGraph empty = new GeneGraph("No genes", "", false, List.of(), List.of());
        interactor(user -> empty).execute(new VisualizeGenesInputData("Alice"));
        assertSame(empty, output.data.getGraph());
        assertSame(empty, cache.saved.get("Alice"));
    }

    @Test
    void cacheWriteFailureDoesNotHideFreshGraphOrClaimItWasSaved() {
        cache.failWrite = true;
        GeneGraph fresh = graph("Fresh");
        interactor(user -> fresh).execute(new VisualizeGenesInputData("Alice"));
        assertSame(fresh, output.data.getGraph());
        assertTrue(output.data.getStatus().contains("could not be saved"));
        assertFalse(output.data.isCached());
        assertEquals(0, output.failures);
    }

    @Test
    void unavailableSourceUsesOnlyThisUsersSnapshotAndMarksItStale() {
        GeneGraph alice = graph("Alice graph");
        cache.saved.put("Alice", alice);
        cache.saved.put("Bob", graph("Bob graph"));
        interactor(user -> { throw unavailable(); }).execute(new VisualizeGenesInputData("Alice"));
        assertSame(alice, output.data.getGraph());
        assertTrue(output.data.isCached());
        assertTrue(output.data.getStatus().contains("out of date"));
        assertEquals(0, cache.writes);
    }

    @Test
    void unavailableSourceDoesNotBorrowAnotherAccountsSnapshot() {
        cache.saved.put("Alice", graph("Alice graph"));
        interactor(user -> { throw unavailable(); }).execute(new VisualizeGenesInputData("Bob"));
        assertNull(output.data);
        assertTrue(output.error.contains("no saved snapshot"));
    }

    @Test
    void failedSourceAndUnreadableCacheShowFailure() {
        cache.failRead = true;
        interactor(user -> { throw unavailable(); }).execute(new VisualizeGenesInputData("Alice"));
        assertNull(output.data);
        assertTrue(output.error.contains("could not be loaded"));
    }

    @Test
    void nullSourceResultIsUnavailableInsteadOfAnEmptyGraph() {
        GeneGraph old = graph("Older snapshot");
        cache.saved.put("Alice", old);
        interactor(user -> null).execute(new VisualizeGenesInputData("Alice"));
        assertSame(old, output.data.getGraph());
        assertTrue(output.data.isCached());
    }

    private static GeneGraphStorageException unavailable() {
        return new GeneGraphStorageException("Unavailable for test", null);
    }

    private static final class MemoryCache implements GeneGraphCacheInterface {
        private final Map<String, GeneGraph> saved = new HashMap<>();
        private boolean failRead;
        private boolean failWrite;
        private int reads;
        private int writes;
        public GeneGraph load(String username) {
            reads++;
            if (failRead) { throw unavailable(); }
            return saved.get(username);
        }
        public void save(String username, GeneGraph graph) {
            writes++;
            if (failWrite) { throw unavailable(); }
            saved.put(username, graph);
        }
    }

    private static final class Output implements VisualizeGenesOutputBoundary {
        private VisualizeGenesOutputData data;
        private String error;
        private int failures;
        public void prepareSuccessView(VisualizeGenesOutputData result) { data = result; }
        public void prepareFailView(String message) { error = message; failures++; }
    }
}
