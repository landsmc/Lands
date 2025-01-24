package br.minecraft.nord.engine.bukkit.api.npc.type.client;

import com.mojang.authlib.properties.Property;
import lombok.Getter;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.bukkit.api.npc.Npc;
import org.bukkit.Location;
import org.bukkit.entity.Player;

@Getter
public class NpcClient extends Npc {

    private final Player receiver;

    public NpcClient(Player receiver, Location location) {
        this(receiver, location, null);
    }

    public NpcClient(Player receiver, Location location, Property textures) {
        super(location);

        this.receiver = receiver;

        if (textures != null)
            updateTexture(textures);
    }

    @Override
    public void display() {
        super.display();

        Engine.getService().runTask(() -> spawnTo(receiver), 2L);
    }

    @Override
    public void destroy() {
        super.destroy();

        despawnTo(receiver);
    }

    public void respawn() {
        despawnTo(receiver);
        spawnTo(receiver);
    }
}
