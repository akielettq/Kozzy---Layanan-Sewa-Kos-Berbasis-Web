package com.kozzy.views;

import com.kozzy.config.SessionManager;
import com.kozzy.config.UITheme;
import com.kozzy.controllers.BookingController;
import com.kozzy.models.Booking;
import com.kozzy.models.Pengguna;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * SewakuPanel: Status sewa & riwayat pengajuan booking selaras dengan Kozzy_PHP/sewaku.php
 * (Stepper 3 tahap, batas waktu 48 jam, tombol Batalkan Pengajuan, dan pintasan Lapor Keluhan).
 */
public class SewakuPanel extends JPanel {
    public interface SewakuCallback {
        void onExploreRooms();
        void onLoginRequested();
        void onNavigateToKeluhan();
    }

    private final SewakuCallback callback;
    private final BookingController controller = new BookingController();
    private JPanel listContainer;
    private JLabel lblSubHeader;

    public SewakuPanel(SewakuCallback callback) {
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

        JLabel lblTitle = new JLabel("Sewaku & Riwayat Booking");
        lblTitle.setFont(UITheme.FONT_HEADER);
        lblTitle.setForeground(UITheme.TEXT_DARK);
        header.add(lblTitle);

        lblSubHeader = new JLabel("Pantau status sewa dan riwayat pengajuan pemesanan kamarmu.");
        lblSubHeader.setFont(UITheme.FONT_BODY);
        lblSubHeader.setForeground(UITheme.TEXT_MUTED);
        header.add(lblSubHeader);
        add(header, BorderLayout.NORTH);

        listContainer = new JPanel();
        listContainer.setOpaque(false);
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(listContainer, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.BG_MAIN);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshData() {
        listContainer.removeAll();
        Pengguna user = SessionManager.getInstance().getCurrentUser();

        if (user == null) {
            lblSubHeader.setText("Masuk terlebih dahulu untuk melihat status sewamu.");
            JPanel box = UITheme.createCardPanel(30);
            box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
            JLabel msg = new JLabel("Silakan Masuk Terlebih Dahulu");
            msg.setFont(UITheme.FONT_TITLE);
            msg.setAlignmentX(Component.CENTER_ALIGNMENT);
            box.add(msg);
            box.add(Box.createVerticalStrut(12));
            JButton btnLogin = UITheme.createPrimaryButton("Masuk ke Akun");
            btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnLogin.addActionListener(e -> { if (callback != null) callback.onLoginRequested(); });
            box.add(btnLogin);
            listContainer.add(box);
        } else {
            String firstName = user.getNama() != null ? user.getNama().split(" ")[0] : "Penghuni";
            lblSubHeader.setText("Hai, " + firstName + " — pantau progres verifikasi dan masa sewamu di sini.");
            List<Booking> bookings = controller.getUserBookings(user.getIdPengguna());

            if (bookings.isEmpty()) {
                JPanel empty = UITheme.createCardPanel(26);
                empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
                JLabel lblE = new JLabel("Belum Ada Sewa");
                lblE.setFont(UITheme.FONT_TITLE);
                lblE.setAlignmentX(Component.CENTER_ALIGNMENT);
                empty.add(lblE);
                empty.add(Box.createVerticalStrut(6));
                JLabel lblS = new JLabel("Kamarnya masih banyak yang kosong dan siap kamu huni.");
                lblS.setFont(UITheme.FONT_BODY);
                lblS.setForeground(UITheme.TEXT_MUTED);
                lblS.setAlignmentX(Component.CENTER_ALIGNMENT);
                empty.add(lblS);
                empty.add(Box.createVerticalStrut(14));
                JButton btnCari = UITheme.createPrimaryButton("Cari Kamar →");
                btnCari.setAlignmentX(Component.CENTER_ALIGNMENT);
                btnCari.addActionListener(e -> { if (callback != null) callback.onExploreRooms(); });
                empty.add(btnCari);
                listContainer.add(empty);
            } else {
                for (Booking b : bookings) {
                    listContainer.add(createBookingCard(b, user));
                    listContainer.add(Box.createVerticalStrut(12));
                }
            }
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    private JPanel createBookingCard(Booking b, Pengguna user) {
        JPanel card = UITheme.createCardPanel(16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));

        // Top row: badge status + kode booking
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel leftBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftBadge.setOpaque(false);
        leftBadge.add(UITheme.createStatusBadge(b.getLabelStatus()));
        leftBadge.add(new JLabel("Kamar " + b.getKodeKamar() + " — Kos " + capitalize(b.getTipeKamar())));
        top.add(leftBadge, BorderLayout.WEST);

        JLabel lblId = new JLabel(b.getIdBooking());
        lblId.setFont(UITheme.FONT_BODY_BOLD);
        lblId.setForeground(UITheme.TEXT_MUTED);
        top.add(lblId, BorderLayout.EAST);
        card.add(top);
        card.add(Box.createVerticalStrut(10));

        // Stepper 3 tahap
        card.add(createStepperPanel(b));
        card.add(Box.createVerticalStrut(10));

        // Info Grid
        JPanel infoGrid = UITheme.createCardPanel(10);
        infoGrid.setBackground(UITheme.BG_KARTU);
        infoGrid.setLayout(new GridLayout(2, 5, 10, 4));
        infoGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        infoGrid.add(mutedLabel("Mulai sewa"));
        infoGrid.add(mutedLabel("Durasi"));
        infoGrid.add(mutedLabel("Total tagihan"));
        infoGrid.add(mutedLabel("Metode"));
        infoGrid.add(mutedLabel("Bukti bayar"));

        infoGrid.add(boldLabel(UITheme.formatTanggal(b.getTanggalMulai())));
        infoGrid.add(boldLabel(b.getDurasi() + " bulan"));
        infoGrid.add(boldLabel(UITheme.formatRupiah(b.hitungTotalBiaya())));
        infoGrid.add(boldLabel(b.getNamaMetode() != null ? b.getNamaMetode() : "-"));

        if (b.getFileBukti() != null && !b.getFileBukti().isEmpty()) {
            JButton btnBukti = UITheme.createSecondaryButton("Lihat Bukti");
            btnBukti.addActionListener(e -> UITheme.showImagePreviewDialog(
                    this, "Bukti Pembayaran — " + b.getIdBooking(), b.getFileBukti(),
                    "Kamar " + b.getKodeKamar() + " · " + b.getDurasi() + " bulan"));
            infoGrid.add(btnBukti);
        } else {
            infoGrid.add(boldLabel("—"));
        }
        card.add(infoGrid);
        card.add(Box.createVerticalStrut(10));

        // Status message + Aksi
        String status = b.getStatus() != null ? b.getStatus().toLowerCase() : "";
        JPanel msgRow = new JPanel(new BorderLayout(10, 0));
        msgRow.setOpaque(false);
        msgRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        if ("pending".equals(status)) {
            JLabel lblMsg = new JLabel("Menunggu verifikasi admin. Otomatis kedaluwarsa dalam "
                    + formatSisaWaktu(b.getSisaMenitVerifikasi()) + ".");
            lblMsg.setFont(UITheme.FONT_SMALL);
            lblMsg.setForeground(UITheme.WARNING);
            msgRow.add(lblMsg, BorderLayout.CENTER);

            JButton btnBatal = UITheme.createDangerButton("Batalkan Pengajuan");
            btnBatal.addActionListener(e -> {
                int ok = JOptionPane.showConfirmDialog(this,
                        "Batalkan pengajuan " + b.getIdBooking() + " untuk Kamar " + b.getKodeKamar() + "?",
                        "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION);
                if (ok == JOptionPane.YES_OPTION) {
                    if (controller.batalkanBooking(b.getIdBooking(), user.getIdPengguna())) {
                        JOptionPane.showMessageDialog(this, "Pengajuan dibatalkan. Kamar kembali tersedia.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                        refreshData();
                    }
                }
            });
            msgRow.add(btnBatal, BorderLayout.EAST);
        } else if ("approved".equals(status)) {
            JLabel lblMsg = new JLabel("Selamat, kamarmu aktif! Terisi sampai "
                    + UITheme.formatTanggal(b.getTerisiHinggaKamar() != null ? b.getTerisiHinggaKamar() : b.hitungTanggalSelesai()) + ".");
            lblMsg.setFont(UITheme.FONT_BODY_BOLD);
            lblMsg.setForeground(UITheme.PRIMARY);
            msgRow.add(lblMsg, BorderLayout.CENTER);

            if (b.isSedangBerjalan()) {
                JButton btnKeluhan = UITheme.createSecondaryButton("Ada masalah? Lapor Keluhan →");
                btnKeluhan.addActionListener(e -> { if (callback != null) callback.onNavigateToKeluhan(); });
                msgRow.add(btnKeluhan, BorderLayout.EAST);
            }
        } else if ("cancelled".equals(status)) {
            JLabel lblMsg = new JLabel("Pengajuan dibatalkan olehmu. Kamar sudah kembali tersedia.");
            lblMsg.setFont(UITheme.FONT_SMALL);
            lblMsg.setForeground(UITheme.TEXT_MUTED);
            msgRow.add(lblMsg, BorderLayout.CENTER);
        } else if ("expired".equals(status)) {
            JLabel lblMsg = new JLabel("Pengajuan kedaluwarsa karena tidak diverifikasi dalam 48 jam.");
            lblMsg.setFont(UITheme.FONT_SMALL);
            lblMsg.setForeground(UITheme.TEXT_MUTED);
            msgRow.add(lblMsg, BorderLayout.CENTER);
        } else {
            String alasan = b.getAlasan() != null ? b.getAlasan() : "Data pembayaran tidak sesuai.";
            JLabel lblMsg = new JLabel("Ditolak admin: " + alasan);
            lblMsg.setFont(UITheme.FONT_SMALL);
            lblMsg.setForeground(UITheme.DANGER);
            msgRow.add(lblMsg, BorderLayout.CENTER);
        }

        card.add(msgRow);
        return card;
    }

    private JPanel createStepperPanel(Booking b) {
        JPanel p = new JPanel(new GridLayout(1, 3, 8, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        String st = b.getStatus() != null ? b.getStatus().toLowerCase() : "";
        p.add(stepCell(StepIcon.Type.DONE, "1. Diajukan", UITheme.formatTanggal(b.getCreatedAt()), UITheme.PRIMARY));

        if ("pending".equals(st)) {
            p.add(stepCell(StepIcon.Type.PENDING, "2. Diverifikasi", "Menunggu admin", UITheme.WARNING));
            p.add(stepCell(StepIcon.Type.PENDING, "3. Aktif", "Setelah disetujui", UITheme.TEXT_MUTED));
        } else if ("approved".equals(st)) {
            p.add(stepCell(StepIcon.Type.DONE, "2. Diverifikasi", "Disetujui", UITheme.PRIMARY));
            p.add(stepCell(StepIcon.Type.DONE, "3. Aktif", "Sampai " + UITheme.formatTanggal(b.hitungTanggalSelesai()), UITheme.PRIMARY));
        } else {
            String label = "rejected".equals(st) ? "2. Ditolak" : ("cancelled".equals(st) ? "2. Dibatalkan" : "2. Kedaluwarsa");
            p.add(stepCell(StepIcon.Type.FAIL, label, "Berhenti", UITheme.DANGER));
            p.add(stepCell(StepIcon.Type.PENDING, "3. Aktif", "Tidak dilanjutkan", UITheme.TEXT_MUTED));
        }
        return p;
    }

    private JPanel stepCell(StepIcon.Type type, String title, String sub, Color color) {
        JPanel cell = UITheme.createCardPanel(6);
        cell.setBackground(UITheme.BG_KARTU);
        cell.setLayout(new GridLayout(2, 1));
        JLabel t = new JLabel(title);
        t.setIcon(new StepIcon(type, color));
        t.setIconTextGap(6);
        t.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD));
        t.setForeground(color);
        JLabel s = new JLabel(sub);
        s.setFont(UITheme.FONT_SMALL);
        s.setForeground(UITheme.TEXT_MUTED);
        cell.add(t);
        cell.add(s);
        return cell;
    }

    private static class StepIcon implements Icon {
        enum Type { DONE, FAIL, PENDING }
        private final Type type;
        private final Color color;

        StepIcon(Type type, Color color) {
            this.type = type;
            this.color = color;
        }

        @Override
        public int getIconWidth() { return 12; }

        @Override
        public int getIconHeight() { return 12; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (type == Type.DONE) {
                g2.drawLine(x + 2, y + 6, x + 5, y + 9);
                g2.drawLine(x + 5, y + 9, x + 10, y + 3);
            } else if (type == Type.FAIL) {
                g2.drawLine(x + 3, y + 3, x + 9, y + 9);
                g2.drawLine(x + 9, y + 3, x + 3, y + 9);
            } else {
                g2.drawOval(x + 2, y + 2, 7, 7);
            }
            g2.dispose();
        }
    }

    private String formatSisaWaktu(long menit) {
        if (menit <= 0) return "segera kedaluwarsa";
        if (menit < 60) return "kurang dari 1 jam";
        long jam = menit / 60;
        return jam + " jam";
    }

    private JLabel mutedLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_MUTED);
        return l;
    }

    private JLabel boldLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UITheme.FONT_BODY_BOLD);
        l.setForeground(UITheme.TEXT_DARK);
        return l;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "-";
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
