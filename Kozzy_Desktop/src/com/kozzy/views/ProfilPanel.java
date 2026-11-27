package com.kozzy.views;

import com.kozzy.config.UITheme;
import com.kozzy.controllers.AuthController;
import com.kozzy.controllers.BookingController;
import com.kozzy.models.Booking;
import com.kozzy.models.Pengguna;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * ProfilPanel: Profil lengkap pengguna selaras dengan Kozzy_PHP/profil.php
 * (Identitas, Statistik, Data Diri & Wali + Ubah Data Diri, Ubah Password, dan Riwayat Booking).
 */
public class ProfilPanel extends JPanel {
    public interface ProfilCallback {
        void onLogout();
        void onNavigateToSewaku();
        void onNavigateToAdmin();
    }

    private final ProfilCallback callback;
    private final AuthController authController = new AuthController();
    private final BookingController bookingController = new BookingController();

    private JPanel contentBox;

    public ProfilPanel(ProfilCallback callback) {
        this.callback = callback;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel("Profilku");
        lblTitle.setFont(UITheme.FONT_HEADER);
        header.add(lblTitle);
        JLabel lblSub = new JLabel("Data akun, data diri & kontak wali, statistik, serta keamanan akun.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        header.add(lblSub);
        add(header, BorderLayout.NORTH);

        contentBox = new JPanel();
        contentBox.setOpaque(false);
        contentBox.setLayout(new BoxLayout(contentBox, BoxLayout.Y_AXIS));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(contentBox, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrap);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.BG_MAIN);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshData() {
        contentBox.removeAll();
        Pengguna user = authController.refreshCurrentUser();
        if (user == null) return;

        List<Booking> bookings = bookingController.getUserBookings(user.getIdPengguna());
        int totalDibayar = 0;
        boolean adaAktif = bookingController.hasActiveBooking(user.getIdPengguna());
        for (Booking b : bookings) {
            if ("approved".equalsIgnoreCase(b.getStatus())) totalDibayar += b.hitungTotalBiaya();
        }

        // 1. Kartu Identitas + Statistik
        JPanel topGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        topGrid.setOpaque(false);
        topGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        topGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel idCard = UITheme.createCardPanel(16);
        idCard.setLayout(new BoxLayout(idCard, BoxLayout.Y_AXIS));
        JLabel lblNama = new JLabel(user.getNama());
        lblNama.setFont(UITheme.FONT_HEADER);
        lblNama.setAlignmentX(Component.LEFT_ALIGNMENT);
        idCard.add(lblNama);
        idCard.add(Box.createVerticalStrut(4));

        JPanel roleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roleWrap.setOpaque(false);
        roleWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        roleWrap.add(UITheme.createStatusBadge(user.getRoleDisplayName()));
        idCard.add(roleWrap);
        idCard.add(Box.createVerticalStrut(8));

        idCard.add(infoLine("Email: " + user.getEmail()));
        idCard.add(infoLine("No. WhatsApp: " + (user.getNoTelepon() != null ? user.getNoTelepon() : "—")));
        topGrid.add(idCard);

        JPanel statCard = UITheme.createCardPanel(16);
        statCard.setLayout(new GridLayout(3, 1, 0, 8));
        statCard.add(statRow("Total Pengajuan Booking", bookings.size() + " Transaksi", UITheme.TEXT_DARK));
        statCard.add(statRow("Sudah Dibayar (Disetujui)", UITheme.formatRupiah(totalDibayar), UITheme.PRIMARY));
        statCard.add(statRow("Sewa Aktif", adaAktif ? "Ada" : (user.isAdmin() ? "Akun Pengelola" : "Tidak"), UITheme.ACCENT));
        topGrid.add(statCard);

        contentBox.add(topGrid);
        contentBox.add(Box.createVerticalStrut(14));

        // 2. Data Diri & Wali (khusus Pencari)
        if (!user.isAdmin()) {
            JPanel diriCard = UITheme.createCardPanel(16);
            diriCard.setLayout(new BorderLayout(0, 10));
            diriCard.setAlignmentX(Component.LEFT_ALIGNMENT);
            diriCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

            JPanel diriTop = new JPanel(new BorderLayout());
            diriTop.setOpaque(false);
            JLabel lblDTitle = new JLabel("Data Diri & Kontak Wali");
            lblDTitle.setFont(UITheme.FONT_TITLE);
            diriTop.add(lblDTitle, BorderLayout.WEST);

            JButton btnEditDiri = UITheme.createSecondaryButton(user.isDataDiriLengkap() ? "Ubah Data Diri" : "Lengkapi Data Diri");
            btnEditDiri.addActionListener(e -> showEditDataDiriDialog(user));
            diriTop.add(btnEditDiri, BorderLayout.EAST);
            diriCard.add(diriTop, BorderLayout.NORTH);

            JPanel diriGrid = new JPanel(new GridLayout(3, 4, 10, 6));
            diriGrid.setBackground(UITheme.BG_KARTU);
            diriGrid.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.BORDER, 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)));

