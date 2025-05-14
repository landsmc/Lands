package net.server.lands.arcade.game.list.arena.objects.kit;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.arcade.game.list.arena.objects.controller.KitController;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.arcade.game.list.arena.objects.kit.list.Caster;
import net.server.lands.arcade.game.list.arena.objects.kit.list.Neo;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.provider.types.ArenaUser;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.cooldown.Cooldown;
import net.server.lands.engine.bukkit.service.manager.list.CooldownManager;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.assignment.Assignment;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.permission.Permission;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public abstract class Kit {

    private final String name;
    private final ItemStack icon;

    private final KitStyle style;

    private final List<String> description;

    private List<GroupType> ranks = new ArrayList<>();
    private List<ItemStack> specialItems = new ArrayList<>();

    private List<Class<? extends Kit>> restrictedKits = new ArrayList<>();

    private int price = 0;
    private long cooldown;

    @Override
    public boolean equals(Object kitObj) {
        if (kitObj == null) return false;
        if (kitObj.getClass() != getClass()) return false;

        Kit kit = (Kit) kitObj;

        return kit.getName().equalsIgnoreCase(name);
    }

    public boolean isFree() {
        return price <= 0 || ranks.isEmpty() || ranks.contains(GroupType.DEFAULT);
    }

    public boolean isEmpty() {
        return name.equalsIgnoreCase(KitController.empty().getName());
    }

    public boolean withSpecial(ItemStack object) {
        return specialItems.stream().anyMatch(special -> special.isSimilar(object));
    }

    public void setRanks(GroupType... ranks) {
        this.ranks.addAll(Arrays.asList(ranks));
    }

    public void setSpecialItems(ItemStack... specialItems) {
        this.specialItems.addAll(Arrays.asList(specialItems));
    }

    @SafeVarargs
    public final void setRestrictedKits(Class<? extends Kit>... kits) {
        this.restrictedKits.addAll(Arrays.asList(kits));
    }

    public boolean isRestricted(Class<? extends Kit> kitClass) {
        return restrictedKits.contains(kitClass);
    }

    public boolean isAllow(Player player) {
        User user = (User) User.of(player.getUniqueId());

        return user != null
               && !user.isProtected()
               && user.getArcade().getType() == ArcadeType.PVP_ARENA
               && user instanceof ArenaUser;
    }

    public boolean isUsingKit(Player player) {
        if (!isAllow(player)) return false;

        ArenaUser user = (ArenaUser) ArenaUser.of(player.getUniqueId());

        return user.isUsingKit(this);
    }

    public boolean isNeo(Player player) {
        if (!isAllow(player)) return false;

        ArenaUser user = (ArenaUser) ArenaUser.of(player.getUniqueId());

        return user.isUsingKit(Neo.class);
    }

    public String getPermission() {
        return "arcade.pvp.kit." + name.toLowerCase();
    }

    public boolean hasKit(Player player) {
        if (isFree()) return true;

        Profile account = Engine.getProfileController().of(player.getUniqueId());

        if (account == null) return false;

        if (ranks.stream().anyMatch(rank -> account.getGroup().getType().ordinal() >= rank.ordinal())) return true;

        return account.hasPermission(getPermission());
    }

    public void setKit(Player player) {
        Profile account = Engine.getProfileController().of(player.getUniqueId());

        if (account != null)
            account.setPermission(new Permission(getPermission(), Constant.CONSOLE_ID, -1));
    }

    public boolean hasCooldown(Player player) {
        CooldownManager manager = BukkitEngine.getManager().getCooldown();

        String name = getName().toLowerCase();

        if (manager.hasCooldown(player, "kit-" + name)) {
            Cooldown cooldown = manager.getCooldown(player, "kit-" + name);

            if (cooldown == null) return false;

            player.sendMessage("§cAguarde " + new DecimalFormat("#.#").format(cooldown.getRemaining()) + "s para usar o kit " + getName() + " novamente.");
            return true;
        }

        return false;
    }

    public void applyCooldown(Player player) {
        ArenaUser user = (ArenaUser) ArenaUser.of(player.getUniqueId());

        if (user == null) return;

        long cooldown = getCooldown();

        if (user.isUsingKit(Caster.class))
            cooldown = cooldown / 2;

        BukkitEngine.getManager().getCooldown().addCooldown(player.getUniqueId(), "kit-" + name, cooldown);
    }
}
