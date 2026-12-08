package entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Stores a user's saved paper URLs and personal gene tags associated with each saved paper.
 */
public class PaperLibrary {

    private final List<String> savedUrls;
    // Personal tags are attached to a saved URL, not to shared search results.
    private final Map<String, Set<String>> geneTags = new LinkedHashMap<>();

    /**
     * Creates an empty paper library.
     */
    public PaperLibrary() {
        this.savedUrls = new ArrayList<>();
    }

    /**
     * Saves a paper URL to the library if it is not already saved.
     *
     * @param url the URL of the paper to save
     * @return {@code true} if the paper was added, {@code false} if it was already saved
     */
    public boolean savePaper(String url) {
        if (savedUrls.contains(url)) {
            return false;
        }
        savedUrls.add(url);
        return true;
    }

    /**
     * Removes a saved paper URL and its associated gene tags from the library.
     *
     * @param url the URL of the paper to remove
     * @return {@code true} if the paper was removed, {@code false} if it was not present
     */
    public boolean removePaper(String url) {
        geneTags.remove(url);
        return savedUrls.remove(url);
    }

    /**
     * Associates a gene tag with a saved paper in this library.
     *
     * @param url the URL of the saved paper
     * @param geneId the gene identifier or tag to attach
     * @return {@code true} if the tag was added, {@code false} if it was already attached
     * @throws IllegalArgumentException if the paper is not in the library or {@code geneId} is blank
     */
    public boolean addGeneTag(String url, String geneId) {
        if (!containsPaper(url)) {
            throw new IllegalArgumentException("Paper is not in this library.");
        }
        if (geneId == null || geneId.isBlank()) {
            throw new IllegalArgumentException("Gene ID cannot be empty.");
        }
        return geneTags.computeIfAbsent(url, key -> new LinkedHashSet<>()).add(geneId);
    }

    /**
     * Returns an immutable list of gene tags associated with the given paper URL.
     *
     * @param url the URL of the paper
     * @return the gene tags attached to the paper, or an empty list if none exist
     */
    public List<String> getGeneTags(String url) {
        return List.copyOf(geneTags.getOrDefault(url, Set.of()));
    }

    /**
     * Checks whether the given paper URL is saved in this library.
     *
     * @param url the paper URL to check
     * @return {@code true} if the paper is saved, {@code false} otherwise
     */
    public boolean containsPaper(String url) {
        return savedUrls.contains(url);
    }

    public List<String> getSavedUrls() {
        return List.copyOf(savedUrls);
    }
}
