package use_case.remove_paper;

/**
 * Input boundary for removing a paper from the user's library.
 */
public interface RemovePaperInputBoundary {

    /**
     * Executes the remove paper use case for the given input data.
     *
     * @param inputData the input data specifying the URL of the paper to remove
     */
    void execute(RemovePaperInputData inputData);

    /**
     * Checks whether the paper specified in the input data can be removed from the library.
     *
     * @param inputData the input data specifying the URL of the paper to check
     * @return true if the paper URL is non-blank and currently saved in the user's library
     */
    boolean canRemove(RemovePaperInputData inputData);
}
