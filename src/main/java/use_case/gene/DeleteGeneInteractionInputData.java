package use_case.gene;

/**
 * Input data identifying a gene interaction to delete.
 */
public class DeleteGeneInteractionInputData {

    private final String id;

    /**
     * Creates input data for deleting a gene interaction.
     *
     * @param id unique identifier of the gene interaction to delete
     */
    public DeleteGeneInteractionInputData(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
