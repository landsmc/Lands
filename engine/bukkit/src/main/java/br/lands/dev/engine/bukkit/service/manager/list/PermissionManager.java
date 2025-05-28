package br.lands.dev.engine.bukkit.service.manager.list;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.account.Account;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;

import java.util.List;
import java.util.Map;

public class PermissionManager {

    public static void loadPermissions(Player player) {
        Account account = Engine.getAccountController().of(player.getUniqueId());

        if (account == null) return;

        PermissionAttachment attachment = player.addAttachment(BukkitEngine.getInstance());

        // Iniciando lista com permissões do rank atual
        List<String> permissions = account.getPermissionsKeys();

        // Adicionando permissões da conta
        account.getPermissions().forEach(entry -> permissions.add(entry.getKey()));

        permissions.forEach(permission -> attachment.setPermission(permission, true));
    }

    public static void addPermissions(Player player, String... permissions) {

        PermissionAttachment attachment = player.addAttachment(BukkitEngine.getInstance());

        for (String permission : permissions) {
            attachment.setPermission(permission, true);
        }

    }

    public static void unloadPermissions(Player player) {
        for (PermissionAttachmentInfo permission : player.getEffectivePermissions()) {
            PermissionAttachment attachment = permission.getAttachment();

            if (attachment == null) return;

            Map<String, Boolean> flags = attachment.getPermissions();

            flags.forEach((key, value) -> attachment.setPermission(key, false));
        }
    }
}