package interface_adapter.gene;

import use_case.gene.AddGeneInteractionInputData;
import use_case.gene.DeleteGeneInteractionInputData;
import use_case.gene.EditGeneInteractionInputData;
import use_case.gene.GeneInteractionInputBoundary;

/**
 * Controller for gene interaction management operations.
 */
public class GeneInteractionController {

    private final GeneInteractionInputBoundary interactor;

    /**
     * Creates a controller backed by the given gene interaction interactor.
     *
     * @param interactor the interactor handling gene interaction operations
     */
    public GeneInteractionController(
            GeneInteractionInputBoundary interactor) {

        this.interactor = interactor;
    }

    /**
     * Adds a new interaction between two genes.
     *
     * @param leftGeneId the identifier of the first gene
     * @param rightGeneId the identifier of the second gene
     * @param type the interaction type
     * @param relationshipName the name of the relationship
     * @param directed whether the interaction is directed
     * @param description a description of the interaction
     */
    public void addInteraction(
            String leftGeneId,
            String rightGeneId,
            String type,
            String relationshipName,
            boolean directed,
            String description) {

        AddGeneInteractionInputData inputData =
                new AddGeneInteractionInputData(
                        leftGeneId,
                        rightGeneId,
                        type,
                        relationshipName,
                        directed,
                        description);

        interactor.addInteraction(inputData);
    }

    /**
     * Updates an existing gene interaction.
     *
     * @param id the identifier of the interaction to edit
     * @param relationshipName the updated relationship name
     * @param directed whether the interaction is directed
     * @param description the updated interaction description
     */
    public void editInteraction(
            String id,
            String relationshipName,
            boolean directed,
            String description) {

        EditGeneInteractionInputData inputData =
                new EditGeneInteractionInputData(
                        id,
                        relationshipName,
                        directed,
                        description);

        interactor.editInteraction(inputData);
    }

    /**
     * Deletes the gene interaction with the specified identifier.
     *
     * @param id the identifier of the interaction to delete
     */
    public void deleteInteraction(String id) {

        DeleteGeneInteractionInputData inputData =
                new DeleteGeneInteractionInputData(id);

        interactor.deleteInteraction(inputData);
    }

    /**
     * Retrieves all stored gene interactions.
     */
    public void getAllInteractions() {
        interactor.getAllInteractions();
    }
}