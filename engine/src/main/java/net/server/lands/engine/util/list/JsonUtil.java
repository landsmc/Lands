package net.server.lands.engine.util.list;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mongodb.BasicDBObject;
import net.server.lands.engine.Engine;
import org.bson.BsonInvalidOperationException;
import org.bson.Document;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class JsonUtil {

    public static JsonObject jsonTree(Object src) {
        return Engine.getGson().toJsonTree(src).getAsJsonObject();
    }

    public static String getAsString(JsonObject data, String key) {
        return data.has(key) ? data.get(key).getAsString() : "";
    }

    public static boolean isString(JsonElement element) {
        return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString() && element.getAsString() != null;
    }

    public static int getAsInt(JsonObject data, String key) {
        return data.has(key) ? data.get(key).getAsInt() : 0;
    }

    public static boolean isInt(JsonElement element) {
        return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber() && element.getAsInt() == element.getAsDouble();
    }

    public static <T> void populateMap(JsonArray array, Map<String, T> map, Function<JsonObject, T> constructor, Function<T, String> keyExtractor) {
        for (var element : array) {
            T obj = constructor.apply(element.getAsJsonObject());
            map.put(keyExtractor.apply(obj).toLowerCase(), obj);
        }
    }

    public static boolean getAsBoolean(JsonObject data, String key) {
        return data.has(key) && data.get(key).getAsBoolean();
    }

    public static JsonArray getAsArray(JsonObject data, String key) {
        return data.has(key) ? data.get(key).getAsJsonArray() : null;
    }

    public static Object elementToBson(JsonElement element) {
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            return primitive.isString() ? primitive.getAsString() : primitive.isNumber() ? primitive.getAsNumber() : primitive.getAsBoolean();
        }

        try {
            return Document.parse(Engine.getGson().toJson(element));
        } catch (BsonInvalidOperationException ex) {
            return BasicDBObject.parse(Engine.getGson().toJson(element));
        }
    }

    public static String elementToString(JsonElement element) {
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isString()) {
                return primitive.getAsString();
            }
        }
        return Engine.getGson().toJson(element);
    }

    public static <T> T mapToObject(Map<String, String> map, Class<T> tClass) {
        JsonObject object = new JsonObject();

        map.forEach((key, value) -> {
            try {
                object.add(key, Engine.getParser().parse(value));
            } catch (Exception e) {
                object.addProperty(key, value);
            }
        });

        return Engine.getGson().fromJson(object, tClass);
    }

    public static Map<String, String> objectToMap(Object src) {
        Map<String, String> map = new HashMap<>();

        try {
            JsonObject object = (JsonObject) Engine.getGson().toJsonTree(src);
            object.entrySet().forEach(entry -> map.put(entry.getKey(), Engine.getGson().toJson(entry.getValue())));
        } catch (Exception ignored) {
        }

        return map;
    }
}
