package use_case.gene;

import entity.Gene;
import java.util.Set;

/**
 * Factory for constructing {@link Gene} entities.
 */
public class GeneFactory {

    /**
     * Creates a new {@link Gene} with the given name and ortholog names.
     *
     * @param name canonical name of the gene
     * @param orthologNames set of ortholog names associated with the gene
     * @return newly created gene entity
     */
    public Gene create(String name, Set<String> orthologNames) {
        return new Gene(name, orthologNames);
    }
}