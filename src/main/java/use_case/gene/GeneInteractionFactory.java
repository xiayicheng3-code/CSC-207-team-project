package use_case.gene;

import entity.Gene;
import entity.GeneInteraction;

/**
 * Factory for creating preset and custom {@link GeneInteraction} instances.
 */
public class GeneInteractionFactory {

    /**
     * Creates a gene interaction using one of the supported preset types ({@code ACTIVATES},
     * {@code INHIBITS}, or {@code BINDS}).
     *
     * @param left source or first gene in the interaction
     * @param right target or second gene in the interaction
     * @param type preset interaction type identifier
     * @param directed whether the interaction is directed from {@code left} to {@code right}
     * @param description optional textual description of the interaction
     * @return newly created preset gene interaction
     * @throws IllegalArgumentException if {@code type} is {@code null} or not a recognized preset
     */
    public GeneInteraction createPreset(
            Gene left,
            Gene right,
            String type,
            boolean directed,
            String description) {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Interaction type is required.");
        }

        switch (type) {
            case "ACTIVATES":
                return new GeneInteraction(
                        left, right, "activates",
                        directed, description);

            case "INHIBITS":
                return new GeneInteraction(
                        left, right, "inhibits",
                        directed, description);

            case "BINDS":
                return new GeneInteraction(
                        left, right, "binds",
                        directed, description);

            default:
                throw new IllegalArgumentException(
                        "Invalid interaction type.");
        }
    }

    /**
     * Creates a gene interaction with a caller-supplied custom relationship name.
     *
     * @param left source or first gene in the interaction
     * @param right target or second gene in the interaction
     * @param relationshipName custom relationship label
     * @param directed whether the interaction is directed from {@code left} to {@code right}
     * @param description optional textual description of the interaction
     * @return newly created custom gene interaction
     */
    public GeneInteraction createCustom(
            Gene left,
            Gene right,
            String relationshipName,
            boolean directed,
            String description) {

        return new GeneInteraction(
                left, right, relationshipName,
                directed, description);
    }
}