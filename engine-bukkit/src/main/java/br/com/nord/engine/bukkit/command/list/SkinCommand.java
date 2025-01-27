package br.com.nord.engine.bukkit.command.list;

import br.com.nord.engine.bukkit.command.structure.BukkitCommandContext;
import br.com.nord.engine.command.CommandInheritor;
import br.com.nord.engine.command.annotation.Command;
import br.com.nord.engine.profile.Profile;

public class SkinCommand implements CommandInheritor {

    @Command(name = "skin", runAsync = true)
    public void skin(BukkitCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {

        }
    }
}
