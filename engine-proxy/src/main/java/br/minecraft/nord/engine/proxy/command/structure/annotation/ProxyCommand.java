package br.minecraft.nord.engine.proxy.command.structure.annotation;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.command.annotation.Command;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.profile.metadata.group.type.GroupType;
import br.minecraft.nord.engine.proxy.command.structure.ProxyCommandContext;
import br.minecraft.nord.engine.proxy.command.structure.ProxyCommandHandler;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class ProxyCommand extends net.md_5.bungee.api.plugin.Command {

    public ProxyCommand(String name) {
        super(name);
    }

    protected void handle(CommandSender sender, String[] args, String label) {
        Map<String, Map.Entry<Method, Object>> cache = ProxyCommandHandler.getCommandCache();

        for (int i = args.length; i >= 0; i--) {
            StringBuilder builder = new StringBuilder();

            builder.append(label.toLowerCase());

            for (int x = 0; x < i; x++) {
                builder.append(".").append(args[x].toLowerCase());
            }

            String commandLabel = builder.toString();

            if (cache.containsKey(commandLabel)) {
                Map.Entry<Method, Object> entry = cache.get(commandLabel);

                Command command = entry.getKey().getAnnotation(Command.class);

                boolean isPlayer = sender instanceof ProxiedPlayer;

                // Executando verificações do comando
                if (isPlayer) {
                    Profile profile = Engine.getProfileController().of(sender.getName());

                    // Comando somente para staffers
                    if (command.onlyStaffer() && !profile.isStaffer()) {
                        profile.send(Constant.WITHOUT_COMMAND_PERMISSION_MESSAGE);
                        return;
                    }

                    // Permissão não é vázia, verificar se ele possui a permissão ou o rank pelo menos
                    if (!command.permission().isEmpty() && !(profile.hasPermission(command.permission()) || profile.hasGroup(command.group()))) {
                        profile.send(Constant.WITHOUT_COMMAND_PERMISSION_MESSAGE);
                        return;
                    }

                    // Verificar se não é DEFAULT o grupo, e se ele não tem o grupo necessário
                    if (!command.group().equals(GroupType.DEFAULT) && !profile.hasGroup(command.group())) {
                        profile.send(Constant.WITHOUT_COMMAND_PERMISSION_MESSAGE);
                        return;
                    }

                } else {
                    if (command.onlyPlayer()) {
                        sender.sendMessage(TextComponent.fromLegacyText(Constant.ONLY_PLAYERS_EXECUTE_MESSAGE));
                        return;
                    }
                }

                String realLabel = label.replace(".", " ");

                int subCommandCount = commandLabel.split("\\.").length - 1;

                if (command.runAsync())
                    CompletableFuture.runAsync(() -> register(entry, sender, args, realLabel, subCommandCount));
                else
                    register(entry, sender, args, realLabel, subCommandCount);
            }
        }
    }

    protected void register(Map.Entry<Method, Object> mapEntry, CommandSender sender, String[] args, String label, int subCommandCount) {
        try {
            mapEntry.getKey().invoke(mapEntry.getValue(), new ProxyCommandContext(sender, args, label, subCommandCount));
        } catch (Exception e) {
            Engine.getLogger().log(Level.WARNING, "[Command] Não foi possível registrar o comando " + getName(), e);
        }
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        handle(sender, args, getName());
    }
}
