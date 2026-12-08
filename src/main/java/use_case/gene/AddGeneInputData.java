package use_case.gene;

import java.util.Set;

/**
 * Input data for adding a new gene entry.
 */
public class AddGeneInputData {

    private final String name;
    private final Set<String> orthologNames;

    /**
     * Creates input data for adding a gene.
     *
     * @param name canonical name of the gene
     * @param orthologNames set of ortholog names associated with the gene
     */
    public AddGeneInputData(String name, Set<String> orthologNames) {
        this.name = name;
        this.orthologNames = orthologNames;
    }

    public String getName() {
        return name;
    }

    public Set<String> getOrthologNames() {
        return orthologNames;
    }
}