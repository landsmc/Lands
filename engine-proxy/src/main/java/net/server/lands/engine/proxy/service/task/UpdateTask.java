package net.server.lands.engine.proxy.service.task;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.proxy.event.list.update.UpdateEvent;
import net.server.lands.engine.util.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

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
        CompletableFuture.runAsync(() -> new UpdateEvent().call());

        // Mensagens automáticas
        time--;

        if (time <= 0) {
            String message = messages.get(index);

            Engine.getProfileController().send(Constant.SERVER_PREFIX + Util.color(message));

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
