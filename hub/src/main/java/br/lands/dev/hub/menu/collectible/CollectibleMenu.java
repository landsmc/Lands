package br.lands.dev.hub.menu.collectible;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.type.artifact.ArtifactCollectible;
import br.lands.dev.engine.api.collectible.type.companion.CompanionCollectible;
import br.lands.dev.engine.api.collectible.type.hat.HatCollectible;
import br.lands.dev.engine.api.collectible.type.join.JoinCollectible;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.title.cache.TitleCacheLoader;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.controller.list.CollectibleController;
import br.lands.dev.engine.member.type.hub.HubMember;
import br.lands.dev.engine.util.Util;
import br.lands.dev.hub.menu.collectible.artifact.GadgetMenu;
import br.lands.dev.hub.menu.collectible.companion.CompanionMenu;
import br.lands.dev.hub.menu.collectible.hat.HatMenu;
import br.lands.dev.hub.menu.collectible.join.EntryMessageMenu;
import br.lands.dev.hub.menu.collectible.title.TitleMenu;
import br.lands.dev.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.List;

public class CollectibleMenu extends Menu {

    private final HubMember member;

    private final Account account;

    private final CollectibleController controller;

    public CollectibleMenu(Player player) {
        super(player, "Colecionáveis", 5);

        User user = (User) User.of(player.getUniqueId());

        this.member = user.getMember();

        this.account = user.getAccount();

        this.controller = Engine.getCollectibleController();
    }

    @Override
    public void build() {
        clear();

        if (member == null)
            addErrorButton("§cOs seus dados não foram carregados.");
        else {

            add(2, 3, buildHat());
            add(2, 5, buildParticle());
            add(2, 7, buildPets());

            add(4, 3, buildGadget());
            add(4, 5, buildJoin());
            add(4, 7, buildTitle());
        }

        show();
    }

    protected Item buildTitle() {
        int current = account.getTitles().size() + 1,
                total = TitleCacheLoader.count();

        int percentage = Util.percentage(current, total);

        return Item.of(Material.NAME_TAG, "§aTítulos",
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Um título que ficará",
                        "§7sobre a sua cabeça.",
                        "",
                        "§7Selecionado: §a" + (account.getTitle().isEmpty() ? "Nenhum" : account.getTitle().getName()),
                        "",
                        "§eClique para ver mais.")
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new TitleMenu(account, this).build();
                });
    }

    protected Item buildHat() {
        List<HatCollectible> hatList = controller.list(CollectibleCategory.HAT)
                .stream()
                .filter(collectible -> collectible instanceof HatCollectible)
                .map(collectible -> (HatCollectible) collectible)
                .toList();

        int current = member.getTotalCollectibles(CollectibleCategory.HAT),
                total = hatList.size();

        Collectible collectible = member.getActiveCollectible(CollectibleCategory.HAT);

        int percentage = Util.percentage(current, total);

        return Item.of(Material.GOLD_HELMET, "§aChapéus",
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Um chapéu customizado",
                        "§7que ficará como capacete.",
                        "",
                        "§7Selecionada: §a" + (collectible != null ? collectible.getName() : "Nenhuma"),
                        "",
                        "§eClique para ver mais.")
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new HatMenu(getPlayer(), member, this).build();
                });
    }

    protected Item buildPets() {
        List<CompanionCollectible> companionList = controller.list(CollectibleCategory.COMPANION)
                .stream()
                .filter(collectible -> collectible instanceof CompanionCollectible)
                .map(collectible -> (CompanionCollectible) collectible)
                .toList();

        int current = member.getTotalCollectibles(CollectibleCategory.COMPANION),
                total = companionList.size();

        Collectible collectible = member.getActiveCollectible(CollectibleCategory.COMPANION);

        int percentage = Util.percentage(current, total);

        return Item.of(Material.BONE, "§aPets",
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Chame o seu pet",
                        "§7para andar ao seu lado.",
                        "",
                        "§7Selecionado: §a" + (collectible != null ? collectible.getName() : "Nenhum"),
                        "",
                        "§eClique para ver mais.")
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new CompanionMenu(getPlayer(), member, this).build();
                });
    }

    protected Item buildGadget() {
        List<ArtifactCollectible> artifactList = controller.list(CollectibleCategory.ARTIFACT)
                .stream()
                .filter(collectible -> collectible instanceof ArtifactCollectible)
                .map(collectible -> (ArtifactCollectible) collectible)
                .toList();

        int current = member.getTotalCollectibles(CollectibleCategory.ARTIFACT),
                total = artifactList.size();

        Collectible collectible = member.getActiveCollectible(CollectibleCategory.ARTIFACT);

        int percentage = Util.percentage(current, total);

        return Item.of(Material.LEASH, "§aGadgets",
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Divirta-se utilizando",
                        "§7os gadgets.",
                        "",
                        "§7Selecionado: §a" + (collectible != null ? collectible.getName() : "Nenhum"),
                        "",
                        "§eClique para ver mais.")
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new GadgetMenu(getPlayer(), member, this).build();
                });
    }

    protected Item buildJoin() {
        List<JoinCollectible> artifactList = controller.list(CollectibleCategory.JOIN)
                .stream()
                .filter(collectible -> collectible instanceof JoinCollectible)
                .map(collectible -> (JoinCollectible) collectible)
                .toList();

        int current = member.getTotalCollectibles(CollectibleCategory.JOIN),
                total = artifactList.size();

        Collectible collectible = member.getActiveCollectible(CollectibleCategory.JOIN);

        int percentage = Util.percentage(current, total);

        return Item.of(Material.BOOK_AND_QUILL, "§aMensagens de entrada",
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Ao entrar no servidor,",
                        "§7uma mensagem exclusiva será enviada.",
                        "",
                        "§7Selecionado: §a" + (collectible != null ? collectible.getName() : "Nenhum"),
                        "",
                        "§eClique para ver mais.")
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new EntryMessageMenu(getPlayer(), member, this).build();
                });
    }

    protected Item buildParticle() {
        int current = 0,
                total = 0;

        int percentage = Util.percentage(current, total);

        return Item.of(Material.ENCHANTMENT_TABLE, "§aPartículas",
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Esbanje efeitos únicos,",
                        "§7nos lobbies.",
                        "",
                        "§7Selecionado: §aNenhum",
                        "",
                        "§eClique para ver mais.")
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                });
    }
}