            diriGrid.add(muted("Jenis Kelamin:"));  diriGrid.add(bold(user.getLabelJenisKelamin()));
            diriGrid.add(muted("Asal Daerah:"));    diriGrid.add(bold(nonEmpty(user.getAsalDaerah())));
            diriGrid.add(muted("Status:"));         diriGrid.add(bold(user.getLabelStatusPenghuni()));
            diriGrid.add(muted("Kampus/Instansi:"));diriGrid.add(bold(nonEmpty(user.getInstansi())));
            diriGrid.add(muted("Nama Wali:"));      diriGrid.add(bold(nonEmpty(user.getNamaWali())));
            diriGrid.add(muted("No. HP Wali:"));    diriGrid.add(bold(nonEmpty(user.getNoHpWali())));
            diriCard.add(diriGrid, BorderLayout.CENTER);

            if (!user.isDataDiriLengkap()) {
                JLabel lblWarn = new JLabel("Data dirimu belum lengkap. Lengkapi jenis kelamin, asal daerah, dan kontak wali agar bisa booking kamar.");
                lblWarn.setForeground(UITheme.WARNING);
                lblWarn.setFont(UITheme.FONT_SMALL);
                diriCard.add(lblWarn, BorderLayout.SOUTH);
            }

            contentBox.add(diriCard);
            contentBox.add(Box.createVerticalStrut(14));
        }

        // 3. Keamanan & Navigasi Cepat
        JPanel aksiCard = UITheme.createCardPanel(14);
        aksiCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        aksiCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        aksiCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JButton btnNav = UITheme.createPrimaryButton(user.isAdmin() ? "Buka Panel Admin" : "Buka Sewa Saya");
        btnNav.addActionListener(e -> {
            if (callback != null) {
                if (user.isAdmin()) callback.onNavigateToAdmin();
                else callback.onNavigateToSewaku();
            }
        });
        JButton btnSandi = UITheme.createSecondaryButton("Ubah Password");
        btnSandi.addActionListener(e -> showUbahPasswordDialog(user));

        JButton btnLogout = UITheme.createDangerButton("Keluar dari Akun");
        btnLogout.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar dari akun?", "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                authController.logout();
                if (callback != null) callback.onLogout();
            }
        });

        aksiCard.add(btnNav);
        aksiCard.add(btnSandi);
        aksiCard.add(btnLogout);
        contentBox.add(aksiCard);

        contentBox.revalidate();
        contentBox.repaint();
    }

    private void showEditDataDiriDialog(Pengguna user) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Data Diri & Kontak Wali", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(480, 440);
        dlg.setLocationRelativeTo(owner);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));
        form.setBackground(UITheme.BG_CARD);

        JComboBox<String> cmbJk = new JComboBox<>(new String[]{"Laki-laki (Putra)", "Perempuan (Putri)"});
        boolean jkLocked = user.getJenisKelamin() != null && !user.getJenisKelamin().isEmpty();
        if ("P".equalsIgnoreCase(user.getJenisKelamin())) cmbJk.setSelectedIndex(1);
        cmbJk.setEnabled(!jkLocked);

        JTextField txtTelp = new JTextField(user.getNoTelepon() != null ? user.getNoTelepon() : "");
        JTextField txtAsal = new JTextField(user.getAsalDaerah() != null ? user.getAsalDaerah() : "");
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"mahasiswa", "pekerja", "lainnya"});
        if (user.getStatusPenghuni() != null) cmbStatus.setSelectedItem(user.getStatusPenghuni());
        JTextField txtInstansi = new JTextField(user.getInstansi() != null ? user.getInstansi() : "");
        JTextField txtWali = new JTextField(user.getNamaWali() != null ? user.getNamaWali() : "");
        JTextField txtHpWali = new JTextField(user.getNoHpWali() != null ? user.getNoHpWali() : "");

        form.add(new JLabel("Jenis Kelamin:"));       form.add(cmbJk);
        form.add(new JLabel("No. WhatsApp:"));        form.add(txtTelp);
        form.add(new JLabel("Asal Daerah:"));         form.add(txtAsal);
        form.add(new JLabel("Status Penghuni:"));     form.add(cmbStatus);
        form.add(new JLabel("Kampus / Instansi:"));   form.add(txtInstansi);
        form.add(new JLabel("Nama Wali:"));           form.add(txtWali);
        form.add(new JLabel("No. HP Wali:"));         form.add(txtHpWali);

        dlg.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(UITheme.BG_KARTU);
        JButton btnBatal = UITheme.createSecondaryButton("Batal");
        btnBatal.addActionListener(e -> dlg.dispose());
        JButton btnSimpan = UITheme.createPrimaryButton("Simpan");
        btnSimpan.addActionListener(e -> {
            String jk = cmbJk.getSelectedIndex() == 1 ? "P" : "L";
            String err = authController.updateDataDiri(
                    user, txtTelp.getText(), jk, txtAsal.getText(),
                    String.valueOf(cmbStatus.getSelectedItem()), txtInstansi.getText(),
                    txtWali.getText(), txtHpWali.getText());
            if (err == null) {
                JOptionPane.showMessageDialog(dlg, "Data diri berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(dlg, err, "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });
        footer.add(btnBatal);
        footer.add(btnSimpan);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void showUbahPasswordDialog(Pengguna user) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Ubah Password", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(400, 260);
        dlg.setLocationRelativeTo(owner);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 10));
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));
        form.setBackground(UITheme.BG_CARD);

        JPasswordField txtLama = new JPasswordField();
        JPasswordField txtBaru = new JPasswordField();
        JPasswordField txtUlang = new JPasswordField();

        form.add(new JLabel("Password Lama:"));        form.add(txtLama);
        form.add(new JLabel("Password Baru:"));        form.add(txtBaru);
        form.add(new JLabel("Ulangi Password Baru:")); form.add(txtUlang);
        dlg.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(UITheme.BG_KARTU);
        JButton btnBatal = UITheme.createSecondaryButton("Batal");
        btnBatal.addActionListener(e -> dlg.dispose());
        JButton btnSimpan = UITheme.createPrimaryButton("Simpan Password");
        btnSimpan.addActionListener(e -> {
            String err = authController.ubahPassword(
                    user,
                    new String(txtLama.getPassword()),
                    new String(txtBaru.getPassword()),
                    new String(txtUlang.getPassword()));
            if (err == null) {
                JOptionPane.showMessageDialog(dlg, "Password berhasil diubah.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } else {
                JOptionPane.showMessageDialog(dlg, err, "Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });
        footer.add(btnBatal);
        footer.add(btnSimpan);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private JPanel statRow(String label, String value, Color valColor) {
        JPanel r = new JPanel(new BorderLayout());
        r.setBackground(UITheme.BG_KARTU);
        r.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        r.add(muted(label), BorderLayout.WEST);
        JLabel v = new JLabel(value);
        v.setFont(UITheme.FONT_BODY_BOLD);
        v.setForeground(valColor);
        r.add(v, BorderLayout.EAST);
        return r;
    }

    private JLabel infoLine(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_BODY);
        l.setForeground(UITheme.TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel muted(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_MUTED);
        return l;
    }

    private JLabel bold(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UITheme.FONT_BODY_BOLD);
        return l;
    }

    private String nonEmpty(String s) {
        return (s != null && !s.trim().isEmpty()) ? s : "—";
    }
}
