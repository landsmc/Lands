package net.minecraft.nord.lobby;

import lombok.Getter;
import net.minecraft.nord.lobby.architect.loader.ArchitectLoader;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.bukkit.BukkitPylon;
import net.minecraft.nord.pylon.bukkit.api.option.ServerOptions;
import net.minecraft.nord.pylon.bukkit.command.structure.BukkitCommandHandler;
import net.minecraft.nord.pylon.bukkit.listener.ListenerHandler;
import org.bukkit.Bukkit;

public class Hub extends BukkitPylon {

    @Getter
    private static ArchitectLoader loader;

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando Hub...");

        loader = new ArchitectLoader(this);

        Pylon.setServerType(loader.getArchitect().getServer());

        ServerOptions.SPAWN_CREATURES = true;
        ServerOptions.DEFAULT_CHAT = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();

        if (loader.getArchitect() == null) {
            getLogger().severe("Não foi possível carregar as configurações...");

            Bukkit.shutdown();
        } else
            loader.getArchitect().load();

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".hub.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".hub");

        getLogger().info("Hub inicializado com sucesso.");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        loader.getArchitect().unload();

        getLogger().info("Hub desligado com sucesso.");
    }
}
