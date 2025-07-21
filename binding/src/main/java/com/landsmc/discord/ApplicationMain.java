package com.landsmc.discord;

import br.lands.dev.engine.backend.database.type.redis.RedisDatabase;
import lombok.Getter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApplicationMain {
    @Getter
    private static RedisDatabase redis;

    public static void main(String[] args) {
        redis = new RedisDatabase(false);
        redis.handle();
        SpringApplication.run(ApplicationMain.class, args);
    }
}
