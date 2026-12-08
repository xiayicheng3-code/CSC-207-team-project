package use_case.gene;

/**
 * Input data for creating a new interaction between two genes.
 */
public class AddGeneInteractionInputData {

    private final String leftGeneId;
    private final String rightGeneId;
    private final String type;
    private final String relationshipName;
    private final boolean directed;
    private final String description;

    /**
     * Creates input data for adding a gene interaction.
     *
     * @param leftGeneId identifier of the source or first gene
     * @param rightGeneId identifier of the target or second gene
     * @param type preset interaction type identifier, or custom type indicator
     * @param relationshipName display label for custom relationships
     * @param directed whether the interaction has a direction from left to right
     * @param description optional textual description of the interaction
     */
    public AddGeneInteractionInputData(
            String leftGeneId,
            String rightGeneId,
            String type,
            String relationshipName,
            boolean directed,
            String description) {

        this.leftGeneId = leftGeneId;
        this.rightGeneId = rightGeneId;
        this.type = type;
        this.relationshipName = relationshipName;
        this.directed = directed;
        this.description = description;
    }

    public String getLeftGeneId() {
        return leftGeneId;
    }

    public String getRightGeneId() {
        return rightGeneId;
    }

    public String getType() {
        return type;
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