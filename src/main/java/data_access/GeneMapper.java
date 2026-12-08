package data_access;

import entity.Gene;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Maps {@link Gene} entities to and from their JSON representations.
 */
public class GeneMapper {

    /**
     * Serializes a gene into a JSON object.
     *
     * @param gene the gene to serialize
     * @return the resulting JSON object
     */
    public JSONObject toJson(Gene gene) {

        JSONObject json = new JSONObject();

        json.put("id", gene.getId());
        json.put("name", gene.getName());
        json.put("orthologNames",
                new JSONArray(gene.getOrthologNames()));

        return json;
    }

    /**
     * Deserializes a gene from a JSON object.
     *
     * @param json the JSON object representing a gene
     * @return the reconstructed gene
     */
    public Gene fromJson(JSONObject json) {

        String id = json.getString("id");
        String name = json.getString("name");

        Set<String> orthologNames = new HashSet<>();

        JSONArray array = json.getJSONArray("orthologNames");

        for (int i = 0; i < array.length(); i++) {
            orthologNames.add(array.getString(i));
        }

        return new Gene(id, name, orthologNames);
    }
}