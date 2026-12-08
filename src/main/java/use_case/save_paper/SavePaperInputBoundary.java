package use_case.save_paper;

/**
 * Input boundary for saving a paper to the user's library.
 */
public interface SavePaperInputBoundary {

    /**
     * Executes the save paper use case for the given input data.
     *
     * @param inputData the input data specifying the URL of the paper to save
     */
    void execute(SavePaperInputData inputData);
}
