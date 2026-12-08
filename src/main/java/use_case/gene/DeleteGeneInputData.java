package use_case.gene;

/**
 * Input data identifying a gene to delete.
 */
public class DeleteGeneInputData {

    private final String id;

    /**
     * Creates input data for deleting a gene.
     *
     * @param id unique identifier of the gene to delete
     */
    public DeleteGeneInputData(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}