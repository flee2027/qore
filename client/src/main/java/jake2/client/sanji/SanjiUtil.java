package jake2.client.sanji;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.lang.reflect.Type;

public class SanjiUtil {
    private final static Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public static String toJson(Object object){
        return gson.toJson(object);
    }

    public static <T> T fromJson(String json, Class<T> clazz){
        return gson.fromJson(json, clazz);
    }

    public static <T> T fromJson(JsonElement jsonElement, Class<T> clazz) {
        return gson.fromJson(jsonElement, clazz);
    }

    public static <T> T fromJson(String json, Type type) {
        return gson.fromJson(json, type);
    }

    public static boolean isValidJson(String json) {
        try {
            gson.fromJson(json, JsonObject.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
