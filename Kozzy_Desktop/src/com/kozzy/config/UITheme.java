package com.kozzy.config;

import com.kozzy.utils.ImageHelper;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

/**
 * UITheme: Palet warna, font, konfigurasi FlatLaf, dan factory komponen Swing standar
 * selaras dengan CSS Kozzy Web (--kertas, --kartu, --tinta, --hijau, --tera, --kuning).
 */
public class UITheme {
    public static final Color BG_MAIN        = new Color(0xF4, 0xEF, 0xE4); // --kertas
    public static final Color BG_CARD        = Color.WHITE;
    public static final Color BG_KARTU       = new Color(0xFB, 0xF8, 0xF0); // --kartu
    public static final Color SIDEBAR_BG     = new Color(0x1C, 0x26, 0x21);
    public static final Color SIDEBAR_ACTIVE = new Color(0x23, 0x47, 0x37);
    public static final Color PRIMARY        = new Color(0x1F, 0x5B, 0x41); // --hijau
    public static final Color PRIMARY_DARK   = new Color(0x15, 0x40, 0x2F); // --hijau-tua
    public static final Color ACCENT         = new Color(0xE2, 0x59, 0x2C); // --tera
    public static final Color WARNING        = new Color(0x8A, 0x5A, 0x0B); // --kuning
    public static final Color DANGER         = new Color(0xC6, 0x36, 0x24);
    public static final Color TEXT_DARK      = new Color(0x22, 0x1F, 0x19); // --tinta
    public static final Color TEXT_MUTED     = new Color(0x6B, 0x66, 0x5E);
    public static final Color BORDER         = new Color(0xD8, 0xD2, 0xC5);

    public static final Font FONT_HEADER    = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_TITLE     = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BADGE     = new Font("Segoe UI", Font.BOLD, 11);

