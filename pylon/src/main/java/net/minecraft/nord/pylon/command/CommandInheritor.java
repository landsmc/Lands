package net.minecraft.nord.pylon.command;

import net.minecraft.nord.pylon.Pylon;

/**
 * Herda todos os comandos disponíveis.
 */
public interface CommandInheritor {

    String TARGET_NOT_FOUND = "§cO alvo solicitado não foi encontrado.",
            SAME_SENDER = "§cVocê não pode executar o comando em si mesmo.";

    default void log(String message) {
        Pylon.getProfileController()
                .list(profile -> profile.isStaffer() && profile.getToggle().isCommandLogsEnabled())
                .forEach(profile -> profile.send("§7[" + message + "]"));
    }
}
