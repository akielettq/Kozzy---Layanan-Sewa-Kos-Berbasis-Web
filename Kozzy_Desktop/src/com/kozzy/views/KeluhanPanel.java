package com.kozzy.views;

import com.kozzy.config.SessionManager;
import com.kozzy.config.UITheme;
import com.kozzy.controllers.BookingController;
import com.kozzy.controllers.KeluhanController;
import com.kozzy.models.Booking;
import com.kozzy.models.Keluhan;
import com.kozzy.models.Pengguna;
import com.kozzy.utils.ImageHelper;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * KeluhanPanel: Laporan keluhan / kerusakan penghuni selaras dengan Kozzy_PHP/keluhan.php.
 */
public class KeluhanPanel extends JPanel {
    public interface KeluhanCallback {
        void onExploreRooms();
        void onNavigateToSewaku();
    }

    private final KeluhanCallback callback;
    private final KeluhanController keluhanController = new KeluhanController();
    private final BookingController bookingController = new BookingController();

    private JPanel contentBox;
    private JComboBox<KategoriItem> cmbKategori;
    private JTextArea txtDeskripsi;
    private JLabel lblCharCount;
    private JLabel lblFotoName;
    private String selectedFotoPath = "";

    public KeluhanPanel(KeluhanCallback callback) {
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

        JLabel lblTitle = new JLabel("Laporan Keluhan Kamar");
        lblTitle.setFont(UITheme.FONT_HEADER);
        lblTitle.setForeground(UITheme.TEXT_DARK);
        header.add(lblTitle);

        JLabel lblSub = new JLabel("Laporkan kerusakan atau gangguan di kamarmu, lalu pantau penanganannya.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        header.add(lblSub);
        add(header, BorderLayout.NORTH);

        contentBox = new JPanel();
        contentBox.setOpaque(false);
        contentBox.setLayout(new BoxLayout(contentBox, BoxLayout.Y_AXIS));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(contentBox, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.BG_MAIN);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshData() {
        contentBox.removeAll();
        selectedFotoPath = "";

        Pengguna user = SessionManager.getInstance().getCurrentUser();
        if (user == null || user.isAdmin()) {
            return;
        }

        Booking sewaBerjalan = bookingController.getSewaBerjalan(user.getIdPengguna());
        List<Keluhan> list = keluhanController.getKeluhanPenghuni(user.getIdPengguna());
        int aktif = keluhanController.countAktifPenghuni(user.getIdPengguna());

        if (sewaBerjalan != null) {
            contentBox.add(createFormCard(user, sewaBerjalan, aktif));
        } else {
            JPanel notice = UITheme.createCardPanel(16);
            notice.setBackground(new Color(0xFE, 0xF3, 0xD6));
            notice.setLayout(new BorderLayout(10, 8));
            JLabel lblInfo = new JLabel("<html><b>Laporan hanya untuk penghuni dengan sewa yang sedang berjalan.</b><br>"
                    + "Setelah booking disetujui dan masa sewa dimulai, kamu dapat melapor dari halaman ini.</html>");
            lblInfo.setForeground(UITheme.WARNING);
            notice.add(lblInfo, BorderLayout.CENTER);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            btns.setOpaque(false);
            JButton btnKamar = UITheme.createSecondaryButton("Cari Kamar");
            btnKamar.addActionListener(e -> { if (callback != null) callback.onExploreRooms(); });
            JButton btnSewaku = UITheme.createPrimaryButton("Lihat Sewaku");
            btnSewaku.addActionListener(e -> { if (callback != null) callback.onNavigateToSewaku(); });
            btns.add(btnKamar); btns.add(btnSewaku);
            notice.add(btns, BorderLayout.EAST);
            contentBox.add(notice);
        }

        contentBox.add(Box.createVerticalStrut(16));

        JLabel lblListTitle = new JLabel("Laporanku (" + list.size() + ")");
        lblListTitle.setFont(UITheme.FONT_TITLE);
        lblListTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentBox.add(lblListTitle);
        contentBox.add(Box.createVerticalStrut(8));

        if (list.isEmpty()) {
            JPanel empty = UITheme.createCardPanel(18);
            empty.setLayout(new BorderLayout());
            JLabel l = new JLabel("Belum ada laporan keluhan. Semoga kamarmu selalu nyaman.", SwingConstants.CENTER);
            l.setForeground(UITheme.TEXT_MUTED);
            empty.add(l, BorderLayout.CENTER);
            contentBox.add(empty);
        } else {
            for (Keluhan kl : list) {
                contentBox.add(createKeluhanItemCard(kl));
                contentBox.add(Box.createVerticalStrut(10));
            }
        }

        contentBox.revalidate();
        contentBox.repaint();
    }

    private JPanel createFormCard(Pengguna user, Booking sewa, int jmlAktif) {
        JPanel card = UITheme.createCardPanel(16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel lblInfo = new JLabel("Laporan untuk Kamar " + sewa.getKodeKamar()
                + " · Sewa berjalan sampai " + UITheme.formatTanggal(sewa.hitungTanggalSelesai()));
        lblInfo.setFont(UITheme.FONT_BODY_BOLD);
        lblInfo.setForeground(UITheme.PRIMARY);
        lblInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblInfo);
        card.add(Box.createVerticalStrut(10));

        if (jmlAktif >= KeluhanController.MAKS_KELUHAN_AKTIF) {
            JLabel lblMax = new JLabel("Kamu sudah memiliki " + jmlAktif
                    + " laporan yang belum selesai. Tunggu hingga selesai ditangani sebelum melapor lagi.");
            lblMax.setForeground(UITheme.WARNING);
            lblMax.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(lblMax);
            return card;
        }

        JLabel lblKat = new JLabel("Kategori");
        lblKat.setFont(UITheme.FONT_BODY_BOLD);
        lblKat.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblKat);

        cmbKategori = new JComboBox<>();
        cmbKategori.addItem(new KategoriItem("", "— Pilih kategori —"));
        for (Map.Entry<String, String> e : Keluhan.opsiKategori().entrySet()) {
            cmbKategori.addItem(new KategoriItem(e.getKey(), e.getValue()));
        }
        cmbKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbKategori.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(cmbKategori);
        card.add(Box.createVerticalStrut(10));

        JLabel lblDesc = new JLabel("Ceritakan Masalahnya");
        lblDesc.setFont(UITheme.FONT_BODY_BOLD);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblDesc);

        txtDeskripsi = new JTextArea(4, 30);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(txtDeskripsi);
        scrollDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        card.add(scrollDesc);

        lblCharCount = new JLabel("0/" + KeluhanController.MAKS_KARAKTER + " karakter (minimal " + KeluhanController.MIN_KARAKTER + ")");
        lblCharCount.setFont(UITheme.FONT_SMALL);
        lblCharCount.setForeground(UITheme.TEXT_MUTED);
        lblCharCount.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtDeskripsi.getDocument().addDocumentListener(new DocumentListener() {
            private void upd() {
                lblCharCount.setText(txtDeskripsi.getText().length() + "/" + KeluhanController.MAKS_KARAKTER
                        + " karakter (minimal " + KeluhanController.MIN_KARAKTER + ")");
            }
            @Override public void insertUpdate(DocumentEvent e) { upd(); }
            @Override public void removeUpdate(DocumentEvent e) { upd(); }
            @Override public void changedUpdate(DocumentEvent e) { upd(); }
        });
        card.add(lblCharCount);
        card.add(Box.createVerticalStrut(10));

        JPanel fotoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        fotoRow.setOpaque(false);
        fotoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btnFoto = UITheme.createSecondaryButton("Pilih Foto (Opsional)...");
        lblFotoName = new JLabel("Tidak ada foto dipilih");
        lblFotoName.setFont(UITheme.FONT_SMALL);
        lblFotoName.setForeground(UITheme.TEXT_MUTED);
        btnFoto.addActionListener(e -> chooseFoto());
        fotoRow.add(btnFoto);
        fotoRow.add(lblFotoName);
        card.add(fotoRow);
        card.add(Box.createVerticalStrut(12));

        JButton btnKirim = UITheme.createPrimaryButton("Kirim Laporan →");
        btnKirim.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnKirim.addActionListener(e -> {
            KategoriItem item = (KategoriItem) cmbKategori.getSelectedItem();
            String kat = item != null ? item.kode : "";
            String err = keluhanController.kirimKeluhan(
                    user.getIdPengguna(), sewa.getKodeKamar(), kat, txtDeskripsi.getText(), selectedFotoPath);
            if (err == null) {
                JOptionPane.showMessageDialog(this, "Laporan keluhan terkirim! Admin akan segera menanganinya.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, err, "Gagal Mengirim", JOptionPane.WARNING_MESSAGE);
            }
        });
        card.add(btnKirim);

        return card;
    }

    private void chooseFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, JPEG, PNG, WEBP)", "jpg", "jpeg", "png", "webp"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            String err = ImageHelper.validateUploadImage(f.getAbsolutePath());
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Foto Tidak Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            selectedFotoPath = f.getAbsolutePath();
            lblFotoName.setText(f.getName());
            lblFotoName.setForeground(UITheme.TEXT_DARK);
        }
    }

    private JPanel createKeluhanItemCard(Keluhan kl) {
        JPanel card = UITheme.createCardPanel(14);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblKat = new JLabel(kl.getLabelKategori() + " — Kamar " + kl.getKodeKamar());
        lblKat.setFont(UITheme.FONT_TITLE);
        top.add(lblKat, BorderLayout.WEST);
        top.add(UITheme.createStatusBadge(kl.getStatus()), BorderLayout.EAST);
        card.add(top);

        JLabel lblDate = new JLabel("Dilaporkan: " + UITheme.formatTanggal(kl.getCreatedAt()));
        lblDate.setFont(UITheme.FONT_SMALL);
        lblDate.setForeground(UITheme.TEXT_MUTED);
        lblDate.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblDate);
        card.add(Box.createVerticalStrut(6));

        JLabel lblDesc = new JLabel("<html><body style='width:680px;'>" + escapeHtml(kl.getDeskripsi()) + "</body></html>");
        lblDesc.setFont(UITheme.FONT_BODY);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblDesc);

        if (kl.getFoto() != null && !kl.getFoto().isEmpty()) {
            card.add(Box.createVerticalStrut(6));
            JButton btnLihat = UITheme.createSecondaryButton("Lihat Foto Keluhan");
            btnLihat.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnLihat.addActionListener(e -> UITheme.showImagePreviewDialog(
                    this, "Foto Keluhan #" + kl.getIdKeluhan(), kl.getFoto(), kl.getLabelKategori()));
            card.add(btnLihat);
        }

        if (kl.getCatatanAdmin() != null && !kl.getCatatanAdmin().isEmpty()) {
            card.add(Box.createVerticalStrut(8));
            JLabel lblNote = new JLabel("<html><b>Catatan Admin:</b> " + escapeHtml(kl.getCatatanAdmin()) + "</html>");
            lblNote.setForeground("selesai".equalsIgnoreCase(kl.getStatus()) ? UITheme.PRIMARY : UITheme.WARNING);
            lblNote.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(lblNote);
        }

        return card;
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    private static class KategoriItem {
        final String kode;
        final String label;
        KategoriItem(String kode, String label) { this.kode = kode; this.label = label; }
        @Override public String toString() { return label; }
    }
}
