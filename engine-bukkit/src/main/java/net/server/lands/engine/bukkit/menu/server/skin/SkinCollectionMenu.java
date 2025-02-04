package net.server.lands.engine.bukkit.menu.server.skin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.skin.Skin;
import net.server.lands.engine.api.skin.library.SkinLibrary;
import net.server.lands.engine.api.skin.library.collection.SkinCollection;
import net.server.lands.engine.api.skin.library.collection.cache.SkinCollectionCacheLoader;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.api.protocol.ProtocolHandler;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class SkinCollectionMenu extends Menu {

    private final Profile profile;

    private final List<SkinCollectionFilter> filterList;

    @Setter
    private SkinCollectionFilter filter;

    public SkinCollectionMenu(Player player, Menu last) {
        super(player, "Biblioteca de skins", last, 6, 21);

        this.profile = Engine.getProfileController().of(player.getUniqueId());

        // Adicionando filtros
        this.filterList = new ArrayList<>(Arrays.asList(
                new SkinCollectionFilter("A-Z", skins -> skins.stream().sorted(Comparator.comparing(SkinLibrary::getName)).collect(Collectors.toList())),
                new SkinCollectionFilter("Z-A", skins -> skins.stream().sorted(Comparator.comparing(SkinLibrary::getName).reversed()).collect(Collectors.toList()))
        ));

        // Buscando coleções
        SkinCollectionCacheLoader.getCollections()
                .stream()
                .sorted(Comparator.comparing(SkinCollection::getName))
                .forEach(collection -> filterList.add(new SkinCollectionFilter(
                        collection.getName(),
                        skins -> skins.stream().filter(skin -> skin.hasCollection(collection)).collect(Collectors.toList()))));

        this.filter = filterList.get(0);
    }

    @Override
    public void handle() {
        clear();

        List<SkinLibrary> list = filter.getFilter().handle(SkinCollectionCacheLoader.getAllSkins());

        if (list.isEmpty())
            addErrorButton("§cNão há skins disponíveis...");
        else {
            buildPageItems(list, 10, (skin, slot) -> {
                boolean isUsing = profile.isUsingSkin(skin.getTexture());

                addItem(slot, Item.of(Material.SKULL_ITEM, 3, (isUsing ? "§c" : "§a") + skin.getName(),
                                "§7Coleção: " + skin.getCollection().getColoredName(),
                                "§7Postado em: §f" + DateUtil.getSimpleDate(skin.getCreatedAt()),
                                "",
                                (isUsing ? "§cSelecionada." : "§eClique para selecionar."))
                        .skullByBase64(skin.getValue())
                        .click(event -> {

                            if (isUsing) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            close();
                            sound(MenuSound.DONE);

                            Skin object = new Skin(skin.getCategory(), skin.getId(), skin.getName(), skin.getTexture());

                            profile.setSkin(object);

                            ProtocolHandler.changePlayerSkin(getPlayer(), object);

                            profile.send("§aA skin " + skin.getName() + " foi selecionada.");
                        }));
            });

            addItem(getTotalSlots() - 4, buildFilter());
        }

        if (isReturnable())
            addBackButton();

        display();
    }

    protected SkinCollectionFilter nextFilter() {
        int indexOf = filterList.indexOf(filter);

        return indexOf == filterList.size() - 1 ? filterList.get(0) : filterList.get(indexOf + 1);
    }

    protected Item buildFilter() {
        List<String> lore = new ArrayList<>(Arrays.asList(
                "",
                "§8Opções:"));

        int currentIndex = filterList.indexOf(this.filter);
        int maxLines = 4;

        int startIndex = Math.max(0, currentIndex - 1);

        if (currentIndex == filterList.size() - 2) {
            startIndex++;
        }

        if (startIndex + maxLines > filterList.size()) {
            startIndex = filterList.size() - maxLines;
        }

        for (int i = startIndex; i < startIndex + maxLines; i++) {
            lore.add((i == currentIndex ? "§a> " : "§7") + filterList.get(i).getName());
        }

        int remainingItems = filterList.size() - maxLines;

        lore.add("§7..." + (remainingItems > 0 ? "(+" + remainingItems + ")" : ""));

        lore.addAll(Arrays.asList(
                "",
                "§eClique para alternar."));

        return Item.of(Material.HOPPER, "§bFiltrando por:", lore)
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    setFilter(nextFilter());

                    handle();
                });
    }

    @Getter
    @AllArgsConstructor
    public static class SkinCollectionFilter {
        private final String name;
        private final SkinListFilter filter;
    }

    public interface SkinListFilter {
        List<SkinLibrary> handle(List<SkinLibrary> skins);
    }
}
