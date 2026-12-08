package use_case.view_papers_by_gene;

import entity.PaperLibrary;

/**
 * Data access interface for loading a user's saved paper library when filtering by gene.
 */
public interface ViewPapersByGeneDataAccessInterface {
    /**
     * Loads the saved paper library for the given user.
     *
     * @param userId the identifier of the user
     * @return the user's saved paper library
     */
    PaperLibrary loadLibrary(String userId);
}
