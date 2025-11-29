package org.example;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.example.Utils.getHeroNameByIdStream;

public record RelationImpl(String type, String description, List<Integer> targetHeroIds,
                           List<String> targetHeroHeads) implements Relation {

    @Override
    public List<String> getTargetHeroNames(List<Map<String, Object>> heroIdList) {
        return targetHeroIds.stream()
                .map(id -> getHeroNameByIdStream(heroIdList, id))
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public String getString(List<Map<String, Object>> heroIdList) {
        StringBuilder sb = new StringBuilder();

        sb.append("Type: ").append(type);

        if (description != null && !description.isEmpty()) {
            sb.append("\nDescription: ").append(description);
        }

        if (targetHeroIds != null && !targetHeroIds.isEmpty()) {
            sb.append("\nTarget Hero Names: ").append(getTargetHeroNames(heroIdList));
        }

        return sb.toString();
    }

    public static RelationImpl fromJson(String type, JSONObject relationsData) {
        if (relationsData == null) {
            return null;
        }

        // Get description
        String desc = relationsData.optString("desc", "");

        // Get target hero IDs
        JSONArray targetIdsArray = relationsData.optJSONArray("target_hero_id");
        List<Integer> targetIds = new ArrayList<>();
        if (targetIdsArray != null) {
            for (int i = 0; i < targetIdsArray.length(); i++) {
                targetIds.add(targetIdsArray.optInt(i, 0));
            }
        }

        // Get target hero head URLs
        List<String> targetHeads = new ArrayList<>();
        JSONArray targetHeroesArray = relationsData.optJSONArray("target_hero");
        if (targetHeroesArray != null) {
            for (int i = 0; i < targetHeroesArray.length(); i++) {
                JSONObject heroObj = targetHeroesArray.optJSONObject(i);
                if (heroObj != null && heroObj.has("data")) {
                    targetHeads.add(heroObj.getJSONObject("data").optString("head", ""));
                }
            }
        }

        return new RelationImpl(type, desc, targetIds, targetHeads);
    }
}