    private static final NumberFormat RUPIAH_FORMAT = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));
    private static final String[] BULAN_ID = {"", "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"};

    public static void setupFlatLaf() {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("Panel.background", BG_MAIN);
            UIManager.put("Table.background", BG_CARD);
            UIManager.put("Table.selectionBackground", new Color(0xDC, 0xED, 0xE1));
            UIManager.put("Table.selectionForeground", TEXT_DARK);
            UIManager.put("Table.rowHeight", 32);
            UIManager.put("TableHeader.background", BG_KARTU);
            UIManager.put("TableHeader.font", FONT_BODY_BOLD);
        } catch (Throwable t) {
            System.err.println("FlatLaf gagal dimuat: " + t.getMessage());
        }
    }

    public static String formatRupiah(long nominal) {
        return "Rp " + RUPIAH_FORMAT.format(nominal);
    }

    public static String formatTanggal(java.util.Date date) {
        if (date == null) return "—";
        LocalDate ld = (date instanceof java.sql.Date)
                ? ((java.sql.Date) date).toLocalDate()
                : new java.sql.Timestamp(date.getTime()).toLocalDateTime().toLocalDate();
        return ld.getDayOfMonth() + " " + BULAN_ID[ld.getMonthValue()] + " " + ld.getYear();
    }

    public static String formatTanggal(String isoDate) {
        if (isoDate == null || isoDate.trim().isEmpty()) return "—";
        try {
            String part = isoDate.trim().length() >= 10 ? isoDate.trim().substring(0, 10) : isoDate.trim();
            LocalDate ld = LocalDate.parse(part);
            return ld.getDayOfMonth() + " " + BULAN_ID[ld.getMonthValue()] + " " + ld.getYear();
        } catch (Exception e) {
            return isoDate;
        }
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createTeraButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(BG_CARD);
        btn.setForeground(TEXT_DARK);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JPanel createCardPanel() {
        return createCardPanel(16);
    }

    public static JPanel createCardPanel(int padding) {
        JPanel panel = new JPanel();
        panel.setBackground(BG_CARD);
        Border border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding)
        );
        panel.setBorder(border);
        return panel;
    }

    public static JLabel createStatusBadge(String status) {
        String s = (status == null) ? "-" : status.trim().toLowerCase();
        String labelText = s.toUpperCase();
        Color bg = new Color(0xEA, 0xE5, 0xD9);
        Color fg = TEXT_MUTED;

        switch (s) {
            case "tersedia":
            case "approved":
            case "disetujui":
            case "aktif":
            case "selesai":
                bg = new Color(0xDC, 0xED, 0xE1);
                fg = PRIMARY;
                break;
            case "terisi":
            case "rejected":
            case "ditolak":
            case "baru":
                bg = new Color(0xFB, 0xE5, 0xDF);
                fg = DANGER;
                break;
            case "pemeliharaan":
            case "perbaikan":
            case "pending":
            case "menunggu":
            case "menunggu verifikasi":
            case "diproses":
                labelText = "pemeliharaan".equals(s) ? "PERBAIKAN" : s.toUpperCase();
                bg = new Color(0xFE, 0xF3, 0xD6);
                fg = WARNING;
                break;
            case "cancelled":
            case "dibatalkan":
                labelText = "DIBATALKAN";
                break;
            case "expired":
            case "kedaluwarsa":
                labelText = "KEDALUWARSA";
                break;
            case "putri":
                bg = new Color(0xFB, 0xE5, 0xDF);
                fg = ACCENT;
                break;
            case "putra":
                bg = new Color(0xE3, 0xF0, 0xE8);
                fg = PRIMARY;
                break;
            case "vip":
                bg = new Color(0x22, 0x1F, 0x19);
                fg = Color.WHITE;
                break;
            case "deluxe":
                bg = new Color(0xFB, 0xE5, 0xDF);
                fg = ACCENT;
                break;
            case "standar":
                bg = new Color(0xDC, 0xED, 0xE1);
                fg = PRIMARY;
                break;
            case "ekonomi":
                bg = new Color(0xE8, 0xE3, 0xD7);
                fg = TEXT_DARK;
                break;
            default:
                break;
        }

        JLabel badge = new JLabel(labelText);
        badge.setFont(FONT_BADGE);
        badge.setOpaque(true);
        badge.setBackground(bg);
        badge.setForeground(fg);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return badge;
    }

    public static void showImagePreviewDialog(Component parent, String title, String imagePath, String caption) {
        showImageDialogInternal(parent, title, imagePath, caption, false);
    }

    public static void showOriginalImageDialog(Component parent, String title, String imagePath, String caption) {
        showImageDialogInternal(parent, title, imagePath, caption, true);
    }

    private static void showImageDialogInternal(Component parent, String title, String imagePath, String caption, boolean originalSize) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dlg = new JDialog(owner, title != null ? title : "Pratinjau Gambar", Dialog.ModalityType.APPLICATION_MODAL);
        ImageIcon icon = originalSize
                ? ImageHelper.getOriginalIcon(imagePath)
                : ImageHelper.getPreviewIcon(imagePath, 460, 480);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int maxW = Math.max(520, screen.width - 80);
        int maxH = Math.max(560, screen.height - 100);
        int dlgW = originalSize ? Math.max(460, Math.min(maxW, icon.getIconWidth() + 60)) : 520;
        int dlgH = originalSize ? Math.max(480, Math.min(maxH, icon.getIconHeight() + 120)) : 600;
        dlg.setSize(dlgW, dlgH);
        dlg.setLocationRelativeTo(owner);
        dlg.getContentPane().setBackground(BG_MAIN);
        dlg.setLayout(new BorderLayout(0, 10));

        if (caption != null && !caption.isEmpty()) {
            JLabel lblCaption = new JLabel(caption, SwingConstants.CENTER);
            lblCaption.setFont(FONT_BODY_BOLD);
            lblCaption.setForeground(TEXT_DARK);
            lblCaption.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
            dlg.add(lblCaption, BorderLayout.NORTH);
        }

        JLabel lblImg = new JLabel(icon, SwingConstants.CENTER);
        lblImg.setBackground(Color.WHITE);
        lblImg.setOpaque(true);
        JScrollPane scroll = new JScrollPane(lblImg);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        dlg.add(scroll, BorderLayout.CENTER);

        if (originalSize) {
            SwingUtilities.invokeLater(() -> {
                JScrollBar vsb = scroll.getVerticalScrollBar();
                if (vsb.getMaximum() > vsb.getVisibleAmount()) {
                    vsb.setValue((vsb.getMaximum() - vsb.getVisibleAmount()) / 2);
                }
            });
        }

        JButton btnClose = createSecondaryButton("Tutup");
        btnClose.addActionListener(e -> dlg.dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        bottom.add(btnClose);
        dlg.add(bottom, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }
}
