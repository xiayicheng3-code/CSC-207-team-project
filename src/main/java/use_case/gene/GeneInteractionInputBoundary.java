package use_case.gene;

/**
 * Input boundary for managing gene interactions.
 */
public interface GeneInteractionInputBoundary {

    /**
     * Creates and saves a new gene interaction.
     *
     * @param inputData the input data describing the interaction to add
     */
    void addInteraction(AddGeneInteractionInputData inputData);

    /**
     * Updates an existing gene interaction.
     *
     * @param inputData the input data containing the updated interaction details
     */
    void editInteraction(EditGeneInteractionInputData inputData);

    /**
     * Deletes an existing gene interaction.
     *
     * @param inputData the input data identifying the interaction to delete
     */
    void deleteInteraction(DeleteGeneInteractionInputData inputData);

    /**
     * Retrieves all saved gene interactions.
     */
    void getAllInteractions();
}