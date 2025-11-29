package org.example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

import com.fasterxml.jackson.databind.util.JSONPObject;
import org.json.JSONArray;
import org.json.JSONObject;

public class MlbbApi {
    private static final String MLBB_API_URL =
            "https://mlbb-stats.ridwaanhall.com/api/"; // e.g. /name/layla

    private static final HttpClient http = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .build();

    private static HttpResponse<String> GETRequest(String url) {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        try {
            HttpResponse<String> response = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.err.printf("HTTP ERROR CODE: %d at %s%n", response.statusCode(), url);
                return null;
            } else {
                return response;
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Failed to get hero list");
            return null;
        }
    }

    public List<Map<String, Object>> getHeroIdList() {
        List<Map<String, Object>> heroIdList = new ArrayList<>();
        String url = MLBB_API_URL + "hero-list/";
        HttpResponse<String> res = GETRequest(url);
        assert res != null;

        JSONObject json = new JSONObject(res.body());
        JSONArray records = json.getJSONObject("data").getJSONArray("records");
        for (int i = 0; i < records.length(); i++) {
            JSONObject record = records.getJSONObject(i).getJSONObject("data");
            JSONObject heroData = record.getJSONObject("hero").getJSONObject("data");

            Map<String, Object> heroMap = new HashMap<>();
            heroMap.put("name", heroData.getString("name"));
            heroMap.put("id", record.getInt("hero_id"));

            heroIdList.add(heroMap);
        }

        return heroIdList;


    }

    public HeroImpl getHero(Integer heroId) {
        String url = MLBB_API_URL + "hero-detail/" + heroId + "?format=json";
        HttpResponse<String> res = GETRequest(url);
        assert res != null;

        JSONObject json = new JSONObject(res.body());
        JSONObject heroObj = json.getJSONObject("data").getJSONArray("records").getJSONObject(0).getJSONObject("data");
        return HeroImpl.fromJson(heroObj);

    }

    public List<HeroRankRecord> getHeroRank(Integer days, String rank, String sort_field, String sort_order, Integer size, Integer index) {
        String url = String.format("%s/hero-rank/?format=json&days=%d&rank=%s&size=%d&index=%d&sort_field=%s&sort_order=%s", MLBB_API_URL, days, rank, size, index, sort_field, sort_order);
        HttpResponse<String> res = GETRequest(url);
        assert res != null;

        List<HeroRankRecord> heroRankList = new ArrayList<>();
        JSONObject json = new JSONObject(res.body());
        JSONArray heroRankObjs = json.getJSONObject("data").getJSONArray("records");
        for (int i = 0; i < heroRankObjs.length(); i++) {
            heroRankList.add(HeroRankRecord.fromJson(heroRankObjs.getJSONObject(i).getJSONObject("data")));
        }
        return heroRankList;
    }

    public HeroSkills getHeroSkills(Integer heroId) {
        String url = MLBB_API_URL + "hero-detail/" + heroId + "?format=json";
        HttpResponse<String> res = GETRequest(url);
        assert res != null;

        JSONObject json = new JSONObject(res.body());
        JSONObject heroRankObjs = json.getJSONObject("data").getJSONArray("records").getJSONObject(0).getJSONObject("data").getJSONObject("hero").getJSONObject("data");;
        return HeroSkills.fromJson(heroRankObjs);
    }
}
