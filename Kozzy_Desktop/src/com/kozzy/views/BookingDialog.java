package com.kozzy.views;

import com.kozzy.config.SessionManager;
import com.kozzy.config.UITheme;
import com.kozzy.controllers.BookingController;
import com.kozzy.models.Booking;
import com.kozzy.models.Kamar;
import com.kozzy.models.MetodePembayaran;
import com.kozzy.models.Pengguna;
import com.kozzy.utils.ImageHelper;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * BookingDialog: Modal pengajuan booking kamar selaras dengan Kozzy_PHP/booking.php
 * (durasi bebas 1-24 bulan, pilihan kategori Transfer Bank / E-Wallet / QRIS langsung muncul, ringkasan biaya).
 */
public class BookingDialog extends JDialog {
    private final Kamar kamar;
    private final Runnable onSuccess;
    private final BookingController controller = new BookingController();
    private final List<MetodePembayaran> allMethods;

    private JTextField txtTanggal;
    private JSpinner spnDurasi;

    private String selectedKategori = null;
    private MetodePembayaran selectedMetode = null;
    private final Map<String, JButton> katButtons = new LinkedHashMap<>();
    private final List<JButton> subButtons = new ArrayList<>();
    private JLabel lblPayHint;
    private JPanel pnlSubMetode;
    private JPanel pnlTujuanDetail;
    private JLabel lblTujuanInfo;
    private JButton btnSalinTujuan;
    private JPanel pnlQrisBox;
    private JLabel lblQrisNominal;

    private JLabel lblFileBukti;
    private String selectedFilePath = "";
    private JCheckBox chkSetuju;

    // Ringkasan Kanan
    private JLabel lblSumMulai, lblSumDurasi, lblSumSampai, lblSumMetode, lblSumTotal;

    public BookingDialog(Frame owner, Kamar kamar, Runnable onSuccess) {
        super(owner, "Booking Kamar " + kamar.getKodeKamar(), true);
        this.kamar = kamar;
        this.onSuccess = onSuccess;
        this.allMethods = controller.getAllPaymentMethods();

        setSize(860, 660);
        setMinimumSize(new Dimension(780, 580));
        setLocationRelativeTo(owner);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new BorderLayout(0, 10));

