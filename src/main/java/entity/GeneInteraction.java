package entity;

import java.util.UUID;

/**
 * Represents a directed or undirected relationship
 * between two genes.
 */
public class GeneInteraction {

    private final String id;
    private final Gene leftGene;
    private final Gene rightGene;
    private String relationshipName;
    private boolean directed;
    private String description;

    /**
     * Creates a gene interaction with a generated identifier.
     *
     * @param leftGene the source or first gene in the interaction
     * @param rightGene the target or second gene in the interaction
     * @param relationshipName the label describing the relationship
     * @param directed {@code true} if the relationship is directed, {@code false} otherwise
     * @param description optional additional details about the interaction
     * @throws IllegalArgumentException if either gene is {@code null} or {@code relationshipName} is blank
     */
    public GeneInteraction(Gene leftGene, Gene rightGene,
                           String relationshipName,
                           boolean directed,
                           String description) {
        this(UUID.randomUUID().toString(), leftGene, rightGene,
                relationshipName, directed, description);
    }

    /**
     * Creates a gene interaction with an explicit identifier.
     *
     * @param id the unique interaction identifier
     * @param leftGene the source or first gene in the interaction
     * @param rightGene the target or second gene in the interaction
     * @param relationshipName the label describing the relationship
     * @param directed {@code true} if the relationship is directed, {@code false} otherwise
     * @param description optional additional details about the interaction
     * @throws IllegalArgumentException if {@code id} is blank, either gene is {@code null}, or
     *     {@code relationshipName} is blank
     */
    public GeneInteraction(String id, Gene leftGene, Gene rightGene,
                           String relationshipName,
                           boolean directed,
                           String description) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Interaction ID cannot be empty.");
        }

        this.id = id;
        if (leftGene == null || rightGene == null) {
            throw new IllegalArgumentException(
                    "Both genes are required.");
        }

        this.leftGene = leftGene;
        this.rightGene = rightGene;

        setRelationshipName(relationshipName);
        setDirected(directed);
        setDescription(description);
    }

    public String getId() {
        return id;
    }

    public Gene getLeftGene() {
        return leftGene;
    }

    public Gene getRightGene() {
        return rightGene;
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

    /**
     * Sets the relationship name after verifying it is non-blank.
     *
     * @param relationshipName the new relationship name
     * @throws IllegalArgumentException if {@code relationshipName} is {@code null} or blank
     */
    public void setRelationshipName(String relationshipName) {
        if (relationshipName == null
                || relationshipName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Relationship name cannot be empty.");
        }

        this.relationshipName = relationshipName.trim();
    }

    public void setDirected(boolean directed) {
        this.directed = directed;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}