package net.server.lands.engine.bukkit.menu.arcade.type.bedwars.collectible;

import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.BedCollectible;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.BedCollectibleController;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.type.BedCollectibleType;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.List;

public class CollectibleMenu extends Menu {

    private final BedMember member;
    private final BedCollectibleType type;

    public CollectibleMenu(Player player, BedMember member, BedCollectibleType type, Menu last) {
        super(player, type.getName(), last, 6, 21);

        this.member = member;
        this.type = type;
    }

    @Override
    public void build() {
        clear();

        Profile account = member.getProfile();

        List<BedCollectible> collectibles = BedCollectibleController.list(type);

        collectibles.sort((a, b) -> {
            if (a.getName().equalsIgnoreCase("Nenhuma") || a.getName().equalsIgnoreCase("Padrão")) return -1;
            if (b.getName().equalsIgnoreCase("Nenhuma") || b.getName().equalsIgnoreCase("Padrão")) return 1;

            if (a.getName().equalsIgnoreCase("Aleatório")) return -1;
            if (b.getName().equalsIgnoreCase("Aleatório")) return 1;

            boolean aHasPermission = a.hasPermission(account);
            boolean bHasPermission = b.hasPermission(account);

            if (aHasPermission && bHasPermission)
                return a.getName().compareToIgnoreCase(b.getName());

            if (aHasPermission) return -1;
            if (bHasPermission) return 1;

            return a.getName().compareToIgnoreCase(b.getName());
        });

        page(collectibles, 10, (collectible, slot) -> {

            boolean isUsing = member.isActivateCollectible(collectible), hasAccess = collectible.hasPermission(account);

            Item icon = collectible.getIcon().clone()
                    .name((!hasAccess ? "§c" : "§a") + collectible.getName())
                    .flags(ItemFlag.values());

            if (isUsing)
                icon.enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 1);

            List<String> lore = new ArrayList<>(collectible.getLore());

            if (!lore.isEmpty())
                lore.add("");

            if (!collectible.isFree()) {
                StringBuilder builder = new StringBuilder("§7Incluso no ");

                List<GroupType> ranks = collectible.getRanks();

                if (ranks.size() == 1) {
                    GroupType rank = ranks.get(0);

                    builder.append(rank.getBoldColorName().toUpperCase());
                } else {
                    int index = 1;
                    boolean end = false;
                    for (GroupType rank : ranks) {
                        if (index >= ranks.size()) end = true;

                        builder.append(rank.getBoldColorName().toUpperCase()).append("§r").append(end ? "." : ", ");

                        index++;
                    }
                }

                if (lore.isEmpty())
                    lore.add("");

                lore.add(builder.toString());
                lore.add("");
            }

            CollectibleRarity rarity = collectible.getRarity();

            if (rarity != null) {
                lore.add("§7Raridade: " + rarity.getColoredName());
                lore.add("");
            }

            lore.add(isUsing ? "§aJá selecionado." : !hasAccess ? "§cSem acesso." : "§eClique para selecionar!");

            /* Atualizando dados do ícone */
            icon.lore(lore);

            icon.click(event -> {
                if (!hasAccess || isUsing) {
                    sound(MenuSound.ERROR);
                    return;
                }

                member.setCollectible(collectible);

                getPlayer().sendMessage("§eVocê selecionou §6" + collectible.getName() + "§e!");

                sound(MenuSound.SUCCESS);
                build();
            });

            add(slot, icon);
        });

        /* Colecionável atual */
        BedCollectible current = member.getActiveCollectible(type);

        if (current != null)
            add(getTotalSlots() - 5, current.getIcon().clone()
                    .name("§eSelecionado - §6" + current.getName())
                    .flags(ItemFlag.values())
                    .lore(current.getLore()));

        if (isReturnable())
            addBackButton(getTotalSlots() - 6);

        show();
    }
}
