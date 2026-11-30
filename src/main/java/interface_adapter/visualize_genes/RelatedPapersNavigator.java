package interface_adapter.visualize_genes;

/**
 * Navigation hook for the teammate's papers-by-gene controller/view.
 * The ID is the lookup key; the label is only for display. The receiving feature
 * obtains the current account from the shared session and enforces its library scope.
 */
@FunctionalInterface
public interface RelatedPapersNavigator {
    void openForGene(String geneId, String geneLabel);
}
