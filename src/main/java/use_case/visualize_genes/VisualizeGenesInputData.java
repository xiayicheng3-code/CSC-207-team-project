package use_case.visualize_genes;

/**
 * Input data for the Visualize Genes use case identifying the target user.
 */
public final class VisualizeGenesInputData {
    private final String username;

    /**
     * Creates input data for visualizing the gene graph of the specified user.
     *
     * @param username the username whose gene graph should be visualized
     */
    public VisualizeGenesInputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
