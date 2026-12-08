package entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PaperLibrary {

    private final List<String> savedUrls;
    private final Map<String, String> paperTitles = new LinkedHashMap<>();

    /** Restores locally stored metadata only for an existing saved paper. */
    public void restoreTitle(String url, String title) {
        if (containsPaper(url) && title != null && !title.isBlank()) {
            paperTitles.put(url, title.trim());
        }
    }

    public Map<String, String> getPaperTitles() {
        return Map.copyOf(paperTitles);
    }
    // Personal tags are attached to a saved URL, not to shared search results.
    private final Map<String, Set<String>> geneTags = new LinkedHashMap<>();

    public PaperLibrary() {
        this.savedUrls = new ArrayList<>();
    }

    public boolean savePaper(String url) {
        return savePaper(url, null);
    }

    public boolean savePaper(String url, String title) {
        if (savedUrls.contains(url)) {
            return false;
        }
        savedUrls.add(url);
        if (title != null && !title.isBlank()) {
            paperTitles.put(url, title.trim());
        }
        return true;
    }

    public boolean removePaper(String url) {
        paperTitles.remove(url);
        geneTags.remove(url);
        return savedUrls.remove(url);
    }

    public boolean addGeneTag(String url, String geneId) {
        if (!containsPaper(url)) {
            throw new IllegalArgumentException("Paper is not in this library.");
        }
        if (geneId == null || geneId.isBlank()) {
            throw new IllegalArgumentException("Gene ID cannot be empty.");
        }
        return geneTags.computeIfAbsent(url, key -> new LinkedHashSet<>()).add(geneId);
    }

    public List<String> getGeneTags(String url) {
        return List.copyOf(geneTags.getOrDefault(url, Set.of()));
    }

    public boolean containsPaper(String url) {
        return savedUrls.contains(url);
    }

    public List<String> getSavedUrls() {
        return List.copyOf(savedUrls);
    }
}
