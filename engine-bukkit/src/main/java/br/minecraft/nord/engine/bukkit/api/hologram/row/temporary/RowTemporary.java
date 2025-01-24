package br.minecraft.nord.engine.bukkit.api.hologram.row.temporary;

import lombok.Getter;
import br.minecraft.nord.engine.bukkit.api.hologram.Hologram;
import br.minecraft.nord.engine.bukkit.api.hologram.row.HologramRow;
import org.bukkit.Location;


@Getter
public class RowTemporary extends HologramRow {

    private final String preview;

    public RowTemporary(Hologram hologram, Location location, String preview) {
        super(hologram, location, preview);

        this.preview = preview;
    }
}
