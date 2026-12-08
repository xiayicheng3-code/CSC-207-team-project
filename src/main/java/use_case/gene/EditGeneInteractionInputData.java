package use_case.gene;

/**
 * Input data for modifying an existing gene interaction.
 */
public class EditGeneInteractionInputData {

    private final String id;
    private final String relationshipName;
    private final boolean directed;
    private final String description;

    /**
     * Creates input data for editing a gene interaction.
     *
     * @param id unique identifier of the interaction to edit
     * @param relationshipName updated relationship label
     * @param directed whether the interaction is directed
     * @param description updated textual description of the interaction
     */
    public EditGeneInteractionInputData(
            String id,
            String relationshipName,
            boolean directed,
            String description) {

        this.id = id;
        this.relationshipName = relationshipName;
        this.directed = directed;
        this.description = description;
    }

    public String getId() {
        return id;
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