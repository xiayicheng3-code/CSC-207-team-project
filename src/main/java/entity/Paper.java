package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a research paper with its title, authors, URL, and associated gene tags.
 */
public class Paper {

    private final String title;
    private final List<String> authors;
    private final String url;
    private final List<String> genes;

    /**
     * Creates a paper entity with validated metadata and initial gene tags.
     *
     * @param title the title of the paper
     * @param authors the list of paper authors
     * @param url the URL associated with the paper
     * @param genes the initial list of gene tags
     * @throws IllegalArgumentException if {@code title} is blank, either list is {@code null}, or a gene tag is blank
     */
    public Paper(String title, List<String> authors,
                 String url, List<String> genes) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        if (authors == null || genes == null) {
            throw new IllegalArgumentException("Lists cannot be null");
        }

        this.title = title;
        this.authors = new ArrayList<>(authors);
        this.url = url;
        this.genes = new ArrayList<>();

        for (String gene : genes) {
            addGene(gene);
        }
    }

    public String getTitle() {
        return title;
    }

    public List<String> getAuthors() {
        return new ArrayList<>(authors);
    }

    public String getUrl() {
        return url;
    }

    public List<String> getGenes() {
        return new ArrayList<>(genes);
    }

    /**
     * Adds a gene tag to this paper if it is not already present.
     *
     * @param gene the gene tag to add
     * @throws IllegalArgumentException if {@code gene} is {@code null} or blank
     */
    public void addGene(String gene) {
        if (gene == null || gene.trim().isEmpty()) {
            throw new IllegalArgumentException("Gene tag cannot be empty");
        }

        if (!genes.contains(gene)) {
            genes.add(gene);
        }
    }

    /**
     * Removes a gene tag from this paper if present.
     *
     * @param gene the gene tag to remove
     */
    public void removeGene(String gene) {
        genes.remove(gene);
    }
}