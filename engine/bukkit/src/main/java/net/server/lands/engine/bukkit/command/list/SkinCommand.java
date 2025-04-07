package net.server.lands.engine.bukkit.command.list;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.http.minecraft.MinecraftAccountService;
import net.server.lands.engine.api.skin.Skin;
import net.server.lands.engine.api.skin.enums.SkinCategory;
import net.server.lands.engine.api.skin.texture.SkinTexture;
import net.server.lands.engine.bukkit.util.protocol.ProtocolHandler;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.menu.server.skin.SkinMenu;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.logging.Level;

public class SkinCommand implements CommandInheritor {

    @Command(name = "skin", runAsync = true)
    public void skin(BukkitCommandContext context) {
        Profile profile = context.getProfile();

        Player player = context.getPlayer();

        String[] args = context.getArgs();

        if (args.length == 0) {
            new SkinMenu(player, null).build();
            return;
        }

        if (!(profile.isVip() || profile.hasPermission(Constant.SKIN_ACCESS_PERMISSION))) {
            profile.send("§cVocê não pode selecionar outra skin! Adquira o rank " + GroupType.PRO.getColoredName()
                    + "§c ou compre o acesso em: §e" + Constant.SERVER_STORE);
            return;
        }

        String search = args[0];

        if (search.equalsIgnoreCase("#") || search.equalsIgnoreCase("reset")) {
            if (!profile.isOriginal()) {
                profile.send("§cVocê não tem skins para restaurar.");
                return;
            }

            if (profile.isUsingOwnSkin()) {
                profile.send("§cVocê não está utilizando nenhuma skin.");
                return;
            }

            profile.send("§aRedefinindo...");

            try {
                Skin main = profile.getMainSkin();

                profile.setSkin(main);

                ProtocolHandler.changePlayerSkin(player, main);

                profile.send("§aA sua skin foi redefinida com sucesso!");
            } catch (Exception e) {
                Engine.getLogger().log(Level.WARNING, "[Skin] Erro ao tentar redefinir a skin de " + profile.getName() + "!", e);

                profile.send("§cOcorreu um erro ao tentar redefinir a sua skin.");
            }

            return;
        }

        if (profile.isUsingSkin(search)) {
            profile.send("§cVocê já está usando essa skin.");
            return;
        }

        UUID skinId = MinecraftAccountService.getPlayerId(search);

        if (skinId == null) {
            profile.send("§cA skin solicitada não foi encontrada.");
            return;
        }

        SkinTexture texture = MinecraftAccountService.getSkinTexture(skinId);

        if (texture == null) {
            profile.send("§cNão foi possível requisitar as texturas da skin solicitada.");
            return;
        }

        profile.send("§aAlterando...");

        try {
            Skin skin = new Skin(SkinCategory.CUSTOM, skinId, search, texture);

            profile.setSkin(skin);

            ProtocolHandler.changePlayerSkin(player, skin);

            profile.send("§aA sua skin foi alterada com sucesso!");
        } catch (Exception e) {
            Engine.getLogger().log(Level.WARNING, "[Skin] Erro ao tentar alterar a skin de " + profile.getName() + "!", e);

            profile.send("§cOcorreu um erro ao tentar alterar a sua skin.");
        }
    }
}
