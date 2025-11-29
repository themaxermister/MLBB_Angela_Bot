package org.example;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record HeroImpl(String name, String smallMap, List<String> roadSort, List<String> sortLabel,
                       List<String> speciality, RelationImpl assistRelations, RelationImpl strongRelations,
                       RelationImpl weakRelations) implements Hero {

    @Override
    public HashMap<String, RelationImpl> getRelations() {
        HashMap<String, RelationImpl> relationHash = new HashMap<>();
        relationHash.put("assist", assistRelations);
        relationHash.put("strong", strongRelations);
        relationHash.put("weak", weakRelations);
        return relationHash;
    }

    private void appendRelation(StringBuilder sb, String title, List<Map<String, Object>> heroIdList, RelationImpl relation) {
        if (relation == null) return;

        sb.append("\n\n=== ").append(title).append(" ===");

        if (relation.description() != null && !relation.description().isEmpty()) {
            sb.append("\nDescription: ").append(relation.description());
        }

        var heroNameList = relation.getTargetHeroNames(heroIdList);
        if (heroNameList != null && !heroNameList.isEmpty()) {
            sb.append("\nHero IDs: ").append(heroNameList);
        }

    }

    @Override
    public String getString(List<Map<String, Object>> heroIdList) {
        StringBuilder sb = new StringBuilder();

        sb.append("Name: ").append(name);

        if (sortLabel != null && !sortLabel.isEmpty()) {
            sb.append("\nRoles: ").append(String.join(", ", sortLabel));
        }

        if (roadSort != null && !roadSort.isEmpty()) {
            sb.append("\nRoads: ").append(String.join(", ", roadSort));
        }

        if (speciality != null && !speciality.isEmpty()) {
            sb.append("\nSpecialties: ").append(String.join(", ", speciality));
        }

        // --- Relation sections ---
        appendRelation(sb, "Assist Relations", heroIdList, assistRelations);
        appendRelation(sb, "Strong Against", heroIdList, strongRelations);
        appendRelation(sb, "Weak Against", heroIdList, weakRelations);

        return sb.toString();
    }

    public static HeroImpl fromJson(JSONObject record) {
        JSONObject heroData = record.getJSONObject("hero").getJSONObject("data");

        String name = heroData.optString("name", "");
        String smallMap = heroData.optString("smallmap", "");

        List<String> roadSortList = new ArrayList<>();
        JSONArray roadsort = heroData.optJSONArray("roadsort");
        if (roadsort != null) {
            for (int i = 0; i < roadsort.length(); i++) {
                JSONObject roadObj = roadsort.optJSONObject(i);
                if (roadObj != null) {
                    JSONObject roadData = roadObj.optJSONObject("data");
                    if (roadData != null) {
                        roadSortList.add(roadData.optString("road_sort_title", ""));
                    }
                }
            }
        }

        List<String> sortLabelList = new ArrayList<>();
        JSONArray sortlabel = heroData.optJSONArray("sortlabel");
        if (sortlabel != null) {
            for (int i = 0; i < sortlabel.length(); i++) {
                String label = sortlabel.optString(i, "");
                if (!label.isEmpty()) sortLabelList.add(label);
            }
        }

        List<String> specialityList = new ArrayList<>();
        JSONArray speciality = heroData.optJSONArray("speciality");
        if (speciality != null) {
            for (int i = 0; i < speciality.length(); i++) {
                String spec = speciality.optString(i, "");
                if (!spec.isEmpty()) specialityList.add(spec);
            }
        }

        JSONObject relationData = record.getJSONObject("relation");

        JSONObject assistData = relationData.getJSONObject("assist");
        RelationImpl assistRelation = RelationImpl.fromJson("assist", assistData);

        JSONObject strongData = relationData.getJSONObject("strong");
        RelationImpl strongRelation = RelationImpl.fromJson("strong", strongData);

        JSONObject weakData = relationData.getJSONObject("weak");
        RelationImpl weakRelation = RelationImpl.fromJson("weak", weakData);

        return new HeroImpl(name, smallMap, roadSortList, sortLabelList, specialityList, assistRelation, strongRelation, weakRelation);
    }
}
