package use_case.gene;

import entity.GeneInteraction;
import java.util.List;

/**
 * Data access gateway for persisting, deleting, and querying {@link GeneInteraction} entities.
 */
public interface GeneInteractionDataAccessInterface {

    /**
     * Saves a new or updated gene interaction.
     *
     * @param interaction gene interaction entity to persist
     */
    void save(GeneInteraction interaction);

    /**
     * Deletes the gene interaction with the given identifier.
     *
     * @param id unique identifier of the interaction to delete
     */
    void delete(String id);

    /**
     * Retrieves a gene interaction by its unique identifier.
     *
     * @param id unique interaction identifier
     * @return matching gene interaction, or {@code null} if not found
     */
    GeneInteraction getInteractionById(String id);

    /**
     * Checks whether a gene interaction exists with the given identifier.
     *
     * @param id unique interaction identifier
     * @return {@code true} if a matching interaction exists, {@code false} otherwise
     */
    boolean existsById(String id);

    /**
     * Retrieves all stored gene interactions.
     *
     * @return list of all gene interactions
     */
    List<GeneInteraction> getAllInteractions();

    /**
     * Retrieves all interactions involving the specified gene.
     *
     * @param geneId unique identifier of the gene
     * @return list of interactions connected to the gene
     */
    List<GeneInteraction> getInteractionsByGeneId(String geneId);

    /**
     * Retrieves all interactions connecting the two specified genes.
     *
     * @param geneId1 identifier of the first gene
     * @param geneId2 identifier of the second gene
     * @return list of interactions between the two genes
     */
    List<GeneInteraction> getInteractionsBetweenGenes(
            String geneId1, String geneId2);
}