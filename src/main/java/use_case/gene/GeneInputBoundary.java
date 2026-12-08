package use_case.gene;

/**
 * Input boundary for managing and querying genes.
 */
public interface GeneInputBoundary {

    /**
     * Adds a new gene based on the supplied input data.
     *
     * @param inputData input specifying the new gene's name and orthologs
     */
    void addGene(AddGeneInputData inputData);

    /**
     * Updates an existing gene based on the supplied input data.
     *
     * @param inputData input specifying the gene identifier and updated attributes
     */
    void editGene(EditGeneInputData inputData);

    /**
     * Deletes an existing gene identified by the supplied input data.
     *
     * @param inputData input specifying the identifier of the gene to delete
     */
    void deleteGene(DeleteGeneInputData inputData);

    /**
     * Searches for genes matching the keyword in the supplied input data.
     *
     * @param inputData input containing the search keyword
     */
    void searchGene(SearchGeneInputData inputData);

    /**
     * Loads and presents all stored genes.
     */
    void getAllGenes();
}