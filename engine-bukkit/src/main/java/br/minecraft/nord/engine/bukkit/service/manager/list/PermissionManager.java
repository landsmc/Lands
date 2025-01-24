package br.minecraft.nord.engine.bukkit.service.manager.list;

import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.bukkit.BukkitEngine;
import br.minecraft.nord.engine.profile.Profile;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;

import java.util.List;
import java.util.Map;

public class PermissionManager {

    public static void loadPermissions(Player player) {
        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        if (profile == null) return;

        PermissionAttachment attachment = player.addAttachment(BukkitEngine.getInstance());

        // Iniciando lista com permissões do rank atual
        List<String> permissions = profile.getPermissionsKeys();

        // Adicionando permissões da conta
        profile.getPermissions().forEach(entry -> permissions.add(entry.getKey()));

        permissions.forEach(permission -> attachment.setPermission(permission, true));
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