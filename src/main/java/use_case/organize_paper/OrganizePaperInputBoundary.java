package use_case.organize_paper;

/**
 * Input boundary for loading and organizing saved papers with gene tags.
 */
public interface OrganizePaperInputBoundary {

    /**
     * Loads the current user's saved papers and available gene tags.
     */
    void load();

    /**
     * Adds the selected gene tags to the specified saved paper.
     *
     * @param inputData the input data containing the paper URL and selected gene IDs
     */
    void execute(OrganizePaperInputData inputData);
}
