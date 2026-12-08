package use_case.gene;

import java.util.Set;

/**
 * Input data for updating an existing gene's name and orthologs.
 */
public class EditGeneInputData {

    private final String id;
    private final String name;
    private final Set<String> orthologNames;

    /**
     * Creates input data for editing an existing gene.
     *
     * @param id unique identifier of the gene to edit
     * @param name updated name of the gene
     * @param orthologNames updated set of ortholog names for the gene
     */
    public EditGeneInputData(String id, String name,
                             Set<String> orthologNames) {
        this.id = id;
        this.name = name;
        this.orthologNames = orthologNames;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<String> getOrthologNames() {
        return orthologNames;
    }
}