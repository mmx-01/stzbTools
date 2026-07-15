package com.stzb.helper.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.stzb.helper.global.LogWriter;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
public class HeroSeedService {

    private static final LogWriter logger = LogWriter.getInstance();
    private Map<Long, String> seedNames = Collections.emptyMap();

    @PostConstruct
    public void loadSeed() {
        seedNames = new HashMap<>();
        try (InputStreamReader reader = new InputStreamReader(
                new ClassPathResource("hero_seed.json").getInputStream(), StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            loadSection(root, "cards");
            loadSection(root, "runtime");
            logger.write("[武将字典] 已加载内置表 " + seedNames.size() + " 条 (hero_seed.json)");
        } catch (Exception e) {
            logger.write("[武将字典] 加载 hero_seed.json 失败: " + e.getMessage());
            seedNames = Collections.emptyMap();
        }
    }

    private void loadSection(JsonObject root, String key) {
        if (!root.has(key) || !root.get(key).isJsonObject()) {
            return;
        }
        JsonObject section = root.getAsJsonObject(key);
        for (Map.Entry<String, JsonElement> e : section.entrySet()) {
            if (e.getKey().startsWith("_")) {
                continue;
            }
            try {
                long id = Long.parseLong(e.getKey());
                String name = e.getValue().getAsString();
                seedNames.put(id, name);
            } catch (Exception ignored) {
            }
        }
    }

    public String lookup(long heroId) {
        return seedNames.get(heroId);
    }

    public Map<Long, String> allSeeds() {
        return Collections.unmodifiableMap(seedNames);
    }

    public int size() {
        return seedNames.size();
    }
}
