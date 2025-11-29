package org.example;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

record Skill(
        String skill_name,
        String skill_type,
        String skill_desc,
        String skill_cd_cost
) {

    public String getString() {
        return String.format(
                """
                        **%s** (%s)
                        *Cooldown/Cost:* %s
                        *Description:* %s
                        \n-----------------------------------------------------------------
                        """,
                this.skill_name.toUpperCase(),
                this.skill_type,
                this.skill_cd_cost.isEmpty() ? "N/A" : this.skill_cd_cost,
                this.skill_desc.replaceAll("<[^>]*>", "")
        );
    }

    public static Skill fromJson(JSONObject skillJson) {
        String skillName = skillJson.getString("skillname");
        String cdCost = skillJson.getString("skillcd&cost");
        String desc = skillJson.getString("skilldesc");
        String skillType = skillJson.getJSONArray("skilltag").getJSONObject(0).getString("tagname");

        return new Skill(skillName, skillType, desc, cdCost);
    }
}

public record HeroSkills(
        Integer hero_id,
        String hero_name,
        List<String> hero_type,
        List<String> hero_speciality,
        List<Skill> skill_list
) {
    public String getString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("--- Skill Details for %s ---\n", this.hero_name));
        sb.append(String.format("* **Type:** %s\n", String.join(" / ", this.hero_type)));
        sb.append(String.format("* **Specialty:** %s\n", String.join(" / ", this.hero_speciality)));
        sb.append("--- \n\n");

        for (Skill skill : skill_list) {
            sb.append(skill.getString());
            sb.append("\n");
        }

        return sb.toString();
    }

    public static HeroSkills fromJson(JSONObject heroJson) {
        Integer heroId = heroJson.getInt("heroid");
        String heroName = heroJson.getString("name");

        JSONArray skillsJson = heroJson.getJSONArray("heroskilllist").getJSONObject(0).getJSONArray("skilllist");
        List<Skill> skillList = new ArrayList<>();
        for (int i = 0; i < skillsJson.length(); i++) {
            JSONObject skillJson = skillsJson.getJSONObject(i);
            Skill skill = Skill.fromJson(skillJson);
            skillList.add(skill);
        }

        List<String> typeList = heroJson.getJSONArray("sortlabel")
                .toList()
                .stream()
                .map(Object::toString)
                .toList();

        List<String> specialityList = heroJson.getJSONArray("speciality")
                .toList()
                .stream()
                .map(Object::toString)
                .toList();

        return new HeroSkills(heroId, heroName, typeList, specialityList, skillList);
    }
}