package use_case.gene;

/** The two selected gene IDs and the relationship recorded between them. */
public final class AddGeneRelationshipInputData {
    private final String leftId;
    private final String rightId;
    private final String name;
    private final boolean directed;

    public AddGeneRelationshipInputData(String leftId, String rightId, String name, boolean directed) {
        this.leftId = leftId;
        this.rightId = rightId;
        this.name = name;
        this.directed = directed;
    }

    public String getLeftId() {
        return leftId;
    }

    public String getRightId() {
        return rightId;
    }

    public String getName() {
        return name;
    }

    public boolean isDirected() {
        return directed;
    }
}
