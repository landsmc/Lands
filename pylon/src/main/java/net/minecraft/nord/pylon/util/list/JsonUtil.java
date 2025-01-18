package net.minecraft.nord.pylon.util.list;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mongodb.BasicDBObject;
import net.minecraft.nord.pylon.Pylon;
import org.bson.BsonInvalidOperationException;
import org.bson.Document;

import java.util.HashMap;
import java.util.Map;

public class JsonUtil {

    public static JsonObject jsonTree(Object src) {
        return Pylon.getGson().toJsonTree(src).getAsJsonObject();
    }

    public static String getAsString(JsonObject data, String key) {
        return data.has(key) ? data.get(key).getAsString() : "";
    }

    public static int getAsInt(JsonObject data, String key) {
        return data.has(key) ? data.get(key).getAsInt() : 0;
    }

    public static boolean getAsBoolean(JsonObject data, String key) {
        return data.has(key) && data.get(key).getAsBoolean();
    }

    public static Object elementToBson(JsonElement element) {
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            return primitive.isString() ? primitive.getAsString() : primitive.isNumber() ? primitive.getAsNumber() : primitive.getAsBoolean();
        }

        try {
            return Document.parse(Pylon.getGson().toJson(element));
        } catch (BsonInvalidOperationException ex) {
            return BasicDBObject.parse(Pylon.getGson().toJson(element));
        }
    }

    public static String elementToString(JsonElement element) {
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isString()) {
                return primitive.getAsString();
            }
        }
        return Pylon.getGson().toJson(element);
    }

    public static <T> T mapToObject(Map<String, String> map, Class<T> tClass) {
        JsonObject object = new JsonObject();

        map.forEach((key, value) -> {
            try {
                object.add(key, Pylon.getParser().parse(value));
            } catch (Exception e) {
                object.addProperty(key, value);
            }
        });

        return Pylon.getGson().fromJson(object, tClass);
    }

    public static Map<String, String> objectToMap(Object src) {
        Map<String, String> map = new HashMap<>();

        try {
            JsonObject object = (JsonObject) Pylon.getGson().toJsonTree(src);
            object.entrySet().forEach(entry -> map.put(entry.getKey(), Pylon.getGson().toJson(entry.getValue())));
        } catch (Exception ignored) {
        }

        return map;
    }
}
