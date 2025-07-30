package br.lands.dev.engine.bukkit.command.list;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.http.minecraft.MinecraftAccountService;
import br.lands.dev.engine.api.skin.Skin;
import br.lands.dev.engine.api.skin.enums.SkinCategory;
import br.lands.dev.engine.api.skin.texture.SkinTexture;
import br.lands.dev.engine.bukkit.util.protocol.ProtocolHandler;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.bukkit.menu.server.skin.SkinMenu;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.logging.Level;

public class SkinCommand implements CommandInheritor {

    @Command(name = "skin", runAsync = true)
    public void skin(BukkitCommandContext context) {
        Account account = context.getAccount();

        Player player = context.getPlayer();

        String[] args = context.getArgs();

        if (args.length == 0) {
            new SkinMenu(player, null).build();
            return;
        }

        String search = args[0];

        if (search.equalsIgnoreCase("#") || search.equalsIgnoreCase("reset")) {
            if (!account.isOriginal()) {
                account.send("§cVocê não tem skins para restaurar.");
                return;
            }

            if (account.isUsingOwnSkin()) {
                account.send("§cVocê não está utilizando nenhuma skin.");
                return;
            }

            account.send("§aRedefinindo...");

            try {
                SkinTexture skinTexture = MinecraftAccountService.getSkinTexture(player.getUniqueId());
                Skin skin = new Skin(SkinCategory.OWN, player.getUniqueId(), player.getName(), skinTexture);
                account.setSkin(skin);

                ProtocolHandler.changePlayerSkin(player, skin);

                account.send("§aA sua skin foi redefinida com sucesso!");
            } catch (Exception e) {
                Engine.getLogger().log(Level.WARNING, "[Skin] Erro ao tentar redefinir a skin de " + account.getName() + "!", e);

                account.send("§cOcorreu um erro ao tentar redefinir a sua skin.");
            }

            return;
        }

        if (!(account.isVip() || account.hasPermission(Constant.SKIN_ACCESS_PERMISSION))) {
            account.send("§cVocê não pode selecionar outra skin! Adquira o rank " + GroupType.APEX.getColoredName()
                    + "§c ou compre o acesso em: §e" + Constant.SERVER_STORE);
            return;
        }

        if (account.isUsingSkin(search)) {
            account.send("§cVocê já está usando essa skin.");
            return;
        }

        UUID skinId = MinecraftAccountService.getPlayerId(search);

        if (skinId == null) {
            account.send("§cA skin solicitada não foi encontrada.");
            return;
        }

        SkinTexture texture = MinecraftAccountService.getSkinTexture(skinId);

        if (texture == null) {
            account.send("§cNão foi possível requisitar as texturas da skin solicitada.");
            return;
        }

        account.send("§aAlterando...");

        try {
            Skin skin = new Skin(SkinCategory.CUSTOM, skinId, search, texture);

            account.setSkin(skin);

            ProtocolHandler.changePlayerSkin(player, skin);

            account.send("§aA sua skin foi alterada com sucesso!");
        } catch (Exception e) {
            Engine.getLogger().log(Level.WARNING, "[Skin] Erro ao tentar alterar a skin de " + account.getName() + "!", e);

            account.send("§cOcorreu um erro ao tentar alterar a sua skin.");
        }
    }
}
