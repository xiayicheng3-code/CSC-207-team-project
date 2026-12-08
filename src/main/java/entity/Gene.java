package entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a user-defined gene of interest,
 * including its primary name and ortholog names.
 */
public class Gene {

    private final String id;
    private String name;
    private final Set<String> orthologNames;

    /**
     * Creates a gene with a generated identifier, primary name, and optional ortholog names.
     *
     * @param name the primary name of the gene
     * @param orthologNames the initial set of ortholog names, or {@code null} for none
     * @throws IllegalArgumentException if the gene name or any ortholog name is blank
     */
    public Gene(String name, Set<String> orthologNames) {
        this(UUID.randomUUID().toString(), name, orthologNames);
    }

    /**
     * Creates a gene with an explicit identifier, primary name, and optional ortholog names.
     *
     * @param id the unique gene identifier
     * @param name the primary name of the gene
     * @param orthologNames the initial set of ortholog names, or {@code null} for none
     * @throws IllegalArgumentException if the ID, gene name, or any ortholog name is blank
     */
    public Gene(String id, String name, Set<String> orthologNames) {
        validateName(name);

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Gene ID cannot be empty.");
        }

        this.id = id;

        this.name = name.trim();
        this.orthologNames = new HashSet<>();


        if (orthologNames != null) {
            for (String orthologName : orthologNames) {
                addOrtholog(orthologName);
            }
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Updates the primary name of this gene after trimming whitespace.
     *
     * @param name the new primary gene name
     * @throws IllegalArgumentException if {@code name} is {@code null} or blank
     */
    public void setName(String name) {
        validateName(name);
        this.name = name.trim();
    }

    public Set<String> getOrthologNames() {
        return new HashSet<>(orthologNames);
    }

    /**
     * Checks whether this gene has the specified ortholog name.
     *
     * @param orthologName the ortholog name to look up
     * @return {@code true} if the trimmed ortholog name is present, {@code false} otherwise
     */
    public boolean containsOrtholog(String orthologName) {
        return orthologName != null
                && orthologNames.contains(orthologName.trim());
    }

    /**
     * Adds an ortholog name to this gene.
     *
     * @param orthologName the ortholog name to add
     * @throws IllegalArgumentException if {@code orthologName} is {@code null} or blank
     */
    public void addOrtholog(String orthologName) {
        validateName(orthologName);
        orthologNames.add(orthologName.trim());
    }

    /**
     * Removes an ortholog name from this gene if present.
     *
     * @param orthologName the ortholog name to remove
     * @throws IllegalArgumentException if {@code orthologName} is {@code null} or blank
     */
    public void removeOrtholog(String orthologName) {
        validateName(orthologName);

        orthologNames.remove(orthologName.trim());
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Gene name cannot be empty.");
        }
    }
}