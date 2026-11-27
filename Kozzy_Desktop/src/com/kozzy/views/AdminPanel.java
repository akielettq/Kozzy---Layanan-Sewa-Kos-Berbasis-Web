package com.kozzy.views;

import com.kozzy.config.UITheme;
import com.kozzy.controllers.AdminController;
import com.kozzy.controllers.KeluhanController;
import com.kozzy.models.Booking;
import com.kozzy.models.Kamar;
import com.kozzy.models.Pengguna;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.List;

/**
 * AdminPanel: Konsol utama Admin selaras dengan Kozzy_PHP/admin.php
 * (5 kartu statistik, antrean pending lengkap dengan profil/wali & mismatch warning, riwayat keputusan, reset password penghuni).
 */
public class AdminPanel extends JPanel {
    public interface AdminCallback {
        void onNavigateToKelolaKamar();
        void onNavigateToAdminKeluhan();
    }

    private final AdminCallback callback;
    private final AdminController controller = new AdminController();
    private final KeluhanController keluhanController = new KeluhanController();

    private JLabel lblTotalKamar, lblTersedia, lblTerisi, lblPending, lblKeluhanBaru;
    private JPanel pendingListPanel;
    private DefaultTableModel riwayatModel;
    private JComboBox<PenghuniItem> cmbResetPenghuni;

    public AdminPanel(AdminCallback callback) {
        this.callback = callback;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel("Panel Admin Kozzy");
        lblTitle.setFont(UITheme.FONT_HEADER);
        titleBox.add(lblTitle);
        JLabel lblSub = new JLabel("Verifikasi pengajuan booking, tinjau riwayat keputusan, dan kelola akses penghuni.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        titleBox.add(lblSub);
        titleRow.add(titleBox, BorderLayout.WEST);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        quickBtns.setOpaque(false);
        JButton btnKamar = UITheme.createSecondaryButton("Kelola Kamar →");
        btnKamar.addActionListener(e -> { if (callback != null) callback.onNavigateToKelolaKamar(); });
        JButton btnKeluhan = UITheme.createSecondaryButton("Keluhan Penghuni →");
        btnKeluhan.addActionListener(e -> { if (callback != null) callback.onNavigateToAdminKeluhan(); });
        JButton btnRefresh = UITheme.createPrimaryButton("Refresh");
        btnRefresh.addActionListener(e -> refreshData());
        quickBtns.add(btnKamar);
        quickBtns.add(btnKeluhan);
        quickBtns.add(btnRefresh);
        titleRow.add(quickBtns, BorderLayout.EAST);
        header.add(titleRow, BorderLayout.NORTH);

        // 5 Kartu Statistik
        JPanel stats = new JPanel(new GridLayout(1, 5, 10, 0));
        stats.setOpaque(false);
        lblTotalKamar = new JLabel("0");
        lblTersedia = new JLabel("0");
        lblTerisi = new JLabel("0");
        lblPending = new JLabel("0");
        lblKeluhanBaru = new JLabel("0");
        stats.add(statCard("Total Kamar", lblTotalKamar, UITheme.TEXT_DARK));
        stats.add(statCard("Tersedia", lblTersedia, UITheme.PRIMARY));
        stats.add(statCard("Terisi", lblTerisi, UITheme.ACCENT));
        stats.add(statCard("Menunggu Verif", lblPending, UITheme.WARNING));
        stats.add(statCard("Keluhan Baru", lblKeluhanBaru, UITheme.DANGER));
        header.add(stats, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);

        // Tabbed Workspace
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BODY_BOLD);

        pendingListPanel = new JPanel();
        pendingListPanel.setOpaque(false);
        pendingListPanel.setLayout(new BoxLayout(pendingListPanel, BoxLayout.Y_AXIS));
        JPanel pendingWrap = new JPanel(new BorderLayout());
        pendingWrap.setOpaque(false);
        pendingWrap.add(pendingListPanel, BorderLayout.NORTH);
        JScrollPane pendingScroll = new JScrollPane(pendingWrap);
        pendingScroll.setBorder(null);
        pendingScroll.getViewport().setBackground(UITheme.BG_MAIN);
        pendingScroll.getVerticalScrollBar().setUnitIncrement(18);
        tabs.addTab("Pengajuan Menunggu Verifikasi", pendingScroll);

        String[] cols = {"ID Booking", "Penyewa", "Kamar", "Mulai", "Durasi", "Total", "Status", "Alasan / Catatan"};
        riwayatModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable riwayatTable = new JTable(riwayatModel);
        riwayatTable.setFillsViewportHeight(true);
        tabs.addTab("Riwayat Keputusan", new JScrollPane(riwayatTable));

        tabs.addTab("Reset Password Penghuni", createResetPasswordTab());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createResetPasswordTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JPanel card = UITheme.createCardPanel(18);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lblT = new JLabel("Reset Password Penghuni");
        lblT.setFont(UITheme.FONT_TITLE);
        lblT.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblT);
        card.add(Box.createVerticalStrut(4));

