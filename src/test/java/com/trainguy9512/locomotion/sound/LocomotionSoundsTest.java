package com.trainguy9512.locomotion.sound;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LocomotionSoundsTest {

    @Test
    void allLocomotionSoundEventsPointToExistingOggResources() throws Exception {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream("assets/locomotion/sounds.json")) {
            assertNotNull(stream, "assets/locomotion/sounds.json must exist");
            JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            assertFalse(root.entrySet().isEmpty(), "sounds.json must not be empty");

            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                JsonObject eventObj = entry.getValue().getAsJsonObject();
                for (JsonElement soundElem : eventObj.getAsJsonArray("sounds")) {
                    String soundName = soundElem.isJsonPrimitive()
                            ? soundElem.getAsString()
                            : soundElem.getAsJsonObject().get("name").getAsString();
                    assertTrue(soundName.startsWith("locomotion:"), "Sound must use locomotion namespace: " + soundName);
                    String resourcePath = "assets/locomotion/sounds/" + soundName.substring("locomotion:".length()) + ".ogg";
                    assertNotNull(
                            getClass().getClassLoader().getResource(resourcePath),
                            "Missing .ogg file for event " + entry.getKey() + ": " + resourcePath
                    );
                }
            }
        }
    }

    @Test
    void allRemappedVanillaSoundEventsExistInLocomotionSoundsJson() throws Exception {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream("assets/locomotion/sounds.json")) {
            assertNotNull(stream, "assets/locomotion/sounds.json must exist");
            JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();

            String[] requiredEvents = {
                    "use.bow.charge",
                    "use.trident.charge",
                    "vanilla.entity.arrow.hit",
                    "vanilla.entity.arrow.shoot",
                    "vanilla.entity.experience_orb.pickup",
                    "vanilla.entity.player.levelup",
                    "vanilla.item.trident.throw",
                    "hit.spear.strong",
                    "swing.spear",
                    "select.spear",
                    "hit.mace.strong",
                    "hit.mace.crit"
            };
            for (String eventKey : requiredEvents) {
                assertTrue(root.has(eventKey), "Missing remapped sound event in sounds.json: " + eventKey);
            }
        }
    }
}
