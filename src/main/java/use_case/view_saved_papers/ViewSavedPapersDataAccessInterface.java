package use_case.view_saved_papers;

import entity.PaperLibrary;

/**
 * Data access interface for loading a user's saved paper library.
 */
public interface ViewSavedPapersDataAccessInterface {
    /**
     * Loads the saved paper library for the given user.
     *
     * @param userId the identifier of the user
     * @return the user's saved paper library
     */
    PaperLibrary loadLibrary(String userId);
}
