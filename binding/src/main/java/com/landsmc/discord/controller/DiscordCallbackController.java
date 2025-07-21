package com.landsmc.discord.controller;

import br.lands.dev.engine.account.metadata.discord.Discord;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.landsmc.discord.ApplicationMain;
import com.landsmc.discord.request.DiscordLinkRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import redis.clients.jedis.Jedis;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

@RestController
public class DiscordCallbackController {

    @GetMapping("/discord/callback")
    public String handleCallback(@RequestParam("code") String code) {
        DiscordLinkRequest request = new DiscordLinkRequest();
        try {
            String json = request.getAccessToken(code);
            System.out.println(">>>>>>>>>>>>> " + json);
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            String state = obj.get("state").getAsString();
            String accessToken = obj.get("access_token").getAsString();
            String discordUserId = fetchDiscordUserId(accessToken);
//            userDiscordTokens.put(discordUserId, accessToken);
            try (Jedis jedis = ApplicationMain.getRedis().getResource()) {
                Discord discord = Discord.builder()
                        .id(discordUserId)
                        .linkedIn(System.currentTimeMillis())
                        .build();

                jedis.publish("discord-link-channel", new Gson().toJson(discord));
            }

            return "Discord vinculado com sucesso para usuário " + discordUserId;
        } catch (Exception e) {
            e.printStackTrace();
            return "Erro ao vincular Discord";
        }
    }

    private String fetchDiscordUserId(String accessToken) throws Exception {
        URL url = new URL("https://discord.com/api/users/@me");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);
        conn.setRequestMethod("GET");
        conn.setDoInput(true);

        try (InputStream is = conn.getInputStream(); Scanner scanner = new Scanner(is)) {
            String response = scanner.useDelimiter("\\A").next();
            JsonObject obj = JsonParser.parseString(response).getAsJsonObject();
            return obj.get("id").getAsString();
        }
    }
}