package net.minecraft.nord.pylon;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;
import java.util.logging.Logger;

public class Pylon {

    @Getter
    @Setter
    private static Service service;

    @Getter
    @Setter
    private static Logger logger;

    @Getter
    private final static Gson gson = new Gson();

    @Getter
    private final static JsonParser parser = new JsonParser();

    public static boolean isSpecial(UUID id) {
        return Constant.SPECIAL_IDS.contains(id);
    }
}
