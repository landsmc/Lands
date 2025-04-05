package net.server.lands.engine.bukkit.command.list;

import net.server.lands.engine.api.store.payment.objects.category.PaymentCategory;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.menu.store.StoreMenu;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;

public class StoreCommand implements CommandInheritor {

    @Command(name = "store", aliases = {"manoel", "seumanoel", "loja"})
    public void store(BukkitCommandContext context) {
        new StoreMenu(context.getPlayer(), PaymentCategory.normal()).build();
    }
}
