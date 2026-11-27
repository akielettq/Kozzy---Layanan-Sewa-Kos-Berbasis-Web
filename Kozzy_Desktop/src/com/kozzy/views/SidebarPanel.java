package com.kozzy.views;

import com.kozzy.config.SessionManager;
import com.kozzy.config.UITheme;
import com.kozzy.controllers.KeluhanController;
import com.kozzy.models.Pengguna;
import com.kozzy.utils.ImageHelper;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SidebarPanel: Navigation Rail kiri dengan logo Kozzy, menu sesuai peran, dan kartu akun bawah.
 */
public class SidebarPanel extends JPanel {
    public interface NavListener {
        void onNavigate(String pageKey);
    }

    private final NavListener listener;
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final KeluhanController keluhanController = new KeluhanController();

    private JButton btnBeranda;
    private JButton btnKamar;
    private JButton btnSewaku;
    private JButton btnKeluhan;
    private JButton btnAdmin;
    private JButton btnAdminKamar;
    private JButton btnAdminKeluhan;
    private JButton btnProfil;

    private JPanel footerPanel;
    private String activeKey = "BERANDA";

    public SidebarPanel(NavListener listener) {
        this.listener = listener;
        setPreferredSize(new Dimension(228, 0));
        setBackground(UITheme.SIDEBAR_BG);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        // 1. Header Brand
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(18, 16, 14, 16));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel logoBox = new JPanel(new BorderLayout());
        logoBox.setBackground(UITheme.BG_MAIN);
        logoBox.setPreferredSize(new Dimension(36, 36));
        logoBox.add(new JLabel(ImageHelper.getCrispLogoIcon("assets/logo.png", 30, 30), SwingConstants.CENTER), BorderLayout.CENTER);
        brandRow.add(logoBox);

        JLabel lblBrand = new JLabel("KOZZY");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblBrand.setForeground(Color.WHITE);
        brandRow.add(lblBrand);

        JLabel lblDot = new JLabel(".");
        lblDot.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblDot.setForeground(UITheme.ACCENT);
        brandRow.add(lblDot);

        header.add(brandRow);
        header.add(Box.createVerticalStrut(6));

        JLabel lblTag = new JLabel("Sewa Kos Putra & Putri");
        lblTag.setFont(UITheme.FONT_SMALL);
        lblTag.setForeground(new Color(0x9E, 0xA8, 0xA1));
        lblTag.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(lblTag);

