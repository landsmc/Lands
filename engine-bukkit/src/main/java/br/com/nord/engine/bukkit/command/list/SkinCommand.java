package br.com.nord.engine.bukkit.command.list;

import br.com.nord.engine.Constant;
import br.com.nord.engine.Engine;
import br.com.nord.engine.api.skin.Skin;
import br.com.nord.engine.api.skin.enums.SkinCategory;
import br.com.nord.engine.api.skin.texture.SkinTexture;
import br.com.nord.engine.bukkit.api.protocol.ProtocolHandler;
import br.com.nord.engine.bukkit.command.structure.BukkitCommandContext;
import br.com.nord.engine.bukkit.menu.server.skin.SkinMenu;
import br.com.nord.engine.command.CommandInheritor;
import br.com.nord.engine.command.annotation.Command;
import br.com.nord.engine.profile.Profile;
import br.com.nord.engine.profile.metadata.group.type.GroupType;

import java.util.UUID;
import java.util.logging.Level;

public class SkinCommand implements CommandInheritor {

    @Command(name = "skin", runAsync = true)
    public void skin(BukkitCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            new SkinMenu(context.getPlayer()).handle();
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

                ProtocolHandler.changePlayerSkin(context.getPlayer(), main);

                profile.send("§aA sua skin foi redefinida com sucesso!");
            } catch (Exception e) {
                Engine.getLogger().log(Level.WARNING, "[Skin] Erro ao tentar redefinir a skin de " + profile.getName() + "!", e);

                profile.send("§cOcorreu um erro ao tentar redefinir a sua skin.");
            }

            return;
        }

        if (profile.isUsingSkin(search)) {
            profile.send("§cVocê já está utilizando essa skin.");
            return;
        }

        UUID skinId = Engine.getMojang().getUuid(search);

        if (skinId == null) {
            profile.send("§cA skin solicitada não foi encontrada.");
            return;
        }

        SkinTexture texture = Engine.getMojang().getSkinTexture(skinId);

        if (texture == null) {
            profile.send("§cNão foi possível requisitar as texturas da skin solicitada.");
            return;
        }

        profile.send("§aAlterando...");

        try {
            Skin skin = new Skin(SkinCategory.CUSTOM, skinId, search, texture);

            profile.setSkin(skin);

            ProtocolHandler.changePlayerSkin(context.getPlayer(), skin);

            profile.send("§aA sua skin foi alterada com sucesso!");
        } catch (Exception e) {
            Engine.getLogger().log(Level.WARNING, "[Skin] Erro ao tentar alterar a skin de " + profile.getName() + "!", e);

            profile.send("§cOcorreu um erro ao tentar alterar a sua skin.");
        }
    }
}
