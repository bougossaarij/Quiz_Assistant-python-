package com.quizassistant_python.util;
import com.quizassistant_python.model.Lesson;
import com.quizassistant_python.model.Lesson.Block;
import com.quizassistant_python.model.Lesson.BlockType;
import com.google.gson.*;
import java.util.ArrayList;
import java.util.List;

public class LessonSerializer {

    private static final Gson gson = new Gson();

    // List<Block> → JSON string (pour sauvegarder en BD)
    public static String blocksToJson(List<Block> blocks) {
        JsonArray array = new JsonArray();
        for (Block block : blocks) {
            JsonObject obj = new JsonObject();
            obj.addProperty("type", block.getType().name());
            obj.addProperty("content", block.getContent());
            array.add(obj);
        }
        return gson.toJson(array);
    }

    // JSON string → List<Block> (pour charger depuis BD)
    public static List<Block> jsonToBlocks(String json) {
        List<Block> blocks = new ArrayList<>();
        if (json == null || json.isEmpty()) return blocks;
        JsonArray array = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement el : array) {
            JsonObject obj = el.getAsJsonObject();
            BlockType type    = BlockType.valueOf(obj.get("type").getAsString());
            String    content = obj.get("content").getAsString();
            blocks.add(new Block(type, content));
        }
        return blocks;
    }
}