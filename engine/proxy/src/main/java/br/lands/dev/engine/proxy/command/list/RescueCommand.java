package br.lands.dev.engine.proxy.command.list;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.rescue.Rescue;
import br.lands.dev.engine.api.rescue.type.RescueType;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.CommandSender;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import br.lands.dev.engine.util.list.TimeUtil;

public class RescueCommand implements CommandInheritor {

    @Command(
            name = "resgatar",
            aliases = {"rescue"},
            onlyPlayer = false,
            runAsync = true
    )
    public void rescue(ProxyCommandContext context) {

        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        boolean isPlayer = sender.isPlayer();

        Account account = isPlayer ? context.getAccount() : null;

        boolean hasAccess = !isPlayer || account.hasGroup(GroupType.MOD_PLUS);

        String label = "/" + context.getLabel();

        if (args.length == 0) {

            if (isPlayer)
                sender.send("§cUso: " + label + " <código>");

            if (hasAccess)
                sender.send("§c* " + label + " gerar <rank/tag/medal/clantag>");

            return;
        }

        if (args[0].equalsIgnoreCase("gerar") && hasAccess) {

            if (args.length <= 2) {
                sender.send("§cUso: " + label + " gerar <rank/tag/medal/clantag> <tipo> (tempo)");
                return;
            }

            RescueType type = RescueType.find(args[1]);

            if (type == null) {
                sender.send("§cO tipo de recompensa informado não foi encontrado.");
                return;
            }

            String value = args[2];

            if (!type.validate(value)) {
                sender.send("§cA recompensa informada é inválida, tente novamente.");
                return;
            }

            String expiresAt = "-1L";

            if (args.length > 3)
                expiresAt = args[3];

            Rescue rescue = new Rescue(
                    sender.getId(),
                    type,
                    value,
                    expiresAt
            );

            Engine.getRescueData().save(rescue);

            sender.send("§aA recompensa de " + type.getName() + " foi gerada com sucesso.",
                    "§aCódigo: §e" + rescue.getId());

        } else {

            if (!isPlayer) {
                sender.send("§cVocê não pode resgatar recompensas.");
                return;
            }

            String code = args[0];

            Rescue rescue = Engine.getRescueData().of(code);

            if (rescue == null) {
                sender.send("§cO código informado não existe ou já foi usado.");
                return;
            }

            rescue.validate(account);

            log(account.getName() + " resgatou uma recompensa de " + rescue.getType().getName() + " criado por " + rescue.getAuthorName());
        }
    }
}