        initUI();
    }

    private void initUI() {
        // 1. Stepper Header
        JPanel topStep = UITheme.createCardPanel(12);
        topStep.setBackground(UITheme.BG_KARTU);
        topStep.setLayout(new GridLayout(1, 3, 10, 0));
        topStep.add(createStepLabel("1. Pilih Kamar", "Kamar " + kamar.getKodeKamar(), UITheme.PRIMARY));
        topStep.add(createStepLabel("2. Isi Data & Bayar", "Sedang diisi", UITheme.ACCENT));
        topStep.add(createStepLabel("3. Verifikasi Admin", "Setelah dikirim", UITheme.TEXT_MUTED));
        add(topStep, BorderLayout.NORTH);

        // 2. Konten 2 Kolom (Form Kiri + Ringkasan Kanan)
        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

        JPanel formCard = UITheme.createCardPanel(16);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));

        formCard.add(createLabel("Tanggal Mulai Sewa (YYYY-MM-DD)"));
        txtTanggal = new JTextField(LocalDate.now().toString());
        txtTanggal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtTanggal.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtTanggal.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { updateSummary(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { updateSummary(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { updateSummary(); }
        });
        formCard.add(txtTanggal);
        formCard.add(Box.createVerticalStrut(10));

        formCard.add(createLabel("Durasi Sewa (1 - 24 Bulan)"));
        JPanel durasiRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        durasiRow.setOpaque(false);
        durasiRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        spnDurasi = new JSpinner(new SpinnerNumberModel(1, BookingController.MIN_DURASI_BULAN, BookingController.MAX_DURASI_BULAN, 1));
        spnDurasi.setPreferredSize(new Dimension(75, 32));
        spnDurasi.addChangeListener(e -> updateSummary());
        durasiRow.add(spnDurasi);
        durasiRow.add(new JLabel("bulan"));

        for (int cepat : new int[]{1, 3, 6, 12}) {
            JButton btnQuick = UITheme.createSecondaryButton(cepat + " bln");
            btnQuick.addActionListener(e -> spnDurasi.setValue(cepat));
            durasiRow.add(btnQuick);
        }
        formCard.add(durasiRow);
        formCard.add(Box.createVerticalStrut(12));

        formCard.add(createLabel("Cara Pembayaran"));
        formCard.add(Box.createVerticalStrut(6));

        JPanel katGrid = new JPanel(new GridLayout(1, 3, 10, 0));
        katGrid.setOpaque(false);
        katGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        katGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        katGrid.add(createKategoriCard("bank", "Transfer Bank", "BCA, Mandiri, BNI, BRI, BSI, BRK"));
        katGrid.add(createKategoriCard("ewallet", "E-Wallet", "GoPay, DANA, OVO"));
        katGrid.add(createKategoriCard("qris", "QRIS", "Scan semua aplikasi"));
        formCard.add(katGrid);
        formCard.add(Box.createVerticalStrut(8));

        lblPayHint = new JLabel("Pilih kategori pembayaran di atas untuk melihat daftar rekening atau kode QRIS.");
        lblPayHint.setFont(UITheme.FONT_SMALL);
        lblPayHint.setForeground(UITheme.TEXT_MUTED);
        lblPayHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(lblPayHint);

        pnlSubMetode = new JPanel();
        pnlSubMetode.setOpaque(false);
        pnlSubMetode.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlSubMetode.setVisible(false);
        formCard.add(pnlSubMetode);

        pnlTujuanDetail = UITheme.createCardPanel(10);
        pnlTujuanDetail.setBackground(UITheme.BG_KARTU);
        pnlTujuanDetail.setLayout(new BorderLayout(10, 0));
        pnlTujuanDetail.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlTujuanDetail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        pnlTujuanDetail.setVisible(false);
        lblTujuanInfo = new JLabel("Tujuan: -");
        lblTujuanInfo.setFont(UITheme.FONT_SMALL);
        pnlTujuanDetail.add(lblTujuanInfo, BorderLayout.CENTER);
        btnSalinTujuan = UITheme.createSecondaryButton("Salin Nomor");
        btnSalinTujuan.addActionListener(e -> copySelectedAccount());
        pnlTujuanDetail.add(btnSalinTujuan, BorderLayout.EAST);
        formCard.add(pnlTujuanDetail);

        pnlQrisBox = UITheme.createCardPanel(12);
        pnlQrisBox.setBackground(UITheme.BG_KARTU);
        pnlQrisBox.setLayout(new BorderLayout(14, 0));
        pnlQrisBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlQrisBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 286));
        pnlQrisBox.setVisible(false);
        JLabel lblQrisImg = new JLabel(ImageHelper.getPreviewIcon("assets/qris.jpeg", 230, 265));
        lblQrisImg.setBackground(Color.WHITE);
        lblQrisImg.setOpaque(true);
        lblQrisImg.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));
        pnlQrisBox.add(lblQrisImg, BorderLayout.WEST);
        JPanel qrisText = new JPanel();
        qrisText.setOpaque(false);
        qrisText.setLayout(new BoxLayout(qrisText, BoxLayout.Y_AXIS));
        JLabel lblQrisHead = new JLabel("<html><b>Scan QRIS Kos Kozzy</b><br>Scan kode QR di samping menggunakan aplikasi m-Banking atau e-Wallet apa saja.</html>");
        lblQrisHead.setFont(UITheme.FONT_SMALL);
        lblQrisHead.setAlignmentX(Component.LEFT_ALIGNMENT);
        qrisText.add(lblQrisHead);
        qrisText.add(Box.createVerticalStrut(8));
        lblQrisNominal = new JLabel("Nominal: Rp 0");
        lblQrisNominal.setFont(UITheme.FONT_BODY_BOLD);
        lblQrisNominal.setForeground(UITheme.PRIMARY);
        lblQrisNominal.setAlignmentX(Component.LEFT_ALIGNMENT);
        qrisText.add(lblQrisNominal);
        qrisText.add(Box.createVerticalStrut(10));
        JButton btnZoomQr = UITheme.createSecondaryButton("Perbesar QR (Ukuran Asli)");
        btnZoomQr.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnZoomQr.addActionListener(e -> UITheme.showOriginalImageDialog(
                this, "QRIS All Payment — Kos Kozzy", "assets/qris.jpeg",
                "Total Pembayaran: " + lblSumTotal.getText()));
        qrisText.add(btnZoomQr);
        pnlQrisBox.add(qrisText, BorderLayout.CENTER);
        formCard.add(pnlQrisBox);
        formCard.add(Box.createVerticalStrut(12));

        formCard.add(createLabel("Unggah Bukti Pembayaran (Maks. 2 MB)"));
        JPanel fileRow = new JPanel(new BorderLayout(8, 0));
        fileRow.setOpaque(false);
        fileRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        fileRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblFileBukti = new JLabel("Belum memilih berkas bukti pembayaran");
        lblFileBukti.setFont(UITheme.FONT_SMALL);
        lblFileBukti.setForeground(UITheme.TEXT_MUTED);
        fileRow.add(lblFileBukti, BorderLayout.CENTER);

        JPanel fileBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        fileBtns.setOpaque(false);
        JButton btnPilih = UITheme.createSecondaryButton("Pilih File...");
        btnPilih.addActionListener(e -> chooseProof());
        JButton btnPreview = UITheme.createSecondaryButton("Preview");
        btnPreview.addActionListener(e -> {
            if (selectedFilePath == null || selectedFilePath.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Pilih berkas bukti pembayaran terlebih dahulu.",
                        "Belum Ada Berkas", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            UITheme.showImagePreviewDialog(
                    this, "Pratinjau Bukti Transfer", selectedFilePath, "Kamar " + kamar.getKodeKamar());
        });
        fileBtns.add(btnPilih); fileBtns.add(btnPreview);
        fileRow.add(fileBtns, BorderLayout.EAST);
        formCard.add(fileRow);
        formCard.add(Box.createVerticalStrut(10));

        chkSetuju = new JCheckBox("<html>Satu akun hanya bisa menyewa satu kamar, dan pengajuan saya akan diverifikasi admin terlebih dahulu.</html>");
        chkSetuju.setOpaque(false);
        chkSetuju.setFont(UITheme.FONT_SMALL);
        chkSetuju.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(chkSetuju);

        JScrollPane formScroll = new JScrollPane(formCard);
        formScroll.setBorder(null);
        body.add(formScroll, BorderLayout.CENTER);

        // Panel Ringkasan Kanan
        JPanel sumCard = UITheme.createCardPanel(14);
        sumCard.setPreferredSize(new Dimension(265, 0));
        sumCard.setLayout(new BoxLayout(sumCard, BoxLayout.Y_AXIS));

        JLabel lblPhoto = new JLabel(ImageHelper.getScaledIcon("assets/kamar/" + kamar.getKodeKamar() + ".jpg", 235, 125));
        lblPhoto.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        lblPhoto.setAlignmentX(Component.LEFT_ALIGNMENT);
        sumCard.add(lblPhoto);
        sumCard.add(Box.createVerticalStrut(10));

        JPanel judulSum = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        judulSum.setOpaque(false);
        judulSum.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblK = new JLabel("Kamar " + kamar.getKodeKamar());
        lblK.setFont(UITheme.FONT_TITLE);
        judulSum.add(lblK);
        judulSum.add(UITheme.createStatusBadge(kamar.getTingkat()));
        sumCard.add(judulSum);

        JLabel lblTipe = new JLabel("Kos " + kamar.getTipe().toUpperCase());
        lblTipe.setFont(UITheme.FONT_SMALL);
        lblTipe.setForeground(UITheme.TEXT_MUTED);
        lblTipe.setAlignmentX(Component.LEFT_ALIGNMENT);
        sumCard.add(lblTipe);
        sumCard.add(Box.createVerticalStrut(12));

        JPanel metaGrid = new JPanel(new GridLayout(5, 2, 6, 6));
        metaGrid.setOpaque(false);
        metaGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        metaGrid.add(new JLabel("Harga/bln:")); metaGrid.add(new JLabel(UITheme.formatRupiah(kamar.getHarga())));
        metaGrid.add(new JLabel("Mulai:"));     lblSumMulai = new JLabel("-"); metaGrid.add(lblSumMulai);
        metaGrid.add(new JLabel("Durasi:"));    lblSumDurasi = new JLabel("-"); metaGrid.add(lblSumDurasi);
        metaGrid.add(new JLabel("Sampai:"));    lblSumSampai = new JLabel("-"); metaGrid.add(lblSumSampai);
        metaGrid.add(new JLabel("Bayar:"));     lblSumMetode = new JLabel("-"); metaGrid.add(lblSumMetode);
        sumCard.add(metaGrid);
        sumCard.add(Box.createVerticalGlue());

        JPanel totalBox = UITheme.createCardPanel(10);
        totalBox.setBackground(UITheme.BG_KARTU);
        totalBox.setLayout(new BorderLayout());
        totalBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        totalBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        totalBox.add(new JLabel("TOTAL BAYAR"), BorderLayout.WEST);
        lblSumTotal = new JLabel("Rp 0");
        lblSumTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSumTotal.setForeground(UITheme.PRIMARY);
        totalBox.add(lblSumTotal, BorderLayout.EAST);
        sumCard.add(totalBox);

        body.add(sumCard, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);

        // 3. Footer Aksi
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(UITheme.BG_CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        JButton btnBatal = UITheme.createSecondaryButton("Batal");
        btnBatal.addActionListener(e -> dispose());
        JButton btnSubmit = UITheme.createTeraButton("Kirim & Minta Verifikasi →");
        btnSubmit.addActionListener(e -> submitBooking());
        footer.add(btnBatal);
        footer.add(btnSubmit);
        add(footer, BorderLayout.SOUTH);

        updateSummary();
    }

    private JButton createKategoriCard(String key, String title, String sub) {
        JButton btn = new JButton("<html><div style='text-align:center'><b>" + title + "</b><br><span style='font-size:9px;color:#6B665E'>" + sub + "</span></div></html>");
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBackground(UITheme.BG_CARD);
        btn.setForeground(UITheme.TEXT_DARK);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        btn.addActionListener(e -> selectKategori(key));
        katButtons.put(key, btn);
        return btn;
    }

    private void selectKategori(String kategori) {
        this.selectedKategori = kategori;
        this.selectedMetode = null;
        if (lblSumMetode != null) lblSumMetode.setText("-");

        for (Map.Entry<String, JButton> entry : katButtons.entrySet()) {
            boolean active = entry.getKey().equalsIgnoreCase(kategori);
            JButton b = entry.getValue();
            b.setBackground(active ? new Color(0xDC, 0xED, 0xE1) : UITheme.BG_CARD);
            b.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(active ? UITheme.PRIMARY : UITheme.BORDER, active ? 2 : 1),
                    BorderFactory.createEmptyBorder(active ? 7 : 8, active ? 7 : 8, active ? 7 : 8, active ? 7 : 8)
            ));
        }

        List<MetodePembayaran> filtered = new ArrayList<>();
        for (MetodePembayaran m : allMethods) {
            if (kategori.equalsIgnoreCase(m.getKategori())) {
                filtered.add(m);
            }
        }

        subButtons.clear();
        pnlSubMetode.removeAll();
        pnlTujuanDetail.setVisible(false);

        if ("qris".equalsIgnoreCase(kategori)) {
            pnlSubMetode.setVisible(false);
            pnlQrisBox.setVisible(true);
            lblPayHint.setVisible(false);
            if (!filtered.isEmpty()) {
                selectedMetode = filtered.get(0);
                if (lblSumMetode != null) lblSumMetode.setText("QRIS");
            }
        } else {
            pnlQrisBox.setVisible(false);
            int cols = "ewallet".equalsIgnoreCase(kategori) ? 3 : 2;
            pnlSubMetode.setLayout(new GridLayout(0, cols, 8, 8));
            int rows = (int) Math.ceil(filtered.size() / (double) cols);
            pnlSubMetode.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(44, rows * 44)));

            for (MetodePembayaran m : filtered) {
                JButton btnSub = new JButton(m.getNamaPendek());
                btnSub.setFont(UITheme.FONT_BODY_BOLD);
                btnSub.setFocusPainted(false);
                btnSub.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                styleSubButton(btnSub, false);
                btnSub.addActionListener(e -> selectSubMetode(m, btnSub));
                subButtons.add(btnSub);
                pnlSubMetode.add(btnSub);
            }
            pnlSubMetode.setVisible(true);
            lblPayHint.setText("bank".equalsIgnoreCase(kategori)
                    ? "Pilih salah satu bank tujuan di atas untuk melihat nomor rekening."
                    : "Pilih salah satu aplikasi e-wallet di atas untuk melihat nomor tujuan.");
            lblPayHint.setVisible(true);
        }

        pnlSubMetode.revalidate();
        pnlSubMetode.repaint();
        revalidate();
        repaint();
    }

    private void selectSubMetode(MetodePembayaran m, JButton clickedBtn) {
        this.selectedMetode = m;
        for (JButton b : subButtons) {
            styleSubButton(b, b == clickedBtn);
        }
        lblPayHint.setVisible(false);
        lblTujuanInfo.setText("<html><b>" + m.getNamaMetode() + "</b><br>" + m.getNomorTujuan() + "</html>");
        btnSalinTujuan.setText("Salin Nomor");
        pnlTujuanDetail.setVisible(true);
        if (lblSumMetode != null) lblSumMetode.setText(m.getNamaPendek());
        revalidate();
        repaint();
    }

    private void styleSubButton(JButton b, boolean active) {
        b.setBackground(active ? new Color(0xDC, 0xED, 0xE1) : UITheme.BG_CARD);
        b.setForeground(active ? UITheme.PRIMARY_DARK : UITheme.TEXT_DARK);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(active ? UITheme.PRIMARY : UITheme.BORDER, active ? 2 : 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
    }

    private void copySelectedAccount() {
        if (selectedMetode == null || selectedMetode.getNomorTujuan() == null) return;
        String digits = selectedMetode.getNomorTujuan().replaceAll("[^0-9]", "");
        String toCopy = digits.isEmpty() ? selectedMetode.getNomorTujuan() : digits;
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(toCopy), null);
        btnSalinTujuan.setText("Nomor Disalin!");
    }

    private JPanel createStepLabel(String title, String sub, Color color) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(UITheme.FONT_BODY_BOLD);
        t.setForeground(color);
        JLabel s = new JLabel(sub);
        s.setFont(UITheme.FONT_SMALL);
        s.setForeground(UITheme.TEXT_MUTED);
        p.add(t);
        p.add(s);
        return p;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_BODY_BOLD);
        l.setForeground(UITheme.TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void updateSummary() {
        int durasi = (Integer) spnDurasi.getValue();
        int total = controller.hitungTotalBiaya(kamar, durasi);
        lblSumTotal.setText(UITheme.formatRupiah(total));
        if (lblQrisNominal != null) lblQrisNominal.setText("Nominal: " + UITheme.formatRupiah(total));
        lblSumDurasi.setText(durasi + " bulan");

        try {
            LocalDate start = LocalDate.parse(txtTanggal.getText().trim());
            lblSumMulai.setText(UITheme.formatTanggal(Date.valueOf(start)));
            lblSumSampai.setText(UITheme.formatTanggal(Date.valueOf(start.plusMonths(durasi))));
        } catch (Exception e) {
            lblSumMulai.setText("-");
            lblSumSampai.setText("-");
        }
    }

    private void chooseProof() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Bukti Pembayaran");
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, JPEG, PNG, WEBP)", "jpg", "jpeg", "png", "webp"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            String err = ImageHelper.validateUploadImage(f.getAbsolutePath());
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Berkas Tidak Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            selectedFilePath = f.getAbsolutePath();
            lblFileBukti.setText(f.getName());
            lblFileBukti.setForeground(UITheme.TEXT_DARK);
        }
    }

    private void submitBooking() {
        Pengguna user = SessionManager.getInstance().getCurrentUser();
        Date tglMulai;
        try {
            tglMulai = Date.valueOf(txtTanggal.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal mulai harus YYYY-MM-DD.", "Format Tanggal Salah", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (selectedKategori == null) {
            JOptionPane.showMessageDialog(this, "Pilih kategori pembayaran terlebih dahulu (Transfer Bank, E-Wallet, atau QRIS).", "Cara Pembayaran Belum Dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedMetode == null) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu bank / e-wallet tujuan terlebih dahulu.", "Metode Pembayaran Belum Dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int durasi = (Integer) spnDurasi.getValue();

        Booking booking = new Booking();
        if (user != null) booking.setIdPengguna(user.getIdPengguna());
        booking.setKodeKamar(kamar.getKodeKamar());
        booking.setTanggalMulai(tglMulai);
        booking.setDurasi(durasi);
        booking.setIdMetode(selectedMetode.getIdMetode());

        String err = controller.ajukanBooking(user, kamar, booking, selectedFilePath, chkSetuju.isSelected());
        if (err == null) {
            JOptionPane.showMessageDialog(this,
                    "Pengajuan booking " + booking.getIdBooking() + " berhasil dikirim!\nPantau status verifikasi admin di halaman Sewa Saya.",
                    "Pengajuan Terkirim", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            if (onSuccess != null) onSuccess.run();
        } else {
            JOptionPane.showMessageDialog(this, err, "Gagal Booking", JOptionPane.ERROR_MESSAGE);
        }
    }
}
