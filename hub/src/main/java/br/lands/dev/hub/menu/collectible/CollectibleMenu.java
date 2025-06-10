package br.lands.dev.hub.menu.collectible;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.type.artifact.ArtifactCollectible;
import br.lands.dev.engine.api.collectible.type.balloon.BalloonCollectible;
import br.lands.dev.engine.api.collectible.type.banner.BannerCollectible;
import br.lands.dev.engine.api.collectible.type.companion.CompanionCollectible;
import br.lands.dev.engine.api.collectible.type.emotion.EmotionCollectible;
import br.lands.dev.engine.api.collectible.type.hat.HatCollectible;
import br.lands.dev.engine.api.collectible.type.join.JoinCollectible;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.title.cache.TitleCacheLoader;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.controller.list.CollectibleController;
import br.lands.dev.engine.member.type.hub.HubMember;
import br.lands.dev.engine.util.Util;
import br.lands.dev.hub.menu.collectible.artifact.ArtifactMenu;
import br.lands.dev.hub.menu.collectible.balloon.BalloonMenu;
import br.lands.dev.hub.menu.collectible.banner.BannerMenu;
import br.lands.dev.hub.menu.collectible.companion.CompanionMenu;
import br.lands.dev.hub.menu.collectible.emotion.EmotionMenu;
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

            add(2, 2, buildBalloon());
            add(2, 4, buildCompanion());
            add(2, 6, buildArtifact());
            add(2, 8, buildJoin());

            add(4, 2, buildHat(scale(4, 2)));
            add(4, 4, buildEmotion());
            add(4, 6, buildTitle());
            add(4, 8, buildBanner());
        }

        show();
    }

    protected Item buildTitle() {
        int current = account.getTitles().size() + 1,
                total = TitleCacheLoader.count();

        int percentage = Util.percentage(current, total);

        return Item.of(Material.BOOK_AND_QUILL, "§aTítulos",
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

    protected Item buildHat(int slot) {
        List<HatCollectible> hatList = controller.list(CollectibleCategory.HAT)
                .stream()
                .filter(collectible -> collectible instanceof HatCollectible)
                .map(collectible -> (HatCollectible) collectible)
                .toList();

        int current = member.getTotalCollectibles(CollectibleCategory.HAT),
                total = hatList.size();

        Collectible collectible = member.getActiveCollectible(CollectibleCategory.HAT);

        int percentage = Util.percentage(current, total);

        return Item.of(Material.SKULL_ITEM, 3, "§aCabeças",
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Uma cabeça personalizada",
                        "§7que ficará como capacete.",
                        "",
                        "§7Selecionada: §a" + (collectible != null ? collectible.getName() : "Nenhuma"),
                        "",
                        "§eClique para ver mais.")
                .skullByBase64(hatList.get(Engine.getRandom().nextInt(hatList.size())).getHeadValue())
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new HatMenu(getPlayer(), member, this).build();
                })
                .updater(view -> {
                    if (!view.getTitle().equalsIgnoreCase(getTitle())) return;

                    Item item = getContents().get(slot);

                    if (item != null) {

                        item.skullByBase64(hatList.get(Engine.getRandom().nextInt(hatList.size())).getHeadValue());

                        view.setItem(slot, item);

                        getPlayer().updateInventory();
                    }
                });
    }

    protected Item buildEmotion() {
        List<EmotionCollectible> emotionList = controller.list(CollectibleCategory.EMOTION)
                .stream()
                .filter(collectible -> collectible instanceof EmotionCollectible)
                .map(collectible -> (EmotionCollectible) collectible)
                .toList();

        int current = member.getTotalCollectibles(CollectibleCategory.EMOTION),
                total = emotionList.size();

        Collectible collectible = member.getActiveCollectible(CollectibleCategory.EMOTION);

        int percentage = Util.percentage(current, total);

        return Item.of(Material.SKULL_ITEM, 3, "§aEmoções",
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Demonstre o que você",
                        "§7sente com emoções.",
                        "",
                        "§7Selecionada: §a" + (collectible != null ? collectible.getName() : "Nenhuma"),
                        "",
                        "§eClique para ver mais.")
                .skullByUrl(emotionList.get(Engine.getRandom().nextInt(emotionList.size())).getHeadValue())
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new EmotionMenu(getPlayer(), member, this).build();
                });
    }

    protected Item buildBanner() {
        List<BannerCollectible> bannerList = controller.list(CollectibleCategory.BANNER)
                .stream()
                .filter(collectible -> collectible instanceof BannerCollectible)
                .map(collectible -> (BannerCollectible) collectible)
                .toList();

        int current = member.getTotalCollectibles(CollectibleCategory.BANNER),
                total = bannerList.size();

        Collectible collectible = member.getActiveCollectible(CollectibleCategory.BANNER);

        int percentage = Util.percentage(current, total);

        Item banner = bannerList.get(Engine.getRandom().nextInt(bannerList.size())).component();

        return banner.name("§aBandeiras")
                .lore(
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Esbanje a sua",
                        "§7bandeira predileta.",
                        "",
                        "§7Selecionada: §a" + (collectible != null ? collectible.getName() : "Nenhuma"),
                        "",
                        "§eClique para ver mais.")
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new BannerMenu(getPlayer(), member, this).build();
                });
    }

    protected Item buildBalloon() {
        List<BalloonCollectible> balloonList = controller.list(CollectibleCategory.BALLOON)
                .stream()
                .filter(collectible -> collectible instanceof BalloonCollectible)
                .map(collectible -> (BalloonCollectible) collectible)
                .toList();

        int current = member.getTotalCollectibles(CollectibleCategory.BALLOON),
                total = balloonList.size();

        Collectible collectible = member.getActiveCollectible(CollectibleCategory.BALLOON);

        int percentage = Util.percentage(current, total);

        Collectible random = balloonList.get(Engine.getRandom().nextInt(balloonList.size()));

        return random.getIcon().name("§aBalões")
                .lore(
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Caminhe pelo mapa",
                        "§7com o seu balão.",
                        "",
                        "§7Selecionada: §a" + (collectible != null ? collectible.getName() : "Nenhuma"),
                        "",
                        "§eClique para ver mais.")
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new BalloonMenu(getPlayer(), member, this).build();
                });
    }

    protected Item buildCompanion() {
        List<CompanionCollectible> companionList = controller.list(CollectibleCategory.COMPANION)
                .stream()
                .filter(collectible -> collectible instanceof CompanionCollectible)
                .map(collectible -> (CompanionCollectible) collectible)
                .toList();

        int current = member.getTotalCollectibles(CollectibleCategory.COMPANION),
                total = companionList.size();

        Collectible collectible = member.getActiveCollectible(CollectibleCategory.COMPANION);

        int percentage = Util.percentage(current, total);

        Collectible random = companionList.get(Engine.getRandom().nextInt(companionList.size()));

        return random.getIcon().name("§aCompanheiros")
                .lore(
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Chame o seu companheiro",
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

    protected Item buildArtifact() {
        List<ArtifactCollectible> artifactList = controller.list(CollectibleCategory.ARTIFACT)
                .stream()
                .filter(collectible -> collectible instanceof ArtifactCollectible)
                .map(collectible -> (ArtifactCollectible) collectible)
                .toList();

        int current = member.getTotalCollectibles(CollectibleCategory.ARTIFACT),
                total = artifactList.size();

        Collectible collectible = member.getActiveCollectible(CollectibleCategory.ARTIFACT);

        int percentage = Util.percentage(current, total);

        Collectible random = artifactList.get(Engine.getRandom().nextInt(artifactList.size()));

        return random.getIcon().name("§aArtefatos")
                .lore(
                        "§8%s/%s (%s)".formatted(current, total, percentage + "%"),
                        "",
                        "§7Divirta-se utilizando",
                        "§7os artefatos.",
                        "",
                        "§7Selecionado: §a" + (collectible != null ? collectible.getName() : "Nenhum"),
                        "",
                        "§eClique para ver mais.")
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new ArtifactMenu(getPlayer(), member, this).build();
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

        return Item.of(Material.NAME_TAG, "§aMensagens de entrada",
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
}
