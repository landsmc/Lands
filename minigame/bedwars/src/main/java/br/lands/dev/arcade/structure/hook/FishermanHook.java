package br.lands.dev.arcade.structure.hook;

import lombok.Getter;
import net.minecraft.server.v1_8_R3.EntityFishingHook;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntitySnowball;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityDestroy;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftSnowball;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;

public class FishermanHook extends EntityFishingHook {

    public int a;
    public EntityHuman owner;
    public Entity hooked;
    public boolean lastControllerDead;
    @Getter
    public boolean isHooked;
    private Snowball sb;
    private EntitySnowball controller;

    public FishermanHook(org.bukkit.World world, EntityHuman entityhuman) {
        super(((CraftWorld) world).getHandle(), entityhuman);
        this.owner = entityhuman;
    }

    @Override
    public void t_() {
        super.t_();  // Atualiza física, movimentação, flags (onGround, dead etc)

        this.lastControllerDead = this.controller.dead;

        for (Entity entity : this.controller.world.getWorld().getEntities()) {
            if (!(entity instanceof Player))
                continue;
            if (entity.getEntityId() == getBukkitEntity().getEntityId())
                continue;
            if (entity.getEntityId() == this.owner.getBukkitEntity().getEntityId())
                continue;
            if (entity.getEntityId() == this.controller.getBukkitEntity().getEntityId())
                continue;
            if (entity.getLocation().distance(this.controller.getBukkitEntity().getLocation()) > 2.0D)
                continue;

            this.controller.die();
            this.hooked = entity;
            this.isHooked = true;
            this.locX = entity.getLocation().getX();
            this.locY = entity.getLocation().getY();
            this.locZ = entity.getLocation().getZ();
            this.motX = 0.0D;
            this.motY = 0.04D;
            this.motZ = 0.0D;
        }
        try {
            this.locX = this.hooked.getLocation().getX();
            this.locY = this.hooked.getLocation().getY();
            this.locZ = this.hooked.getLocation().getZ();
            this.motX = 0.0D;
            this.motY = 0.04D;
            this.motZ = 0.0D;
            this.isHooked = true;
        } catch (Exception e) {
            if (this.controller.dead) {
                this.isHooked = true;
            }
            this.locX = this.controller.locX;
            this.locY = this.controller.locY;
            this.locZ = this.controller.locZ;
        }
    }

    public void die() {
    }

    public void remove() {
        super.die();
    }

    public boolean shouldRemove() {
        return this.dead || this.onGround;
    }

    public void spawn(Location location) {
        this.sb = (Snowball) this.owner.getBukkitEntity().launchProjectile(Snowball.class);
        this.controller = ((CraftSnowball) this.sb).getHandle();
        PacketPlayOutEntityDestroy packet = new PacketPlayOutEntityDestroy(this.controller.getId());

        Bukkit.getOnlinePlayers().forEach(p -> ((CraftPlayer) p).getHandle().playerConnection.sendPacket(packet));

        ((CraftWorld) location.getWorld()).getHandle().addEntity(this);
    }

    public void setHookedEntity(Entity damaged) {
        this.hooked = damaged;
    }
}