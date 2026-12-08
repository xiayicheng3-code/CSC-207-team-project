package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a paper returned from an external search before it is saved as a {@link Paper}.
 */
public class SearchedPaper {
    private String doi;
    private String title;
    private String authors;
    private String paperabstract;
    private ArrayList<String> genes;
    private String link;

    /**
     * Creates a searched paper record from search result fields.
     *
     * @param doi the digital object identifier of the paper
     * @param title the paper title
     * @param authors the comma-separated author string
     * @param paperabstract the abstract text of the paper
     * @param genes the list of gene tags extracted for the paper
     * @param link the direct URL to the paper
     */
    public SearchedPaper(
            String doi,
            String title,
            String authors,
            String paperabstract,
            ArrayList<String> genes,
            String link) {
        this.doi = doi;
        this.title = title;
        this.authors = authors;
        this.paperabstract = paperabstract;
        this.genes = genes;
        this.link = link;
    }

    public String getDoi() {
        return doi;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthors() {
        return authors;
    }

    public String getPaperabstract() {
        return paperabstract;
    }

    public ArrayList<String> getGenes() {
        return genes;
    }

    public String getLink() {
        return link;
    }

    /**
     * Converts this transient search result into a persistent {@link Paper} domain entity.
     */
    public Paper createPaper() {
        final String resolvedTitle = (title == null || title.trim().isEmpty())
                ? "(Untitled Paper)"
                : title.trim();

        List<String> authorList = new ArrayList<>();
        if (authors != null && !authors.trim().isEmpty()) {
            for (String part : authors.split(",")) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    authorList.add(trimmed);
                }
            }
        }

        String resolvedUrl = "";
        if (link != null && !link.trim().isEmpty()) {
            resolvedUrl = link.trim();
        } else if (doi != null && !doi.trim().isEmpty()) {
            resolvedUrl = "https://doi.org/" + doi.trim();
        }

        List<String> cleanGenes = new ArrayList<>();
        if (genes != null) {
            for (String gene : genes) {
                if (gene != null && !gene.trim().isEmpty()) {
                    cleanGenes.add(gene.trim());
                }
            }
        }

        return new Paper(resolvedTitle, authorList, resolvedUrl, cleanGenes);
    }
}
