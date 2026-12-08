package interface_adapter.organize_paper;

import java.util.List;
import use_case.organize_paper.OrganizePaperInputBoundary;
import use_case.organize_paper.OrganizePaperInputData;

/**
 * Controller for organizing papers by associating them with genes.
 */
public class OrganizePaperController {
    private final OrganizePaperInputBoundary interactor;

    /**
     * Creates a controller backed by the given organize-paper interactor.
     *
     * @param interactor the interactor handling paper organization
     */
    public OrganizePaperController(OrganizePaperInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Loads the current papers and available genes for organization.
     */
    public void load() {
        interactor.load();
    }

    /**
     * Associates the specified paper URL with the given list of gene identifiers.
     *
     * @param url the URL identifying the paper to organize
     * @param geneIds the identifiers of the genes to associate with the paper
     */
    public void execute(String url, List<String> geneIds) {
        interactor.execute(new OrganizePaperInputData(url, geneIds));
    }
}
