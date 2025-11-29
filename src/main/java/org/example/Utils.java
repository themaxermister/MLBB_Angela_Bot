package org.example;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Utils {

    public static <T> T safeGet(T value, T defaultValue) {
        return value != null ? value : defaultValue;
    }

    public static List<Integer> toIntList(JSONArray list) {
        List<Integer> result = new ArrayList<>();
        if (list != null) {
            for (int i = 0; i < list.length(); i++) {
                Object obj = list.get(i);
                if (obj instanceof Number) {
                    result.add(((Number) obj).intValue());
                } else {
                    try {
                        result.add(Integer.parseInt(obj.toString()));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return result;
    }

    public static String listToString(List<Integer> list) {
        if (list == null || list.isEmpty()) return "-";
        return list.stream().map(String::valueOf).collect(Collectors.joining(", "));
    }

    public static String escapeMarkdown(String text) {
        if (text == null) return "";
        return text.replaceAll("([_*\\[\\]()~`>#+\\-=|{}.!])", "\\\\$1");
    }
    
    public static Integer getHeroIdByNameStream(List<Map<String, Object>> heroes, String name) {
        if (name == null) return null;
        String searchName = name.toLowerCase();

        return heroes.stream()
                .filter(h -> {
                    Object heroNameObj = h.get("name");
                    return heroNameObj != null && heroNameObj.toString().toLowerCase().equals(searchName);
                })
                .map(h -> (Integer) h.get("id"))
                .findFirst()
                .orElse(null);
    }

    public static String getHeroNameByIdStream(List<Map<String, Object>> heroes, Integer searchId) {
        if (searchId == null) return null;

        return heroes.stream()
                .filter(h -> {
                    Object heroIdObj = h.get("id");
                    return heroIdObj != null && heroIdObj.equals(searchId);
                })
                .map(h -> (String) h.get("name"))
                .findFirst()
                .orElse(null);
    }

}
