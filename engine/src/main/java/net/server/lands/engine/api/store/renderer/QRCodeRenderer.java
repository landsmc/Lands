package net.server.lands.engine.api.store.renderer;

import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapPalette;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.logging.Level;

@RequiredArgsConstructor
public class QRCodeRenderer extends MapRenderer {

    private final BufferedImage qrCodeImage;

    public QRCodeRenderer(String url) {
        this(QRImage.generate(url));
    }

    @Override
    public void render(MapView view, MapCanvas canvas, Player player) {
        int size = 128; // 128x128

        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                int rgb = qrCodeImage.getRGB(x, y);

                Color color = new Color(rgb, true);
                byte mapColorId = MapPalette.matchColor(color.getRed(), color.getGreen(), color.getBlue());

                canvas.setPixel(x, y, mapColorId);
            }
        }
    }

    private static ItemStack handleQRCodeMapTo(Player player, MapRenderer renderer) {
        System.setProperty("java.awt.headless", "true");

        try {
            ItemStack item = new ItemStack(Material.MAP);

            MapMeta meta = (MapMeta) item.getItemMeta();

            MapView view = Bukkit.createMap(player.getWorld());

            view.getRenderers().forEach(view::removeRenderer);
            view.addRenderer(renderer);

            view.setScale(MapView.Scale.FARTHEST);

            meta.setDisplayName("§aPagar via QR Code");
            meta.addItemFlags(ItemFlag.values());
            meta.setLore(Arrays.asList(
                    "§7Posicione o seu celular",
                    "§7no QR Code."
            ));

            item.setDurability(view.getId());
            item.setItemMeta(meta);

            return item;
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao renderizar mapa de QR Code para " + player.getName() + "!", e);
            return null;
        }
    }

    public static ItemStack handleQRCodeMapTo(Player player, String url) {
        return handleQRCodeMapTo(player, new QRCodeRenderer(url));
    }

    public static ItemStack handleQRCodeMapTo(Player player, BufferedImage image) {
        return handleQRCodeMapTo(player, new QRCodeRenderer(image));
    }
}
