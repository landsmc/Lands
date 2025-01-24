package br.minecraft.nord.engine.proxy.command.structure.annotation;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.TabCompleteEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.command.annotation.Completer;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.profile.metadata.group.type.GroupType;
import br.minecraft.nord.engine.proxy.command.structure.ProxyCommandContext;
import br.minecraft.nord.engine.proxy.command.structure.ProxyCommandHandler;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public class ProxyCompleter implements Listener {

    @EventHandler
    public void onTabCommandComplete(TabCompleteEvent event) {
        if (!(event.getSender() instanceof ProxiedPlayer)) return;

        ProxiedPlayer player = (ProxiedPlayer) event.getSender();

        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        if (profile == null) return;

        String[] split = event.getCursor().replaceAll("\\s+", "").split(" ");

        if (split.length == 0) return;

        String[] args = new String[split.length - 1];

        System.arraycopy(split, 1, args, 0, split.length - 1);

        String label = split[0].substring(1);

        Map<String, Map.Entry<Method, Object>> cache = ProxyCommandHandler.getCompleterCache();

        for (int i = args.length; i >= 0; i--) {
            StringBuilder buffer = new StringBuilder();

            buffer.append(label.toLowerCase());

            for (int x = 0; x < i; x++) {
                buffer.append(".").append(args[x].toLowerCase());
            }

            String commandLabel = buffer.toString();

            if (cache.containsKey(commandLabel)) {
                Map.Entry<Method, Object> entry = cache.get(commandLabel);

                Completer completer = entry.getKey().getAnnotation(Completer.class);

                if (completer == null) {
                    Engine.getLogger().severe("[Command] Não foi possível encontrar o Completer \"" + commandLabel + "\".");
                    return;
                }

                if (!completer.permission().isEmpty()) {
                    if (!profile.hasPermission(completer.permission()) && !profile.hasGroup(completer.group()))
                        return;

                } else if (!completer.group().equals(GroupType.DEFAULT)) {
                    if (!profile.hasGroup(completer.group()))
                        return;
                }

                try {
                    event.getSuggestions().clear();

                    Object result = entry.getKey().invoke(entry.getValue(),
                            new ProxyCommandContext(player, args, label, commandLabel.split("\\.").length - 1));

                    if (result instanceof List) {
                        @SuppressWarnings("unchecked") // Suprime o aviso de casting
                        List<String> completions = (List<String>) result;

                        event.getSuggestions().addAll(completions);
                    } else {
                        Engine.getLogger().warning("[Command] O método Completer de " + commandLabel + " não retornou um List<String>.");
                    }

                } catch (Exception e) {
                    Engine.getLogger().log(Level.WARNING, "[Command] Erro ao implementar Completer de " + commandLabel, e);
                }
            }
        }
    }
}
