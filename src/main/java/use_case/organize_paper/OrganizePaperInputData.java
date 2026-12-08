package use_case.organize_paper;

import java.util.ArrayList;
import java.util.List;

/**
 * Input data for tagging a saved paper with one or more genes.
 */
public class OrganizePaperInputData {
    private final String url;
    private final List<String> geneIds;

    /**
     * Creates input data specifying the target paper URL and gene IDs to attach.
     *
     * @param url the URL of the saved paper to organize
     * @param geneIds the list of gene IDs to associate with the paper
     */
    public OrganizePaperInputData(String url, List<String> geneIds) {
        this.url = url;
        this.geneIds = geneIds == null ? List.of() : new ArrayList<>(geneIds);
    }

    public String getUrl() {
        return url;
    }

    public List<String> getGeneIds() {
        return new ArrayList<>(geneIds);
    }
}
