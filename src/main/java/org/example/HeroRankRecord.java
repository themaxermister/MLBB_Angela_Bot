package org.example;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.example.Utils.getHeroNameByIdStream;

record SubHero(
        Integer sub_hero_id,
        Double sub_hero_increase_win_rate
) {
}

record MainHero(
        String main_hero_name,
        Integer main_hero_id,
        Double main_hero_appearance_rate,
        Double main_hero_ban_rate,
        Double main_hero_win_rate
) {
}

public record HeroRankRecord(
        MainHero mainHero,
        List<SubHero> subHeroList
) {
    public String getString(List<Map<String, Object>> heroIdList) {
        StringBuilder sb = new StringBuilder();

        sb.append("--- Main Hero Details ---\n");
        sb.append(String.format("  Name: %s (ID: %d)\n", mainHero.main_hero_name(), mainHero.main_hero_id()));
        sb.append(String.format("  Win Rate: %.2f%%\n", mainHero.main_hero_win_rate() * 100));
        sb.append(String.format("  Appearance Rate: %.2f%%\n", mainHero.main_hero_appearance_rate() * 100));
        sb.append(String.format("  Ban Rate: %.2f%%\n", mainHero.main_hero_ban_rate() * 100));

        sb.append("\n--- Top Sub Heroes/Counter Picks ---\n");

        if (subHeroList.isEmpty()) {
            sb.append("  No sub hero records available.\n");
        } else {
            for (int i = 0; i < subHeroList.size(); i++) {
                SubHero sub = subHeroList.get(i);

                var subHeroName = getHeroNameByIdStream(heroIdList, sub.sub_hero_id());

                sb.append(String.format("  %d. %s (ID: %d)\n",
                        i + 1,
                        subHeroName,
                        sub.sub_hero_id()));
                sb.append(String.format("     Win Rate Increase: +%.2f%%\n", sub.sub_hero_increase_win_rate() * 100));
            }
        }

        return sb.toString();
    }

    public static HeroRankRecord fromJson(JSONObject record) {
        JSONObject mainHeroJson = record.getJSONObject("main_hero");
        String main_hero_name = mainHeroJson.getJSONObject("data").getString("name");
        Integer main_hero_id = record.getInt("main_heroid");

        Double main_hero_appearance_rate = record.getDouble("main_hero_appearance_rate");
        Double main_hero_ban_rate = record.getDouble("main_hero_ban_rate");
        Double main_hero_win_rate = record.getDouble("main_hero_win_rate");

        MainHero mainHero = new MainHero(
                main_hero_name,
                main_hero_id,
                main_hero_appearance_rate,
                main_hero_ban_rate,
                main_hero_win_rate
        );

        List<SubHero> subHeroList = new ArrayList<>();
        JSONArray subHeroesArray = record.getJSONArray("sub_hero");

        for (int i = 0; i < subHeroesArray.length(); i++) {
            JSONObject subHeroRecord = subHeroesArray.getJSONObject(i);

            Integer sub_hero_id = subHeroRecord.getInt("heroid");
            Double sub_hero_increase_win_rate = subHeroRecord.getDouble("increase_win_rate");

            SubHero subHero = new SubHero(sub_hero_id, sub_hero_increase_win_rate);

            subHeroList.add(subHero);
        }

        return new HeroRankRecord(mainHero, subHeroList);
    }
}