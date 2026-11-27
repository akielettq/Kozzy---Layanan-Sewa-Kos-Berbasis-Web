package com.kozzy.views;

import com.kozzy.config.DatabaseConnection;
import com.kozzy.config.UITheme;
import com.kozzy.controllers.AuthController;
import com.kozzy.models.Kamar;
import com.kozzy.models.Pengguna;
import com.kozzy.utils.ImageHelper;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MainFrame: Jendela utama aplikasi Kozzy Desktop (1220x760) dengan Sidebar, CardLayout 9 halaman,
 * banner status koneksi MySQL non-blocking, dan preload thumbnail kamar async.
 */
public class MainFrame extends JFrame {
    private final SidebarPanel sidebar;
    private final CardLayout cardLayout;
    private final JPanel contentCards;
    private final JPanel bannerOffline;
    private String currentPage = "BERANDA";

    private final AuthController authController = new AuthController();
    private final BerandaPanel berandaPanel;
    private final KamarPanel kamarPanel;
    private final SewakuPanel sewakuPanel;
    private final KeluhanPanel keluhanPanel;
    private final AdminPanel adminPanel;
    private final AdminKamarPanel adminKamarPanel;
    private final AdminKeluhanPanel adminKeluhanPanel;
    private final ProfilPanel profilPanel;
    private final LoginPanel loginPanel;

    public MainFrame() {
        super("Kozzy Desktop — Sistem Manajemen Kos Bulanan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 760);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new BorderLayout());

        ImageIcon appIcon = ImageHelper.getCrispLogoIcon("assets/logo.png", 32, 32);
        if (appIcon != null) setIconImage(appIcon.getImage());

        sidebar = new SidebarPanel(this::showPage);
        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setOpaque(false);

        kamarPanel = new KamarPanel(new KamarPanel.KamarCallback() {
            @Override
            public void onBookingRequested(Kamar kamar) {
                BookingDialog dlg = new BookingDialog(MainFrame.this, kamar, () -> showPage("SEWAKU"));
                dlg.setVisible(true);
            }

            @Override
            public void onLoginRequested() {
                showPage("LOGIN");
            }

            @Override
            public void onLengkapiProfilRequested() {
                showPage("PROFIL");
            }
        });

        berandaPanel = new BerandaPanel(tipeFilter -> {
            kamarPanel.setTipeFilter(tipeFilter);
            showPage("KAMAR");
        });

        sewakuPanel = new SewakuPanel(new SewakuPanel.SewakuCallback() {
            @Override public void onExploreRooms() { showPage("KAMAR"); }
            @Override public void onLoginRequested() { showPage("LOGIN"); }
            @Override public void onNavigateToKeluhan() { showPage("KELUHAN"); }
        });

        keluhanPanel = new KeluhanPanel(new KeluhanPanel.KeluhanCallback() {
            @Override public void onExploreRooms() { showPage("KAMAR"); }
            @Override public void onNavigateToSewaku() { showPage("SEWAKU"); }
        });

        adminPanel = new AdminPanel(new AdminPanel.AdminCallback() {
            @Override public void onNavigateToKelolaKamar() { showPage("ADMIN_KAMAR"); }
            @Override public void onNavigateToAdminKeluhan() { showPage("ADMIN_KELUHAN"); }
        });

        adminKamarPanel = new AdminKamarPanel(() -> showPage("ADMIN"));
        adminKeluhanPanel = new AdminKeluhanPanel(new AdminKeluhanPanel.AdminKeluhanCallback() {
            @Override public void onBackToAdmin() { showPage("ADMIN"); }
            @Override public void onKeluhanUpdated() { sidebar.refreshKeluhanBadge(); }
        });

        profilPanel = new ProfilPanel(new ProfilPanel.ProfilCallback() {
            @Override public void onLogout() { showPage("BERANDA"); }
            @Override public void onNavigateToSewaku() { showPage("SEWAKU"); }
            @Override public void onNavigateToAdmin() { showPage("ADMIN"); }
        });

        loginPanel = new LoginPanel(() -> {
            sidebar.updateUserState();
            Pengguna user = authController.getCurrentUser();
            if (user != null && user.isAdmin()) showPage("ADMIN");
            else showPage("SEWAKU");
        });

        contentCards.add(berandaPanel, "BERANDA");
        contentCards.add(kamarPanel, "KAMAR");
        contentCards.add(sewakuPanel, "SEWAKU");
        contentCards.add(keluhanPanel, "KELUHAN");
        contentCards.add(adminPanel, "ADMIN");
        contentCards.add(adminKamarPanel, "ADMIN_KAMAR");
        contentCards.add(adminKeluhanPanel, "ADMIN_KELUHAN");
        contentCards.add(profilPanel, "PROFIL");
        contentCards.add(loginPanel, "LOGIN");

        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setOpaque(false);
        bannerOffline = createOfflineBanner();
        rightContainer.add(bannerOffline, BorderLayout.NORTH);
        rightContainer.add(contentCards, BorderLayout.CENTER);
        add(rightContainer, BorderLayout.CENTER);

        authController.addSessionListener(user -> {
            sidebar.updateUserState();
            refreshCurrentPage();
        });

        showPage("BERANDA");
        preloadKamarThumbnails();
    }

    private void preloadKamarThumbnails() {
        List<String> paths = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            String num = String.format("%02d", i);
            paths.add("assets/kamar/A-" + num + ".jpg");
            paths.add("assets/kamar/B-" + num + ".jpg");
        }
        ImageHelper.preloadThumbnailsAsync(paths, 250, 130);
    }