        header.add(Box.createVerticalStrut(12));
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x2C, 0x3E, 0x33));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        header.add(sep);

        add(header, BorderLayout.NORTH);

        // 2. Menu Navigasi
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        btnBeranda      = createMenuButton("BERANDA",       "Beranda");
        btnKamar        = createMenuButton("KAMAR",         "Katalog Kamar");
        btnSewaku       = createMenuButton("SEWAKU",        "Sewa Saya");
        btnKeluhan      = createMenuButton("KELUHAN",       "Keluhan");
        btnAdmin        = createMenuButton("ADMIN",         "Panel Admin");
        btnAdminKamar   = createMenuButton("ADMIN_KAMAR",   "Kelola Kamar");
        btnAdminKeluhan = createMenuButton("ADMIN_KELUHAN", "Keluhan Penghuni");
        btnProfil       = createMenuButton("PROFIL",        "Profil Akun");

        for (JButton b : navButtons.values()) {
            menuPanel.add(b);
            menuPanel.add(Box.createVerticalStrut(5));
        }
        menuPanel.add(Box.createVerticalGlue());
        add(menuPanel, BorderLayout.CENTER);

        // 3. Footer Akun
        footerPanel = new JPanel(new BorderLayout(0, 8));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 16, 14));
        add(footerPanel, BorderLayout.SOUTH);

        SessionManager.getInstance().addSessionListener(user -> updateUserState());
        setActiveKey("BERANDA");
        updateUserState();
    }

    private JButton createMenuButton(String key, String label) {
        JButton btn = new JButton(label);
        btn.setIcon(new NavIcon(key));
        btn.setIconTextGap(10);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(UITheme.FONT_BODY_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> {
            if (listener != null) listener.onNavigate(key);
        });
        navButtons.put(key, btn);
        return btn;
    }

    public void setActiveKey(String key) {
        this.activeKey = key;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            JButton btn = entry.getValue();
            btn.setBackground(active ? UITheme.SIDEBAR_ACTIVE : UITheme.SIDEBAR_BG);
            btn.setForeground(active ? Color.WHITE : new Color(0xA8, 0xB2, 0xAC));
        }
    }

    public void refreshKeluhanBadge() {
        Pengguna user = SessionManager.getInstance().getCurrentUser();
        if (user != null && user.isAdmin()) {
            int baru = keluhanController.countKeluhanBaru();
            btnAdminKeluhan.setText(baru > 0 ? "Keluhan (" + baru + ")" : "Keluhan Penghuni");
        }
    }

    public void updateUserState() {
        Pengguna user = SessionManager.getInstance().getCurrentUser();
        boolean loggedIn = (user != null);
        boolean isAdmin = (user != null && user.isAdmin());

        btnSewaku.setVisible(!isAdmin);
        btnKeluhan.setVisible(loggedIn && !isAdmin);
        btnAdmin.setVisible(isAdmin);
        btnAdminKamar.setVisible(isAdmin);
        btnAdminKeluhan.setVisible(isAdmin);
        btnProfil.setVisible(loggedIn);

        refreshKeluhanBadge();

        footerPanel.removeAll();
        if (!loggedIn) {
            JButton btnLogin = UITheme.createPrimaryButton("Masuk ke Akun");
            btnLogin.addActionListener(e -> {
                if (listener != null) listener.onNavigate("LOGIN");
            });
            footerPanel.add(btnLogin, BorderLayout.CENTER);
        } else {
            JPanel infoBox = new JPanel();
            infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
            infoBox.setBackground(new Color(0x26, 0x37, 0x2E));
            infoBox.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));

            JLabel lblName = new JLabel(user.getNama());
            lblName.setFont(UITheme.FONT_BODY_BOLD);
            lblName.setForeground(Color.WHITE);
            lblName.setAlignmentX(Component.LEFT_ALIGNMENT);
            infoBox.add(lblName);

            JLabel lblRole = new JLabel(user.getRoleDisplayName());
            lblRole.setFont(UITheme.FONT_SMALL);
            lblRole.setForeground(new Color(0x9E, 0xA8, 0xA1));
            lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);
            infoBox.add(lblRole);

            footerPanel.add(infoBox, BorderLayout.NORTH);

            JButton btnLogout = UITheme.createDangerButton("Keluar (Logout)");
            btnLogout.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Kamu perlu masuk lagi nanti untuk booking atau cek status sewa.\nYakin ingin keluar dari Kozzy?",
                        "Keluar dari Kozzy?",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    SessionManager.getInstance().logout();
                    if (listener != null) listener.onNavigate("BERANDA");
                }
            });
            footerPanel.add(btnLogout, BorderLayout.SOUTH);
        }

        revalidate();
        repaint();
        setActiveKey(activeKey);
    }

    /**
     * Ikon vektor minimalis 16x16 untuk menu sidebar agar bebas dari karakter emoji/kotak-kotak.
     */
    private static class NavIcon implements Icon {
        private final String key;

        NavIcon(String key) {
            this.key = key;
        }

        @Override
        public int getIconWidth() { return 16; }

        @Override
        public int getIconHeight() { return 16; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.getForeground());
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (key) {
                case "BERANDA":
                    g2.drawLine(x + 2, y + 8, x + 8, y + 2);
                    g2.drawLine(x + 8, y + 2, x + 14, y + 8);
                    g2.drawRect(x + 4, y + 8, 8, 6);
                    break;
                case "KAMAR":
                    g2.drawLine(x + 2, y + 5, x + 2, y + 13);
                    g2.drawLine(x + 14, y + 8, x + 14, y + 13);
                    g2.drawLine(x + 2, y + 11, x + 14, y + 11);
                    g2.drawRect(x + 3, y + 7, 4, 2);
                    g2.drawRect(x + 8, y + 8, 5, 3);
                    break;
                case "SEWAKU":
                    g2.drawRect(x + 3, y + 2, 10, 12);
                    g2.drawLine(x + 5, y + 6, x + 11, y + 6);
                    g2.drawLine(x + 5, y + 9, x + 11, y + 9);
                    g2.drawLine(x + 5, y + 12, x + 9, y + 12);
                    break;
                case "KELUHAN":
                case "ADMIN_KELUHAN":
                    g2.drawOval(x + 2, y + 2, 12, 12);
                    g2.drawLine(x + 8, y + 5, x + 8, y + 9);
                    g2.fillOval(x + 7, y + 11, 2, 2);
                    break;
                case "ADMIN":
                    Polygon shield = new Polygon(
                        new int[]{x + 8, x + 14, x + 13, x + 8, x + 3, x + 2},
                        new int[]{y + 2, y + 4, y + 10, y + 14, y + 10, y + 4},
                        6
                    );
                    g2.drawPolygon(shield);
                    break;
                case "ADMIN_KAMAR":
                    g2.drawRect(x + 3, y + 2, 10, 12);
                    g2.drawRect(x + 5, y + 4, 2, 2);
                    g2.drawRect(x + 9, y + 4, 2, 2);
                    g2.drawRect(x + 5, y + 8, 2, 2);
                    g2.drawRect(x + 9, y + 8, 2, 2);
                    break;
                case "PROFIL":
                    g2.drawOval(x + 5, y + 2, 6, 6);
                    g2.drawArc(x + 3, y + 9, 10, 8, 0, 180);
                    break;
                default:
                    g2.drawOval(x + 5, y + 5, 6, 6);
                    break;
            }
            g2.dispose();
        }
    }
}
