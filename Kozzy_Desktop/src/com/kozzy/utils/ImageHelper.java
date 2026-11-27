package com.kozzy.utils;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ImageHelper: Utilitas pemuatan, caching, preload async, dan validasi unggahan gambar.
 */
public class ImageHelper {
    public static final long MAX_UPLOAD_BYTES = 2L * 1024L * 1024L; // 2 MB
    private static final Map<String, ImageIcon> ICON_CACHE = new ConcurrentHashMap<>();

    public static File resolveFile(String path) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        String clean = path.replace('\\', '/').trim();
        int qIdx = clean.indexOf('?');
        if (qIdx > 0) {
            clean = clean.substring(0, qIdx);
        }

        File direct = new File(clean);
        if (direct.exists() && direct.isFile()) {
            return direct;
        }

        String fileName = clean.contains("/") ? clean.substring(clean.lastIndexOf('/') + 1) : clean;
        String[] candidates = {
                clean,
                "assets/" + fileName,
                "assets/kamar/" + fileName,
                "assets/uploads/bukti/" + fileName,
                "assets/uploads/keluhan/" + fileName
        };
        for (String candidate : candidates) {
            File f = new File(candidate);
            if (f.exists() && f.isFile()) {
                return f;
            }
        }
        return null;
    }

    public static BufferedImage loadBuffered(String path) {
        File file = resolveFile(path);
        if (file == null) return null;
        try {
            return ImageIO.read(file);
        } catch (Exception e) {
            return null;
        }
    }

    public static ImageIcon getScaledIcon(String path, int width, int height) {
        String key = (path != null ? path : "empty") + "_" + width + "x" + height;
        ImageIcon cached = ICON_CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        BufferedImage result = null;
        BufferedImage original = loadBuffered(path);
        if (original != null) {
            result = scaleCover(original, width, height);
        }

        if (result == null) {
            result = createPlaceholder(width, height, "Foto Tidak Tersedia");
        }

        ImageIcon icon = new ImageIcon(result);
        ICON_CACHE.put(key, icon);
        return icon;
    }

    /**
     * Memperkecil logo resolusi tinggi secara bertahap (progressive multi-step downscaling)
     * agar garis tipis logo tetap tajam dan tidak blur pada ukuran kecil (misal 30x30 atau 32x32).
     */
    public static ImageIcon getCrispLogoIcon(String path, int width, int height) {
        String key = "crisp_logo_" + (path != null ? path : "empty") + "_" + width + "x" + height;
        ImageIcon cached = ICON_CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        BufferedImage original = loadBuffered(path);
        if (original == null) {
            return getScaledIcon(path, width, height);
        }

        BufferedImage cropped = trimWhitespaceOrTransparent(original);
        int curW = cropped.getWidth();
        int curH = cropped.getHeight();
        BufferedImage current = cropped;

        // Progressive halving agar garis hitam tidak hilang atau pecah saat turun drastis
        while (curW > width * 2 || curH > height * 2) {
            int nextW = Math.max(width, curW / 2);
            int nextH = Math.max(height, curH / 2);
            if (nextW == curW && nextH == curH) break;

            BufferedImage step = new BufferedImage(nextW, nextH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = step.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.drawImage(current, 0, 0, nextW, nextH, null);
            g2.dispose();
            current = step;
            curW = nextW;
            curH = nextH;
        }

        double scale = Math.min((double) width / curW, (double) height / curH);
        int fitW = Math.max(1, (int) Math.round(curW * scale));
        int fitH = Math.max(1, (int) Math.round(curH * scale));

        Image scaled = current.getScaledInstance(fitW, fitH, Image.SCALE_AREA_AVERAGING);
        BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = canvas.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(scaled, (width - fitW) / 2, (height - fitH) / 2, null);
        g2.dispose();

        ImageIcon icon = new ImageIcon(canvas);
        ICON_CACHE.put(key, icon);
        return icon;
    }

    private static BufferedImage trimWhitespaceOrTransparent(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int alpha = (argb >>> 24) & 0xFF;
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;
                boolean isContent = alpha > 16 && (r < 245 || g < 245 || b < 245);
                if (isContent) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < minX || maxY < minY) {
            return src;
        }
        int pad = Math.max(4, Math.min(w, h) / 60);
        minX = Math.max(0, minX - pad);
        minY = Math.max(0, minY - pad);
        maxX = Math.min(w - 1, maxX + pad);
        maxY = Math.min(h - 1, maxY + pad);
        return src.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    public static ImageIcon getPreviewIcon(String path, int maxWidth, int maxHeight) {
        String key = "preview_" + (path != null ? path : "receipt") + "_" + maxWidth + "x" + maxHeight;
        ImageIcon cached = ICON_CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        BufferedImage result = null;
        BufferedImage original = loadBuffered(path);
        if (original != null) {
            result = scaleFit(original, maxWidth, maxHeight);
        }

        if (result == null) {
            result = createSimpleReceiptFallback(Math.min(maxWidth, 420), Math.min(maxHeight, 520), path);
        }

        ImageIcon icon = new ImageIcon(result);
        ICON_CACHE.put(key, icon);
        return icon;
    }

    /**
     * Mengembalikan gambar dalam ukuran dan piksel 100% asli tanpa scaling/perubahan.
     */
    public static ImageIcon getOriginalIcon(String path) {
        String key = "orig_" + (path != null ? path : "empty");
        ImageIcon cached = ICON_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        BufferedImage original = loadBuffered(path);
        if (original == null) {
            return getPreviewIcon(path, 420, 420);
        }
        ImageIcon icon = new ImageIcon(original);
        ICON_CACHE.put(key, icon);
        return icon;
    }

    /**
     * Mengisi cache thumbnail di latar belakang setelah aplikasi terbuka agar katalog 40 kamar tampil instan.
     */
    public static void preloadThumbnailsAsync(List<String> paths, int width, int height) {
        if (paths == null || paths.isEmpty()) return;
        Thread t = new Thread(() -> {
            for (String p : paths) {
                getScaledIcon(p, width, height);
            }
        }, "kozzy-thumb-preloader");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    /**
     * Memvalidasi berkas gambar (ada, <= 2 MB, dapat dibaca sebagai gambar). Mengembalikan pesan error atau null jika valid.
     */
    public static String validateUploadImage(String srcPath) {
        if (srcPath == null || srcPath.trim().isEmpty()) {
            return "Berkas gambar belum dipilih.";
        }
        File src = new File(srcPath.trim());
        if (!src.exists() || !src.isFile()) {
            return "Berkas gambar tidak ditemukan.";
        }
        if (src.length() <= 0) {
            return "Berkas gambar kosong.";
        }
        if (src.length() > MAX_UPLOAD_BYTES) {
            return "Ukuran gambar maksimal 2 MB.";
        }
        try {
            BufferedImage img = ImageIO.read(src);
            if (img == null || img.getWidth() < 1 || img.getHeight() < 1) {
                return "Berkas bukan gambar JPG, PNG, atau WEBP yang valid.";
            }
        } catch (Exception e) {
            return "Berkas gambar tidak dapat dibaca.";
        }
        return null;
    }

    /**
     * Memvalidasi gambar (maks 2 MB, bisa dibaca sebagai gambar) dan menyalinnya ke assets/uploads/<subfolder>/.
     * Mengembalikan array [relativePathOrNull, errorMessage].
     */
    public static String[] copyUploadedImage(String srcPath, String subfolder) {
        String err = validateUploadImage(srcPath);
        if (err != null) {
            return new String[]{null, err};
        }
        File src = new File(srcPath.trim());

        String lower = src.getName().toLowerCase();
        String ext = "jpg";
        if (lower.endsWith(".png")) ext = "png";
        else if (lower.endsWith(".jpeg")) ext = "jpeg";
        else if (lower.endsWith(".webp")) ext = "webp";

        File destDir = new File("assets/uploads/" + subfolder);
        if (!destDir.exists()) {
            destDir.mkdirs();
        }
        String fileName = subfolder + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12) + "." + ext;
        File dest = new File(destDir, fileName);
        try {
            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return new String[]{"assets/uploads/" + subfolder + "/" + fileName, ""};
        } catch (Exception e) {
            return new String[]{null, "Gagal menyalin gambar: " + e.getMessage()};
        }
    }

    private static BufferedImage scaleCover(BufferedImage src, int targetW, int targetH) {
        BufferedImage out = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        double scale = Math.max((double) targetW / src.getWidth(), (double) targetH / src.getHeight());
        int drawW = (int) Math.ceil(src.getWidth() * scale);
        int drawH = (int) Math.ceil(src.getHeight() * scale);
        int x = (targetW - drawW) / 2;
        int y = (targetH - drawH) / 2;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, targetW, targetH);
        g2.drawImage(src, x, y, drawW, drawH, null);
        g2.dispose();
        return out;
    }

    private static BufferedImage scaleFit(BufferedImage src, int maxW, int maxH) {
        if (src.getWidth() <= maxW && src.getHeight() <= maxH) {
            return src;
        }
        double scale = Math.min((double) maxW / src.getWidth(), (double) maxH / src.getHeight());
        int drawW = Math.max(1, (int) Math.round(src.getWidth() * scale));
        int drawH = Math.max(1, (int) Math.round(src.getHeight() * scale));

        Image scaled = src.getScaledInstance(drawW, drawH, Image.SCALE_AREA_AVERAGING);
        BufferedImage out = new BufferedImage(drawW, drawH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = out.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, drawW, drawH);
        g2.drawImage(scaled, 0, 0, null);
        g2.dispose();
        return out;
    }

    private static BufferedImage createPlaceholder(int w, int h, String label) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(new Color(0xEC, 0xE7, 0xDC));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(0x6B, 0x66, 0x5E));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, (w - fm.stringWidth(label)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
        return img;
    }

    private static BufferedImage createSimpleReceiptFallback(int w, int h, String filePath) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(0x1F, 0x5B, 0x41));
        g2.fillRect(0, 0, w, 64);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2.drawString("KOZZY KOS — BUKTI TRANSFER", 24, 39);

        g2.setColor(new Color(0x22, 0x1F, 0x19));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        String fileName = (filePath != null && !filePath.trim().isEmpty())
                ? new File(filePath).getName()
                : "bukti_transfer.jpg";
        g2.drawString("Berkas tercatat: " + fileName, 24, 110);
        g2.drawString("Status berkas : Terdaftar pada riwayat transaksi", 24, 138);
        g2.setColor(new Color(0x6B, 0x66, 0x5E));
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        g2.drawString("(Berkas gambar tidak ditemukan di folder penyimpanan lokal)", 24, 178);

        g2.setColor(new Color(0xD8, 0xD2, 0xC5));
        g2.drawRect(0, 0, w - 1, h - 1);
        g2.dispose();
        return img;
    }
}
