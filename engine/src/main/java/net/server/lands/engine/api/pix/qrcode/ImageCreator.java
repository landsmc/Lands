package net.server.lands.engine.api.pix.qrcode;

import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;

import lombok.SneakyThrows;
import net.server.lands.engine.api.pix.market.MapApi;
import net.server.lands.engine.api.pix.objects.order.product.OrderProduct;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

public class ImageCreator {

    public static BufferedImage handleQrCode(String data) throws WriterException {
        BitMatrix matrix = new MultiFormatWriter()
                .encode(new String(data.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8), BarcodeFormat.QR_CODE, 128, 128);

        return MatrixToImageWriter.toBufferedImage(matrix);
    }

    public static void handleMap(Player player, BufferedImage image, OrderProduct product) {
        ItemStack itemStack = new ItemStack(Material.MAP, 1);

        MapMeta mapMeta = (MapMeta) itemStack.getItemMeta();

        MapView mapView = Bukkit.createMap(player.getWorld());

        mapView.setScale(MapView.Scale.CLOSEST);

        mapView.getRenderers().forEach(mapView::removeRenderer);

        mapView.addRenderer(new MapRenderer() {
            @Override
            public void render(MapView mapView, MapCanvas mapCanvas, Player player) {
                mapCanvas.drawImage(0, 0, image);
            }
        });

        itemStack.setDurability(getMapID(mapView));

        MapApi.update(mapMeta, player, product);

        itemStack.setItemMeta(mapMeta);

        player.setItemInHand(itemStack);
    }

    @SneakyThrows
    public static Class<?> getMapNMS(String name) {
        return Class.forName("org.bukkit.map." + name);
    }

    @SuppressWarnings("deprecation")
    public static short getMapID(MapView view) {
        try {
            return view.getId();
        } catch (NoSuchMethodError e) {
            try {
                Class<?> MapView = getMapNMS("MapView");
                Object mapID = MapView.getMethod("getId").invoke(view);
                return (short) mapID;
            } catch (Exception ex) {
                return 1;
            }
        }
    }
}