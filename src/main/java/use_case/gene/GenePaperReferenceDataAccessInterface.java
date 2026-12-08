package use_case.gene;

/**
 * Data access interface for checking whether a gene is referenced by any saved papers.
 */
public interface GenePaperReferenceDataAccessInterface {

    /**
     * Checks whether the given gene has any associated papers.
     *
     * @param geneId the identifier of the gene to check
     * @return {@code true} if at least one paper references the gene
     * @throws IllegalStateException if the current account's paper references cannot be checked.
     */
    boolean hasAssociatedPapers(String geneId);
}
