package net.minecraft.nord.pylon.proxy.service.task;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.proxy.ProxyPylon;
import net.minecraft.nord.pylon.proxy.event.list.update.UpdateEvent;
import net.minecraft.nord.pylon.proxy.service.config.ConfigHandler;
import net.minecraft.nord.pylon.util.Util;

import java.util.ArrayList;
import java.util.List;

public class UpdateTask implements Runnable {

    private final List<String> messages = new ArrayList<>();

    private final int AUTO_MESSAGE_DELAY = 120; // 2 minutos

    private int time = AUTO_MESSAGE_DELAY, index = 0;

    public UpdateTask(JsonObject config) {
        JsonArray messages = config.getAsJsonArray("auto_messages");

        messages.forEach(element -> this.messages.add(getWithPlaceholder(element.getAsString())));
    }

    @Override
    public void run() {
        new UpdateEvent().call();

        // Mensagens automáticas
        time--;

        if (time <= 0) {
            String message = messages.get(index);

            Pylon.getProfileController().send(Constant.SERVER_PREFIX + Util.color(message));

            time = AUTO_MESSAGE_DELAY;
            index++;

            if (index >= messages.size())
                index = 0;
        }
    }

    protected String getWithPlaceholder(String message) {
        return message
                .replace("{discord}", Constant.SERVER_DISCORD)
                .replace("{web_site}", Constant.SERVER_WEBSITE)
                .replace("{domain}", Constant.SERVER_DOMAIN)
                .replace("{store}", Constant.SERVER_STORE);
    }
}
