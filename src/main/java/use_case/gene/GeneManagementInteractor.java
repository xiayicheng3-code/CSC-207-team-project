package use_case.gene;

import entity.Gene;
import entity.GeneInteraction;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Adds genes and relationships to one signed-in user's collection. */
public final class GeneManagementInteractor {
    private final GeneDataAccessInterface genes;
    private final GeneInteractionDataAccessInterface interactions;

    public GeneManagementInteractor(GeneDataAccessInterface genes, GeneInteractionDataAccessInterface interactions) {
        this.genes = genes;
        this.interactions = interactions;
    }

    public List<Gene> getGenes() {
        return genes.getAllGenes();
    }

    public Gene addGene(String name) {
        Gene gene = new Gene(Objects.toString(name, "").strip(), Set.of());
        if (genes.existsByName(gene.getName())) {
            throw new IllegalArgumentException("This gene is already in your collection.");
        }
        genes.save(gene);
        return gene;
    }

    public void addRelationship(String leftId, String rightId, String name, boolean directed) {
        Gene left = genes.getGeneById(leftId);
        Gene right = genes.getGeneById(rightId);
        if (left == null || right == null) {
            throw new IllegalArgumentException("Choose both genes from your collection.");
        }
        interactions.save(new GeneInteraction(left, right, Objects.toString(name, "").strip(), directed, ""));
    }
}
