package use_case.gene;

import entity.Gene;
import java.util.List;

/**
 * Data access gateway for persisting, deleting, and querying {@link Gene} entities.
 */
public interface GeneDataAccessInterface {

    /**
     * Saves a new or updated gene record.
     *
     * @param gene gene entity to persist
     */
    void save(Gene gene);

    /**
     * Deletes the gene with the given identifier.
     *
     * @param id unique identifier of the gene to delete
     */
    void delete(String id);

    /**
     * Retrieves a gene by its unique identifier.
     *
     * @param id unique gene identifier
     * @return matching gene, or {@code null} if not found
     */
    Gene getGeneById(String id);

    /**
     * Retrieves a gene by its canonical name.
     *
     * @param name gene name to look up
     * @return matching gene, or {@code null} if not found
     */
    Gene getGeneByName(String name);

    /**
     * Searches stored genes matching the given keyword.
     *
     * @param keyword search query string
     * @return list of matching genes
     */
    List<Gene> searchGene(String keyword);

    /**
     * Checks whether a gene exists with the given identifier.
     *
     * @param id unique gene identifier
     * @return {@code true} if a matching gene exists, {@code false} otherwise
     */
    boolean existsById(String id);

    /**
     * Checks whether a gene exists with the given name.
     *
     * @param name gene name to check
     * @return {@code true} if a matching gene exists, {@code false} otherwise
     */
    boolean existsByName(String name);

    /**
     * Retrieves all stored genes.
     *
     * @return list of all genes
     */
    List<Gene> getAllGenes();
}