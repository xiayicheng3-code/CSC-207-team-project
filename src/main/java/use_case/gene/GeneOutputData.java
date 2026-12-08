package use_case.gene;

import entity.Gene;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Output data for the gene management use case.
 */
public class GeneOutputData {

    private final List<GeneInfo> genes;
    private final String message;
    private final boolean dataChanged;

    /**
     * Creates output data from a list of gene entities.
     *
     * @param genes the gene entities to convert into output snapshots
     * @param message the status message to display
     * @param dataChanged whether the stored gene data changed
     */
    public GeneOutputData(List<Gene> genes,
                          String message,
                          boolean dataChanged) {

        List<GeneInfo> result = new ArrayList<>();

        for (Gene gene : genes) {
            result.add(new GeneInfo(gene));
        }

        this.genes = List.copyOf(result);
        this.message = message;
        this.dataChanged = dataChanged;
    }

    public List<GeneInfo> getGenes() {
        return genes;
    }

    public String getMessage() {
        return message;
    }

    public boolean isDataChanged() {
        return dataChanged;
    }

    /**
     * Immutable view data for a single gene.
     */
    public static class GeneInfo {

        private final String id;
        private final String name;
        private final Set<String> orthologNames;

        /**
         * Creates a gene snapshot from a gene entity.
         *
         * @param gene the gene entity to copy fields from
         */
        public GeneInfo(Gene gene) {
            this.id = gene.getId();
            this.name = gene.getName();
            this.orthologNames =
                    Set.copyOf(gene.getOrthologNames());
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
}
