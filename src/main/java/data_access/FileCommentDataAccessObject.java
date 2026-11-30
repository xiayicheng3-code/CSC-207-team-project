package data_access;

import entity.Comment;
import entity.CommentVisibility;
import use_case.comments.CommentDataAccessInterface;
import use_case.comments.CommentStorageException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** JSON storage for one running instance. Writes replace the file only after it is complete. */
public final class FileCommentDataAccessObject implements CommentDataAccessInterface {
    private final Path file;
    private final Map<String, Comment> comments = new LinkedHashMap<>();

    public FileCommentDataAccessObject(Path file) {
        this.file = file.toAbsolutePath();
        if (Files.exists(this.file)) { load(); }
    }

    private void load() {
        try {
            JSONObject root = new JSONObject(Files.readString(file, StandardCharsets.UTF_8));
            if (root.getInt("version") != 1) {
                throw new IllegalArgumentException("Unsupported comment file version.");
            }
            JSONArray rows = root.getJSONArray("comments");
            Map<String, Comment> loaded = new LinkedHashMap<>();
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                Comment comment = new Comment(row.getString("id"), row.getString("paperId"),
                        row.getString("author"), row.getString("text"),
                        CommentVisibility.valueOf(row.getString("visibility")),
                        Instant.parse(row.getString("createdAt")), Instant.parse(row.getString("updatedAt")));
                if (loaded.put(comment.getId(), comment) != null) {
                    throw new IllegalArgumentException("Duplicate comment ID.");
                }
            }
            comments.putAll(loaded);
        }
        catch (IOException | JSONException | IllegalArgumentException | DateTimeParseException exception) {
            throw new CommentStorageException("Could not read comments.", exception);
        }
    }

    @Override
    public synchronized List<Comment> findByPaper(String paperId) {
        return comments.values().stream().filter(comment -> comment.getPaperId().equals(paperId))
                .collect(Collectors.toList());
    }

    @Override
    public synchronized Comment findById(String id) { return comments.get(id); }

    @Override
    public synchronized void add(Comment comment) {
        if (comments.containsKey(comment.getId())) {
            throw new CommentStorageException("A comment with that ID already exists.", null);
        }
        Map<String, Comment> next = new LinkedHashMap<>(comments);
        next.put(comment.getId(), comment);
        persist(next);
    }

    @Override
    public synchronized void update(Comment comment) {
        Comment previous = comments.get(comment.getId());
        if (previous == null || !previous.getPaperId().equals(comment.getPaperId())
                || !previous.getAuthor().equals(comment.getAuthor())
                || previous.getVisibility() != comment.getVisibility()
                || !previous.getCreatedAt().equals(comment.getCreatedAt())) {
            throw new CommentStorageException("The original comment could not be matched.", null);
        }
        Map<String, Comment> next = new LinkedHashMap<>(comments);
        next.put(comment.getId(), comment);
        persist(next);
    }

    @Override
    public synchronized void delete(String id) {
        if (!comments.containsKey(id)) {
            throw new CommentStorageException("The comment no longer exists.", null);
        }
        Map<String, Comment> next = new LinkedHashMap<>(comments);
        next.remove(id);
        persist(next);
    }

    private void persist(Map<String, Comment> next) {
        JSONArray rows = new JSONArray();
        for (Comment comment : next.values()) {
            rows.put(new JSONObject().put("id", comment.getId()).put("paperId", comment.getPaperId())
                    .put("author", comment.getAuthor()).put("text", comment.getText())
                    .put("visibility", comment.getVisibility().name())
                    .put("createdAt", comment.getCreatedAt().toString())
                    .put("updatedAt", comment.getUpdatedAt().toString()));
        }
        String json = new JSONObject().put("version", 1).put("comments", rows).toString(2);
        Path temporary = null;
        try {
            Files.createDirectories(file.getParent());
            temporary = Files.createTempFile(file.getParent(), "comments-", ".tmp");
            Files.writeString(temporary, json, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
            comments.clear();
            comments.putAll(next);
        }
        catch (IOException exception) {
            throw new CommentStorageException("Could not save comments.", exception);
        }
        finally {
            if (temporary != null) {
                try { Files.deleteIfExists(temporary); }
                catch (IOException ignored) { /* Preserve the original storage error. */ }
            }
        }
    }
}
