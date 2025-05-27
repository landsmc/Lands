package br.lands.dev.engine.bukkit.menu.server.skin;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.skin.Skin;
import br.lands.dev.engine.api.skin.library.SkinLibrary;
import br.lands.dev.engine.api.skin.library.collection.SkinCollection;
import br.lands.dev.engine.api.skin.library.collection.cache.SkinCollectionCacheLoader;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.bukkit.util.protocol.ProtocolHandler;
import br.lands.dev.engine.util.list.DateUtil;
import br.lands.dev.engine.util.list.cooldown.CooldownType;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class SkinCollectionMenu extends Menu {

    private final Account account;

    private final List<SkinCollectionFilter> filterList;

    @Setter
    private SkinCollectionFilter filter;

    public SkinCollectionMenu(Player player, Menu last) {
        super(player, "Biblioteca de skins", last, 6, 21);

        this.account = Engine.getProfileController().of(player.getUniqueId());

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
    public void build() {
        clear();

        List<SkinLibrary> list = filter.getFilter().handle(SkinCollectionCacheLoader.getAllSkins());

        if (list.isEmpty())
            addErrorButton("§cNão há skins disponíveis...");
        else {
            page(list, 10, (skin, slot) -> {
                boolean isUsing = account.isUsingSkin(skin.getTexture());

                add(slot, Item.of(Material.SKULL_ITEM, 3, (isUsing ? "§c" : "§a") + skin.getName(),
                                "§7Coleção: " + skin.getCollection().getColoredName(),
                                "§7Gênero: " + skin.getGender().getColoredName(),
                                "",
                                "§7Postado em: §f" + DateUtil.getSimpleDate(skin.getCreatedAt()),
                                "",
                                (isUsing ? "§cSelecionada." : "§eClique para selecionar."))
                        .skullByBase64(skin.getValue())
                        .click(event -> {

                            if (isUsing) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            if (account.hasCooldown(CooldownType.SKIN_CHANGE)) {
                                sound(MenuSound.ERROR);

                                account.send("§cAguarde " + account.getCooldownTime(CooldownType.SKIN_CHANGE) + " para usar outra skin novamente.");
                                return;
                            }

                            close();
                            sound(MenuSound.DONE);

                            Skin object = new Skin(skin.getCategory(), skin.getId(), skin.getName(), skin.getTexture());

                            account.setSkin(object);

                            ProtocolHandler.changePlayerSkin(getPlayer(), object);

                            account.send("§aVocê selecionou a skin " + skin.getName() + " com sucesso.");

                            if (!account.isVip())
                                account.setCooldown(CooldownType.SKIN_CHANGE, TimeUnit.SECONDS.toMillis(5));

                        }));
            });

            add(getTotalSlots() - 3, buildFilter());
        }

        if (isReturnable())
            addBackButton();

        show();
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

                    build();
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
