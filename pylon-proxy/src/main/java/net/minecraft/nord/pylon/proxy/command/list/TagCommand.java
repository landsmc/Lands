package net.minecraft.nord.pylon.proxy.command.list;

import net.minecraft.nord.pylon.command.CommandInheritor;
import net.minecraft.nord.pylon.command.annotation.Command;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.proxy.command.structure.ProxyCommandContext;

public class TagCommand implements CommandInheritor {

    @Command(name = "tag")
    public void tag(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

    }
}