        JLabel lblS = new JLabel("Untuk penghuni yang lupa password: buat password sementara, sampaikan langsung, lalu minta penghuni menggantinya di Profil.");
        lblS.setFont(UITheme.FONT_SMALL);
        lblS.setForeground(UITheme.TEXT_MUTED);
        lblS.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblS);
        card.add(Box.createVerticalStrut(14));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbResetPenghuni = new JComboBox<>();
        cmbResetPenghuni.setPreferredSize(new Dimension(340, 34));
        JButton btnReset = UITheme.createDangerButton("Reset Password");
        btnReset.addActionListener(e -> doResetPassword());
        row.add(cmbResetPenghuni);
        row.add(btnReset);
        card.add(row);

        panel.add(card, BorderLayout.NORTH);
        return panel;
    }

    private void doResetPassword() {
        PenghuniItem item = (PenghuniItem) cmbResetPenghuni.getSelectedItem();
        if (item == null || item.id <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih penghuni terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Reset password untuk " + item.label + "?\nPassword lamanya tidak berlaku lagi.",
                "Konfirmasi Reset Password", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            String sandiSementara = controller.resetPasswordPenghuni(item.id);
            if (sandiSementara != null) {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(sandiSementara), null);
                JOptionPane.showMessageDialog(this,
                        "Password sementara untuk " + item.label + ":\n\n" + sandiSementara
                        + "\n\n(Password sudah otomatis disalin ke clipboard)",
                        "Password Sementara Dibuat", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Gagal mereset password penghuni.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshData() {
        List<Kamar> allKamar = controller.getAllKamar();
        int tersedia = 0, terisi = 0;
        for (Kamar k : allKamar) {
            if ("tersedia".equalsIgnoreCase(k.getStatus())) tersedia++;
            else if ("terisi".equalsIgnoreCase(k.getStatus())) terisi++;
        }

        List<Booking> pendingList = controller.getBookings("pending");
        lblTotalKamar.setText(String.valueOf(allKamar.size()));
        lblTersedia.setText(String.valueOf(tersedia));
        lblTerisi.setText(String.valueOf(terisi));
        lblPending.setText(String.valueOf(pendingList.size()));
        lblKeluhanBaru.setText(String.valueOf(keluhanController.countKeluhanBaru()));

        // Pending Cards
        pendingListPanel.removeAll();
        if (pendingList.isEmpty()) {
            JPanel empty = UITheme.createCardPanel(20);
            empty.setLayout(new BorderLayout());
            JLabel lbl = new JLabel("Tidak ada pengajuan booking yang menunggu verifikasi.", SwingConstants.CENTER);
            lbl.setForeground(UITheme.TEXT_MUTED);
            empty.add(lbl, BorderLayout.CENTER);
            pendingListPanel.add(empty);
        } else {
            for (Booking b : pendingList) {
                pendingListPanel.add(createPendingCard(b));
                pendingListPanel.add(Box.createVerticalStrut(10));
            }
        }
        pendingListPanel.revalidate();
        pendingListPanel.repaint();

        // Riwayat Keputusan
        List<Booking> allBookings = controller.getBookings("semua");
        riwayatModel.setRowCount(0);
        for (Booking b : allBookings) {
            if ("pending".equalsIgnoreCase(b.getStatus())) continue;
            riwayatModel.addRow(new Object[]{
                    b.getIdBooking(),
                    b.getNamaPengguna() != null ? b.getNamaPengguna() : "-",
                    b.getKodeKamar(),
                    UITheme.formatTanggal(b.getTanggalMulai()),
                    b.getDurasi() + " bln",
                    UITheme.formatRupiah(b.hitungTotalBiaya()),
                    b.getLabelStatus(),
                    b.getAlasan() != null ? b.getAlasan() : "—"
            });
        }

        // Penghuni Dropdown
        cmbResetPenghuni.removeAllItems();
        cmbResetPenghuni.addItem(new PenghuniItem(0, "— Pilih penghuni —"));
        for (Pengguna u : controller.getAllPencari()) {
            cmbResetPenghuni.addItem(new PenghuniItem(u.getIdPengguna(), u.getNama() + " (" + u.getEmail() + ")"));
        }
    }

    private JPanel createPendingCard(Booking b) {
        JPanel card = UITheme.createCardPanel(14);
        card.setLayout(new BorderLayout(12, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel lblNama = new JLabel(b.getIdBooking() + " · " + nonEmpty(b.getNamaPengguna())
                + " · Kamar " + b.getKodeKamar() + " (" + UITheme.formatRupiah(b.hitungTotalBiaya()) + ")");
        lblNama.setFont(UITheme.FONT_TITLE);
        lblNama.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(lblNama);

        String line1 = nonEmpty(b.getEmailPengguna()) + " · WA: " + nonEmpty(b.getNoTeleponPengguna())
                + " · Mulai " + UITheme.formatTanggal(b.getTanggalMulai()) + " (" + b.getDurasi() + " bln · " + nonEmpty(b.getNamaMetode()) + ")";
        info.add(mutedLabel(line1));

        String jkLabel = "L".equalsIgnoreCase(b.getJenisKelaminPengguna()) ? "Laki-laki"
                : ("P".equalsIgnoreCase(b.getJenisKelaminPengguna()) ? "Perempuan" : "Jenis kelamin belum diisi");
        String line2 = jkLabel + " · Asal: " + nonEmpty(b.getAsalDaerahPengguna())
                + (b.getInstansiPengguna() != null ? " · " + b.getInstansiPengguna() : "")
                + " · Wali: " + nonEmpty(b.getNamaWaliPengguna()) + " (" + nonEmpty(b.getNoHpWaliPengguna()) + ")";
        info.add(mutedLabel(line2));

        // Peringatan jika jenis kelamin penyewa tidak cocok tipe kos
        String tipeSeharusnya = "L".equalsIgnoreCase(b.getJenisKelaminPengguna()) ? "putra"
                : ("P".equalsIgnoreCase(b.getJenisKelaminPengguna()) ? "putri" : null);
        if (tipeSeharusnya != null && b.getTipeKamar() != null && !tipeSeharusnya.equalsIgnoreCase(b.getTipeKamar())) {
            JLabel warn = new JLabel("Perhatian: Penyewa " + jkLabel.toLowerCase() + ", tetapi kamar ini Kos " + b.getTipeKamar().toUpperCase() + ".");
            warn.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD));
            warn.setForeground(UITheme.ACCENT);
            warn.setAlignmentX(Component.LEFT_ALIGNMENT);
            info.add(warn);
        }

        long sisa = b.getSisaMenitVerifikasi();
        String sisaTxt = sisa <= 0 ? "segera kedaluwarsa" : (sisa < 60 ? "kurang dari 1 jam" : (sisa / 60) + " jam");
        info.add(mutedLabel("Kedaluwarsa otomatis dalam " + sisaTxt + " jika belum diputuskan."));
        card.add(info, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 12));
        aksi.setOpaque(false);

        JButton btnBukti = UITheme.createSecondaryButton("Lihat Bukti");
        btnBukti.setEnabled(b.getFileBukti() != null && !b.getFileBukti().isEmpty());
        btnBukti.addActionListener(e -> UITheme.showImagePreviewDialog(
                this, "Bukti Pembayaran — " + b.getIdBooking(), b.getFileBukti(),
                nonEmpty(b.getNamaPengguna()) + " · Kamar " + b.getKodeKamar()));

        JButton btnSetujui = UITheme.createPrimaryButton("Setujui");
        btnSetujui.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this,
                    "Setujui pengajuan " + b.getIdBooking() + " untuk Kamar " + b.getKodeKamar() + "?",
                    "Konfirmasi Persetujuan", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                String err = controller.approveBooking(b.getIdBooking());
                if (err == null) {
                    JOptionPane.showMessageDialog(this, "Booking " + b.getIdBooking() + " disetujui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    refreshData();
                } else {
                    JOptionPane.showMessageDialog(this, err, "Gagal", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        JButton btnTolak = UITheme.createDangerButton("Tolak");
        btnTolak.addActionListener(e -> {
            JTextArea txtAlasan = new JTextArea(3, 28);
            txtAlasan.setLineWrap(true);
            txtAlasan.setWrapStyleWord(true);
            int res = JOptionPane.showConfirmDialog(this,
                    new Object[]{"Alasan penolakan untuk " + b.getIdBooking() + " (min. 5 karakter):", new JScrollPane(txtAlasan)},
                    "Tolak Pengajuan", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                String err = controller.rejectBooking(b.getIdBooking(), txtAlasan.getText());
                if (err == null) {
                    JOptionPane.showMessageDialog(this, "Booking " + b.getIdBooking() + " telah ditolak.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    refreshData();
                } else {
                    JOptionPane.showMessageDialog(this, err, "Gagal", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        aksi.add(btnBukti);
        aksi.add(btnSetujui);
        aksi.add(btnTolak);
        card.add(aksi, BorderLayout.EAST);
        return card;
    }

    private JPanel statCard(String title, JLabel val, Color color) {
        JPanel card = UITheme.createCardPanel(12);
        card.setLayout(new BorderLayout(0, 4));
        JLabel t = new JLabel(title);
        t.setFont(UITheme.FONT_SMALL);
        t.setForeground(UITheme.TEXT_MUTED);
        card.add(t, BorderLayout.NORTH);
        val.setFont(new Font("Segoe UI", Font.BOLD, 22));
        val.setForeground(color);
        card.add(val, BorderLayout.CENTER);
        return card;
    }

    private JLabel mutedLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private String nonEmpty(String s) {
        return (s != null && !s.trim().isEmpty()) ? s : "—";
    }

    private static class PenghuniItem {
        final int id;
        final String label;
        PenghuniItem(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }
}
