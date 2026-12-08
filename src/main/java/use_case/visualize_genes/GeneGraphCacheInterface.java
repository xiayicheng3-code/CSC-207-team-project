package use_case.visualize_genes;

import entity.GeneGraph;

/**
 * Cache interface for storing and retrieving per-user gene graph snapshots.
 */
public interface GeneGraphCacheInterface {
    /**
     * Saves the latest gene graph snapshot for the given user.
     *
     * @param username the username owning the snapshot
     * @param graph the gene graph snapshot to cache
     */
    void save(String username, GeneGraph graph);

    /**
     * Returns this user's last displayed snapshot, or null when none has been saved.
     */
    GeneGraph load(String username);
}
