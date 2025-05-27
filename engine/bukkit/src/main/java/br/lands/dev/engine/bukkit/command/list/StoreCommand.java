package br.lands.dev.engine.bukkit.command.list;

import br.lands.dev.engine.api.store.payment.objects.category.PaymentCategory;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.bukkit.menu.store.StoreMenu;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;

public class StoreCommand implements CommandInheritor {

    @Command(name = "store", aliases = {"manoel", "seumanoel", "loja"})
    public void store(BukkitCommandContext context) {
        new StoreMenu(context.getPlayer(), PaymentCategory.normal()).build();
    }
}
