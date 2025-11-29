package org.example;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface Hero {
    String name();

    String smallMap();

    List<String> roadSort();

    List<String> sortLabel();

    List<String> speciality();

    HashMap<String, RelationImpl> getRelations();

    String getString(List<Map<String, Object>> heroIdList);
}
