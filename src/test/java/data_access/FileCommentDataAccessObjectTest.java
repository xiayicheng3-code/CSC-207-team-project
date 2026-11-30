package data_access;

import entity.Comment;
import entity.CommentVisibility;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.comments.CommentStorageException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class FileCommentDataAccessObjectTest {
    @TempDir Path directory;
    private static final Instant TIME = Instant.parse("2026-11-17T00:00:00Z");

    private Comment note(String id, String paper, String author, String text, CommentVisibility visibility) {
        return new Comment(id, paper, author, text, visibility, TIME, TIME);
    }

    @Test
    void jsonRoundTripPreservesMultilineUnicodeAuthorPaperAndVisibility() {
        Path path = directory.resolve("nested/comments.json");
        FileCommentDataAccessObject first = new FileCommentDataAccessObject(path);
        String text = "Quotes: \"BRCA1\"\n第二行 — α";
        first.add(note("one", "pmid:123", "Alice", text, CommentVisibility.PRIVATE));
        first.add(note("two", "pmid:456", "Bob", "Shared finding.", CommentVisibility.SHARED));
        FileCommentDataAccessObject restarted = new FileCommentDataAccessObject(path);
        Comment saved = restarted.findById("one");
        assertEquals(text, saved.getText());
        assertEquals("Alice", saved.getAuthor());
        assertEquals("pmid:123", saved.getPaperId());
        assertEquals(CommentVisibility.PRIVATE, saved.getVisibility());
        assertEquals(TIME, saved.getCreatedAt());
        assertEquals(1, restarted.findByPaper("pmid:123").size());
        assertEquals(CommentVisibility.SHARED, restarted.findById("two").getVisibility());
    }

    @Test
    void editingAndDeletingSurviveReload() {
        Path path = directory.resolve("comments.json");
        FileCommentDataAccessObject store = new FileCommentDataAccessObject(path);
        Comment original = note("one", "paper", "Alice", "Original", CommentVisibility.SHARED);
        store.add(original);
        store.update(original.withText("Updated", TIME.plusSeconds(1)));
        assertEquals("Updated", new FileCommentDataAccessObject(path).findById("one").getText());
        store.delete("one");
        assertNull(new FileCommentDataAccessObject(path).findById("one"));
    }

    @Test
    void duplicateIdsAndMissingRecordsAreRejected() {
        FileCommentDataAccessObject store = new FileCommentDataAccessObject(directory.resolve("comments.json"));
        Comment note = note("one", "paper", "Alice", "Original", CommentVisibility.PRIVATE);
        store.add(note);
        assertThrows(CommentStorageException.class, () -> store.add(note));
        assertThrows(CommentStorageException.class, () -> store.delete("missing"));
        assertThrows(CommentStorageException.class, () -> store.update(
                note("missing", "paper", "Alice", "Changed", CommentVisibility.PRIVATE)));
        assertEquals("Original", store.findById("one").getText());
    }

    @Test
    void updateCannotReassignAuthorPaperOrVisibility() {
        FileCommentDataAccessObject store = new FileCommentDataAccessObject(directory.resolve("comments.json"));
        store.add(note("one", "paper", "Alice", "Original", CommentVisibility.PRIVATE));
        assertThrows(CommentStorageException.class, () -> store.update(
                note("one", "paper", "Bob", "Changed", CommentVisibility.PRIVATE)));
        assertThrows(CommentStorageException.class, () -> store.update(
                note("one", "other", "Alice", "Changed", CommentVisibility.PRIVATE)));
        assertThrows(CommentStorageException.class, () -> store.update(
                note("one", "paper", "Alice", "Changed", CommentVisibility.SHARED)));
        assertEquals("Original", store.findById("one").getText());
    }

    @Test
    void malformedFileIsNotSilentlyReplaced() throws Exception {
        Path path = directory.resolve("comments.json");
        Files.writeString(path, "this is not valid JSON");
        assertThrows(CommentStorageException.class, () -> new FileCommentDataAccessObject(path));
        assertEquals("this is not valid JSON", Files.readString(path));
    }

    @Test
    void unsupportedFileVersionIsRejected() throws Exception {
        Path path = directory.resolve("comments.json");
        Files.writeString(path, "{\"version\":99,\"comments\":[]}");
        assertThrows(CommentStorageException.class, () -> new FileCommentDataAccessObject(path));
    }

    @Test
    void failedWriteDoesNotAddAnInMemoryComment() throws Exception {
        Path parent = directory.resolve("blocked");
        Files.writeString(parent, "not a directory");
        FileCommentDataAccessObject store = new FileCommentDataAccessObject(parent.resolve("comments.json"));
        assertThrows(CommentStorageException.class, () -> store.add(
                note("one", "paper", "Alice", "Text", CommentVisibility.PRIVATE)));
        assertNull(store.findById("one"));
    }
}
