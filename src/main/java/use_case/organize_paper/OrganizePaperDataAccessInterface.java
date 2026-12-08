package use_case.organize_paper;

import entity.PaperLibrary;

/**
 * Data access interface for loading and saving a user's paper library when organizing papers.
 */
public interface OrganizePaperDataAccessInterface {

    /**
     * Loads the paper library for the specified user.
     *
     * @param userId the identifier of the user whose paper library should be loaded
     * @return the user's paper library
     */
    PaperLibrary loadLibrary(String userId);

    /**
     * Saves the updated paper library for the specified user.
     *
     * @param userId the identifier of the user whose paper library should be saved
     * @param library the updated paper library to persist
     */
    void saveLibrary(String userId, PaperLibrary library);
}
