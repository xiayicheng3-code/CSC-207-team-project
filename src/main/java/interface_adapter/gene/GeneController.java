package interface_adapter.gene;

import java.util.Set;
import use_case.gene.AddGeneInputData;
import use_case.gene.DeleteGeneInputData;
import use_case.gene.EditGeneInputData;
import use_case.gene.GeneInputBoundary;
import use_case.gene.SearchGeneInputData;

/**
 * Controller for gene management operations.
 */
public class GeneController {

    private final GeneInputBoundary interactor;

    /**
     * Creates a controller backed by the given gene use-case interactor.
     *
     * @param interactor the interactor handling gene operations
     */
    public GeneController(GeneInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Adds a new gene with the specified name and ortholog names.
     *
     * @param name the gene name
     * @param orthologNames the set of ortholog names associated with the gene
     */
    public void addGene(String name, Set<String> orthologNames) {
        AddGeneInputData inputData =
                new AddGeneInputData(name, orthologNames);

        interactor.addGene(inputData);
    }

    /**
     * Updates an existing gene's name and ortholog names.
     *
     * @param id the identifier of the gene to edit
     * @param name the updated gene name
     * @param orthologNames the updated set of ortholog names
     */
    public void editGene(String id, String name,
                         Set<String> orthologNames) {

        EditGeneInputData inputData =
                new EditGeneInputData(id, name, orthologNames);

        interactor.editGene(inputData);
    }

    /**
     * Deletes the gene with the specified identifier.
     *
     * @param id the identifier of the gene to delete
     */
    public void deleteGene(String id) {
        DeleteGeneInputData inputData =
                new DeleteGeneInputData(id);

        interactor.deleteGene(inputData);
    }

    /**
     * Searches for genes matching the given keyword.
     *
     * @param keyword the search keyword
     */
    public void searchGene(String keyword) {
        SearchGeneInputData inputData =
                new SearchGeneInputData(keyword);

        interactor.searchGene(inputData);
    }

    /**
     * Retrieves all stored genes.
     */
    public void getAllGenes() {
        interactor.getAllGenes();
    }
}