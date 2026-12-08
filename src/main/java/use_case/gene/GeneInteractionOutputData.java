package use_case.gene;

import entity.GeneInteraction;
import java.util.ArrayList;
import java.util.List;

/**
 * Output data for the gene interaction use case.
 */
public class GeneInteractionOutputData {

    private final List<InteractionInfo> interactions;
    private final String message;
    private final boolean dataChanged;

    /**
     * Creates output data from a list of gene interaction entities.
     *
     * @param interactions the gene interactions to convert into output snapshots
     * @param message the status message to display
     * @param dataChanged whether the stored interaction data changed
     */
    public GeneInteractionOutputData(
            List<GeneInteraction> interactions,
            String message,
            boolean dataChanged) {

        List<InteractionInfo> result = new ArrayList<>();

        for (GeneInteraction interaction : interactions) {
            result.add(new InteractionInfo(interaction));
        }

        this.interactions = List.copyOf(result);
        this.message = message;
        this.dataChanged = dataChanged;
    }

    public List<InteractionInfo> getInteractions() {
        return interactions;
    }

    public String getMessage() {
        return message;
    }

    public boolean isDataChanged() {
        return dataChanged;
    }

    /**
     * Immutable view data for a single gene interaction.
     */
    public static class InteractionInfo {

        private final String id;
        private final String leftGeneId;
        private final String rightGeneId;
        private final String leftGeneName;
        private final String rightGeneName;
        private final String relationshipName;
        private final boolean directed;
        private final String description;

        /**
         * Creates an interaction snapshot from a gene interaction entity.
         *
         * @param interaction the gene interaction entity to copy fields from
         */
        public InteractionInfo(GeneInteraction interaction) {
            this.id = interaction.getId();

            this.leftGeneId =
                    interaction.getLeftGene().getId();

            this.rightGeneId =
                    interaction.getRightGene().getId();

            this.leftGeneName =
                    interaction.getLeftGene().getName();

            this.rightGeneName =
                    interaction.getRightGene().getName();

            this.relationshipName =
                    interaction.getRelationshipName();

            this.directed = interaction.isDirected();
            this.description = interaction.getDescription();
        }

        public String getId() {
            return id;
        }

        public String getLeftGeneId() {
            return leftGeneId;
        }

        public String getRightGeneId() {
            return rightGeneId;
        }

        public String getLeftGeneName() {
            return leftGeneName;
        }

        public String getRightGeneName() {
            return rightGeneName;
        }

        public String getRelationshipName() {
            return relationshipName;
        }

        public boolean isDirected() {
            return directed;
        }

        public String getDescription() {
            return description;
        }
    }
}