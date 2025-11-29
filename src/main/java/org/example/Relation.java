package org.example;

import java.util.List;
import java.util.Map;

public interface Relation {
    // Relation type: strong / weak / assist
    String type();

    // Description of the relation
    String description();

    // List of target hero IDs
    List<Integer> targetHeroIds();

    // List of target hero names
    List<String> getTargetHeroNames(List<Map<String, Object>> heroIdList);

    // List of target hero head image URLs
    List<String> targetHeroHeads();

    String getString(List<Map<String, Object>> heroIdList);
}
