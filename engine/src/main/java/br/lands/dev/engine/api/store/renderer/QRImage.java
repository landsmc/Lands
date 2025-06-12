package br.lands.dev.engine.api.store.renderer;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import br.lands.dev.engine.Engine;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class QRImage {

    private static final QRCodeWriter WRITER = new QRCodeWriter();
    private static final Map<EncodeHintType, Object> HINT_TYPES = new EnumMap<>(EncodeHintType.class);
    private static final Map<String, String> QR_CACHE = new ConcurrentHashMap<>();

    private static volatile BufferedImage cachedLogo = null;
    private static final Object LOGO_LOCK = new Object();

    static {
        HINT_TYPES.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        HINT_TYPES.put(EncodeHintType.MARGIN, 1);
    }

    public static BufferedImage generate(String url) {
        try {
            final int size = 128;

            BitMatrix matrix = WRITER.encode(url, BarcodeFormat.QR_CODE, size, size, HINT_TYPES);

            BufferedImage image = createQRImage(matrix, size);

            BufferedImage logo = getCachedLogo(size);
            if (logo != null) {
                addLogoToImage(image, logo, size);
            }

            return image;
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao gerar imagem de QR Code: " + url, e);
            return null;
        }
    }

    public static String serialize(String url) {
        String cached = QR_CACHE.get(url);
        if (cached != null) {
            return cached;
        }

        try {
            BufferedImage image = generate(url);
            if (image == null) return null;

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(image, "png", output);

            byte[] imageBytes = output.toByteArray();
            String base64 = Base64.getEncoder().encodeToString(imageBytes);

            if (QR_CACHE.size() < 100) {
                QR_CACHE.put(url, base64);
            }

            return base64;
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

    private static BufferedImage createQRImage(BitMatrix matrix, int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);

        int[] pixels = new int[size * size];
        int index = 0;

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                pixels[index++] = matrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB();
            }
        }

        image.setRGB(0, 0, size, size, pixels, 0, size);
        return image;
    }

    private static BufferedImage getCachedLogo(int qrSize) {
        if (cachedLogo == null) {
            synchronized (LOGO_LOCK) {
                if (cachedLogo == null) {
                    try (InputStream logoStream = QRImage.class.getResourceAsStream("/logo.png")) {
                        if (logoStream != null) {
                            BufferedImage originalLogo = ImageIO.read(logoStream);
                            int logoSize = qrSize / 4;
                            cachedLogo = resizeOptimized(originalLogo, logoSize, logoSize);
                        }
                    } catch (IOException e) {
                        Engine.getLogger().log(Level.WARNING, "Erro ao carregar logo", e);
                    }
                }
            }
        }
        return cachedLogo;
    }

    private static void addLogoToImage(BufferedImage image, BufferedImage logo, int size) {
        Graphics2D g2d = image.createGraphics();

        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);

        int logoSize = size / 4;
        int x = (size - logoSize) / 2;
        int y = (size - logoSize) / 2;

        g2d.drawImage(logo, x, y, null);
        g2d.dispose();
    }

    private static BufferedImage resizeOptimized(BufferedImage original, int width, int height) {
        int imageType = original.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;

        BufferedImage resized = new BufferedImage(width, height, imageType);

        Graphics2D g2d = resized.createGraphics();

        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        g2d.drawImage(original, 0, 0, width, height, null);
        g2d.dispose();

        return resized;
    }

    public static void clearCache() {
        QR_CACHE.clear();
        synchronized (LOGO_LOCK) {
            cachedLogo = null;
        }
    }
}