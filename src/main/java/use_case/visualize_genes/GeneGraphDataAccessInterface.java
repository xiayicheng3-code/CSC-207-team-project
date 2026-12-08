package use_case.visualize_genes;

import entity.GeneGraph;

/**
 * Implement with the team's gene library; visualization does not change that library.
 */
public interface GeneGraphDataAccessInterface {
    /**
     * Loads the current gene graph for the given user without modifying the underlying library.
     *
     * @param username the username whose gene graph should be loaded
     * @return the user's gene graph
     */
    GeneGraph loadForUser(String username);
}
