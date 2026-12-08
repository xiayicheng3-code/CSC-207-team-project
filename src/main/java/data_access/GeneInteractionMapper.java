package data_access;

import entity.Gene;
import entity.GeneInteraction;
import org.json.JSONObject;
import use_case.gene.GeneDataAccessInterface;

/**
 * Maps {@link GeneInteraction} entities to and from their JSON representations.
 */
public class GeneInteractionMapper {

    /**
     * Serializes a gene interaction into a JSON object.
     *
     * @param interaction the gene interaction to serialize
     * @return the resulting JSON object
     */
    public JSONObject toJson(GeneInteraction interaction) {

        JSONObject json = new JSONObject();

        json.put("id", interaction.getId());
        json.put("leftGeneId",
                interaction.getLeftGene().getId());
        json.put("rightGeneId",
                interaction.getRightGene().getId());

        json.put("relationshipName",
                interaction.getRelationshipName());
        json.put("directed", interaction.isDirected());

        json.put("description",
                interaction.getDescription() == null
                        ? JSONObject.NULL
                        : interaction.getDescription());

        return json;
    }

    /**
     * Deserializes a gene interaction from a JSON object, resolving referenced genes via the given DAO.
     *
     * @param json the JSON object representing a gene interaction
     * @param geneDAO the gene data access object used to look up the left and right genes
     * @return the reconstructed gene interaction
     * @throws IllegalArgumentException if either referenced gene does not exist in {@code geneDAO}
     */
    public GeneInteraction fromJson(
            JSONObject json,
            GeneDataAccessInterface geneDAO) {

        Gene left = geneDAO.getGeneById(
                json.getString("leftGeneId"));

        Gene right = geneDAO.getGeneById(
                json.getString("rightGeneId"));

        if (left == null || right == null) {
            throw new IllegalArgumentException(
                    "Interaction references a missing gene.");
        }

        String description = null;

        if (!json.isNull("description")) {
            description = json.getString("description");
        }

        return new GeneInteraction(
                json.getString("id"),
                left,
                right,
                json.getString("relationshipName"),
                json.getBoolean("directed"),
                description);
    }
}