    private JPanel createOfflineBanner() {
        JPanel banner = new JPanel(new BorderLayout(10, 0));
        banner.setBackground(new Color(0xFF, 0xFB, 0xEB));
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xF5, 0xE0, 0x96)),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)
        ));

        JLabel lblMsg = new JLabel("Mode Cadangan Offline: MySQL (127.0.0.1:3306/kozzy_db) belum aktif di XAMPP.");
        lblMsg.setFont(UITheme.FONT_BODY_BOLD);
        lblMsg.setForeground(new Color(0x92, 0x5D, 0x05));
        banner.add(lblMsg, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton btnReconnect = UITheme.createSecondaryButton("Coba Hubungkan");
        btnReconnect.addActionListener(e -> {
            btnReconnect.setEnabled(false);
            btnReconnect.setText("Menghubungkan...");
            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return DatabaseConnection.checkConnection(true);
                }

                @Override
                protected void done() {
                    btnReconnect.setEnabled(true);
                    btnReconnect.setText("Coba Hubungkan");
                    try {
                        if (get()) {
                            banner.setVisible(false);
                            refreshCurrentPage();
                            JOptionPane.showMessageDialog(MainFrame.this,
                                    "Berhasil terhubung ke database MySQL (kozzy_db).",
                                    "Koneksi Berhasil", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(MainFrame.this,
                                    "MySQL belum aktif. Pastikan modul MySQL sudah di-Start di XAMPP Control Panel.",
                                    "Database Belum Aktif", JOptionPane.WARNING_MESSAGE);
                        }
                    } catch (Exception ignored) {}
                }
            }.execute();
        });
        actions.add(btnReconnect);

        JButton btnHide = new JButton("Tutup");
        btnHide.addActionListener(e -> banner.setVisible(false));
        actions.add(btnHide);

        banner.add(actions, BorderLayout.EAST);
        banner.setVisible(!DatabaseConnection.checkConnection());
        return banner;
    }

    public void showPage(String pageKey) {
        this.currentPage = pageKey;
        cardLayout.show(contentCards, pageKey);
        sidebar.setActiveKey(pageKey);
        berandaPanel.setHeroActive("BERANDA".equals(pageKey));
        refreshCurrentPage();
    }

    private void refreshCurrentPage() {
        switch (currentPage) {
            case "BERANDA":       berandaPanel.refreshData(); break;
            case "KAMAR":         kamarPanel.refreshData(); break;
            case "SEWAKU":        sewakuPanel.refreshData(); break;
            case "KELUHAN":       keluhanPanel.refreshData(); break;
            case "ADMIN":         adminPanel.refreshData(); break;
            case "ADMIN_KAMAR":   adminKamarPanel.refreshData(); break;
            case "ADMIN_KELUHAN": adminKeluhanPanel.refreshData(); break;
            case "PROFIL":        profilPanel.refreshData(); break;
            default: break;
        }
    }
}
