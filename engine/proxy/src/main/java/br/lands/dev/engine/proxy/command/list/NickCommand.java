package br.lands.dev.engine.proxy.command.list;

import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.http.minecraft.MinecraftAccountService;
import br.lands.dev.engine.http.minecraft.objects.MinecraftStatus;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.nick.AccountNickChangeMessage;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import br.lands.dev.engine.server.Server;
import br.lands.dev.engine.util.list.Validator;
import br.lands.dev.engine.util.list.cooldown.CooldownType;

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

    @Command(name = "nick", aliases = {"fake"}, group = GroupType.APEX, runAsync = true)
    public void nick(ProxyCommandContext context) {
        Account account = context.getAccount();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        Server server = account.getServer();

        if (args.length == 0) {
            account.send("§cUso do " + label + ":",
                    "§c* " + label + " (nome)",
                    "§c* " + label + " random",
                    "§c* " + label + " reset");

            if (account.isStaffer())
                account.send("§c* " + label + " list");

            return;
        }

        String name = args[0];

        /* Ver a lista de nomes */
        if (account.isStaffer() && name.equalsIgnoreCase("list")) {
            List<Account> fakeList = Engine.getAccountController().list(Account::isUsingFake);

            if (fakeList.isEmpty()) {
                account.send("§cNão há jogadores com nomes falsos.");
                return;
            }

            TextComponent builder = new TextComponent("§aLista de fakes: ");

            int index = 1;
            boolean end = false;
            for (Account faker : fakeList) {
                if (index >= fakeList.size()) end = true;

                TextComponent component = new TextComponent("§f" + faker.getNickname());

                component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText("§7" + faker.getName())));

                builder.addExtra(component);
                builder.addExtra("§r" + (end ? "." : ", "));

                index++;
            }

            account.send(builder);
            return;
        }

        /* Restaurar para o nick original */
        if (name.equalsIgnoreCase("#") || name.equalsIgnoreCase("reset")) {
            if (!account.isUsingFake()) {
                account.send("§cVocê não está usando fake.");
                return;
            }

            account.setFake("");

            new AccountNickChangeMessage(account, account.getNickname(), server).submit();
            return;
        }

        if (account.hasCooldown(CooldownType.NICK_CHANGE)) {
            account.send("§cAguarde " + account.getCooldownTime(CooldownType.NICK_CHANGE) + " para trocar de nick novamente.");
            return;
        }

        /* Nome Aleatório */
        if (name.equalsIgnoreCase("random")) {
            do name = RANDOM_NAMES.get(Engine.getRandom().nextInt(RANDOM_NAMES.size()));

            while (isNotValidName(name));
        }

        if (isNotValidName(name)) {
            account.send("§cO nick informado é inválido.");
            return;
        }

        account.setFake(name);

        account.setCooldown(CooldownType.NICK_CHANGE, TimeUnit.MINUTES.toMillis(1));

        new AccountNickChangeMessage(account, name, server).submit();
    }

    protected boolean isNotValidName(String name) {
        return !Validator.isNickname(name)
                || MinecraftAccountService.getMinecraftStatus(name) == MinecraftStatus.ORIGINAL
                || Engine.getAccountController().contains(profile -> profile.getNickname().equalsIgnoreCase(name));
    }
}
