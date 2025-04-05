package net.server.lands.engine.proxy.command.list;

import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.http.minecraft.MinecraftAccountService;
import net.server.lands.engine.http.minecraft.objects.MinecraftStatus;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.nick.ProfileNickChangeMessage;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.util.list.Validator;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class NickCommand implements CommandInheritor {

    private static final List<String> RANDOM_NAMES = List.of(
            "JoaoZika_47", "Brav0Tezão", "XablauPikao21", "ZezinDaQuebra", "CachorroLokoZ",
            "FogueteDoido12", "MlkDoSertao87", "ZicaDoBagui21", "TropaSombraZZ", "CoringaBRv",
            "JorginTopZera", "RatoLocoBR", "MlkDoBonde77", "SombraTigre21", "VagabundoDoMorro",
            "Lendario_15", "MacacoAtomic", "AzulaoBR_v2", "VyytorZK", "FuraOlho99",
            "CapitaoM4to", "FuscaoPreto_77", "FantasmaRoxo", "BrisaSincera", "PegasusBR99",
            "TigreNegroZX", "TonhaoDoRole", "VerdaoDoMorumbi", "PanteraBrava44", "GaludoDaRoça",
            "FuracaoBR_01", "LeoDoValeXX", "Skullzinho123", "JucaTatu_vip", "PirataRoxo",
            "BRNinja_42", "ZePorrada_", "TigreManco88", "UrubuNervoso", "RaposaVeloz_",
            "JacareDoPantano", "CaveiraDoMorrao", "BrasilBala_", "PatraoMalucoX", "AranhaFumante",
            "DragaoZord_v2", "TropinhaMonstro", "CabraMacho_", "Pantheraz_", "GoianoBruto_7",
            "LampiaoCraft", "ReizinhoDoPVP", "ManoBala77", "DoenteDoPVP", "NinjaFumegante",
            "BoladoNoBaile", "TiozãoDaGlock", "ZangadoCraft", "DoidoDoRoleBR", "CarretaFuriosa",
            "ChamaNaCal_22", "BichoSolto_", "SerroteMaluco", "PomboVoadorX", "TigrinhoDoSerol",
            "CanelaFinaX", "GadoCraft", "CacetadaoBR", "RatinhoPistola", "VassouraVoadora"
    );

    @Command(name = "nick", aliases = {"fake"}, group = GroupType.PRO, runAsync = true)
    public void nick(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        Server server = profile.getServer();

        if (args.length == 0) {
            profile.send("§cUso do " + label + ":",
                    "§c* " + label + " (nome)",
                    "§c* " + label + " random",
                    "§c* " + label + " reset");

            if (profile.isStaffer())
                profile.send("§c* " + label + " list");

            return;
        }

        String name = args[0];

        /* Ver a lista de nomes */
        if (profile.isStaffer() && name.equalsIgnoreCase("list")) {
            List<Profile> fakeList = Engine.getProfileController().list(Profile::isUsingFake);

            if (fakeList.isEmpty()) {
                profile.send("§cNão há jogadores com nomes falsos.");
                return;
            }

            TextComponent builder = new TextComponent("§aLista de fakes: ");

            int index = 1;
            boolean end = false;
            for (Profile faker : fakeList) {
                if (index >= fakeList.size()) end = true;

                TextComponent component = new TextComponent("§f" + faker.getNickname());

                component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText("§7" + faker.getName())));

                builder.addExtra(component);
                builder.addExtra("§r" + (end ? "." : ", "));

                index++;
            }

            profile.send(builder);
            return;
        }

        if (profile.hasCooldown(Constant.NICK_CHANGE_COOLDOWN_KEY)) {
            profile.send("§cAguarde " + profile.getCooldownTime(Constant.NICK_CHANGE_COOLDOWN_KEY) + " para trocar de nick novamente.");
            return;
        }

        /* Restaurar para o nick original */
        if (name.equalsIgnoreCase("#") || name.equalsIgnoreCase("reset")) {
            if (!profile.isUsingFake()) {
                profile.send("§cVocê não está usando fake.");
                return;
            }

            profile.setFake("");

            new ProfileNickChangeMessage(profile, profile.getNickname(), server).submit();
            return;
        }

        /* Nome Aleatório */
        if (name.equalsIgnoreCase("random")) {
            do name = RANDOM_NAMES.get(Engine.getRandom().nextInt(RANDOM_NAMES.size()));

            while (isNotValidName(name));
        }

        if (isNotValidName(name)) {
            profile.send("§cO nick informado é inválido.");
            return;
        }

        profile.setCooldown(Constant.NICK_CHANGE_COOLDOWN_KEY, TimeUnit.MINUTES.toMillis(1));
        profile.setFake(name);

        new ProfileNickChangeMessage(profile, name, server).submit();
    }

    protected boolean isNotValidName(String name) {
        return !Validator.isNickname(name)
                || MinecraftAccountService.getMinecraftStatus(name) == MinecraftStatus.ORIGINAL
                || Engine.getProfileController().contains(profile -> profile.getNickname().equalsIgnoreCase(name));
    }
}
