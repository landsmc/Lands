package net.server.lands.engine.api.store.renderer;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import net.server.lands.engine.Engine;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;

public class QRImage {

    public static BufferedImage generate(String url) {
        try {
            int size = 128; // 128x128

            QRCodeWriter writer = new QRCodeWriter();

            Map<EncodeHintType, Object> hintTypes = new EnumMap<>(EncodeHintType.class);

            hintTypes.put(EncodeHintType.CHARACTER_SET, "UTF-8");

            BitMatrix matrix = writer.encode(url, BarcodeFormat.QR_CODE, size, size, hintTypes);

            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);

            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    image.setRGB(x, y, matrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                }
            }

            BufferedImage logo = ImageIO.read(Objects.requireNonNull(QRImage.class.getResourceAsStream("/logo.png")));

            int logoSize = size / 4;

            logo = resize(logo, logoSize, logoSize);

            Graphics2D graphics2D = image.createGraphics();

            int x = (size - logoSize) / 2, y = (size - logoSize) / 2;

            graphics2D.drawImage(logo, x, y, null);
            graphics2D.dispose();

            return image;
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao gerar imagem de QR Code: " + url, e);
            return null;
        }
    }

    public static String serialize(String url) {
        try {
            BufferedImage image = generate(url);
            if (image == null) return null;

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(image, "png", output);

            byte[] imageBytes = output.toByteArray();
            return Base64.getEncoder().encodeToString(imageBytes);
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao serializar imagem de QR Code: " + url, e);
            return null;
        }
    }

    public static BufferedImage deserialize(String base64) {
        try {
            byte[] imageBytes = Base64.getDecoder().decode(base64);

            ByteArrayInputStream input = new ByteArrayInputStream(imageBytes);
            return ImageIO.read(input);
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao desserializar imagem de QR Code", e);
            return null;
        }
    }

    private static BufferedImage resize(BufferedImage image, int width, int height) {
        Image resized = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        Graphics2D graphics2D = result.createGraphics();

        graphics2D.drawImage(resized, 0, 0, null);
        graphics2D.dispose();

        return result;
    }
}
