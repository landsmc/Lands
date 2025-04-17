package net.server.lands.arcade.game.objects.team.data.structure.trap;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.arcade.game.objects.mineral.Mineral;
import net.server.lands.arcade.game.objects.team.Team;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public record Trap(Type type, Category category) {

    public void execute(Player player, Team team) {
        type.getAction().execute(player, team);
    }

    public String getName() {
        return type.getName();
    }

    public Item getIcon() {
        return type.getIcon();
    }

    public int getCost() {
        return type.getCost();
    }

    public List<String> getDescription() {
        return type.getDescription();
    }

    public int id() {
        return category.ordinal() + 1;
    }

    interface Action {
        void execute(Player player, Team team);
    }

    enum Category {
        PRIMARY, SECONDARY, THIRD;

        public static Category of(int id) {
            return values()[id];
        }
    }

    @Getter
    @AllArgsConstructor
    enum Type {

        BLACKOUT("Apagão", Material.EYE_OF_ENDER, Mineral.DIAMOND, 1, List.of(
                "§7Aplique os efeitos Cegueira",
                "§7e Lentidão por 8 segundos."
        ), (executor, team) -> {
            executor.addPotionEffects(
                    new PotionEffect(PotionEffectType.BLINDNESS, 20 * 8, 0),
                    new PotionEffect(PotionEffectType.SLOW, 20 * 8, 0)
            );
        }),

        FATIGUE("Fadiga", Material.GOLD_PICKAXE, Mineral.DIAMOND, 1, Collections.singletonList(
                "§7Cause fadiga nos invasores."
        ), ((executor, team) -> executor.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, 20 * 5, 0)))),

        COUNTER_OFFENSIVE("Contra-ofensiva", Material.FEATHER, Mineral.DIAMOND, 4, List.of(
                "§7Ao invadirem sua ilha",
                "§7todos membros receberão Velocidade II",
                "§7Super Pulo I e Força I por 5s."
        ), (executor, team) -> {
            for (Player player : team.getPlayers()) {
                if (player.equals(executor) || !team.inIsland(player)) continue;

                player.addPotionEffects(
                        new PotionEffect(PotionEffectType.SPEED, 20 * 5, 1),
                        new PotionEffect(PotionEffectType.JUMP, 20 * 5, 0),
                        new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20 * 5, 0)
                );

                player.sendMessage("§c§lContra-ofensiva: §cA sua ilha foi invadida. Você ficou mais forte!");
                player.playSound(Sound.AMBIENCE_THUNDER);
            }
        }),

        CURSE("Maldição", Item.of(Material.SKULL_ITEM, 3).skullByBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWQ4ZWY1Yjg2MGU0N2Q2NmY3ZTAwZjZjOWY3ZjViZGM5MzVlZGJjZTAwYWViNzU2ZjQxNTk5OWFkZTE2ZTM2YyJ9fX0="),
                Mineral.DIAMOND, 3, List.of(
                "§7Quem pisar na sua ilha,",
                "§7será amaldiçoado."
        ), ((executor, team) -> executor.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 20 * 5, 1))));

        private final String name;

        private final Item icon;
        private final Mineral mineral;

        private final int cost;
        private final List<String> description;

        private final Action action;

        Type(String name, Material icon, Mineral ore, int cost, List<String> description, Action action) {
            this(name, Item.of(icon), ore, cost, description, action);
        }

        public static Type of(String name) {
            return Stream.of(values())
                    .filter(trap -> trap.name().equalsIgnoreCase(name) || trap.getName().equalsIgnoreCase(name))
                    .findFirst()
                    .orElse(null);
        }

        public boolean canPurchase(Player player) {
            return BukkitUtil.getItemAmount(player, mineral.getMaterial()) >= cost;
        }
    }
}
