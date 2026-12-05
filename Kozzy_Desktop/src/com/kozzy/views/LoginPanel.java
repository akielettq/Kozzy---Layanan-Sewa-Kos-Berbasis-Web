package com.kozzy.views;

import com.kozzy.config.UITheme;
import com.kozzy.controllers.AuthController;

import javax.swing.*;
import java.awt.*;

/**
 * LoginPanel: Form Masuk dan Daftar 3-Bagian (Data Akun, Data Diri, Data Wali) selaras dengan Kozzy_PHP/login.php.
 */
public class LoginPanel extends JPanel {
    public interface LoginCallback {
        void onLoginSuccess();
    }

    private final LoginCallback callback;
    private final AuthController controller = new AuthController();

    private JTextField txtLoginEmail;
    private JPasswordField txtLoginPass;

    private JTextField txtRegNama, txtRegEmail, txtRegTelp, txtRegAsal, txtRegInstansi, txtRegWali, txtRegHpWali;
    private JPasswordField txtRegPass, txtRegPass2;
    private JRadioButton rbLaki, rbPerempuan;
    private JComboBox<String> cmbStatus;

    public LoginPanel(LoginCallback callback) {
        this.callback = callback;
        setLayout(new GridBagLayout());
        setOpaque(false);
        initUI();
    }

    private void initUI() {
        JPanel card = UITheme.createCardPanel(24);
        card.setLayout(new BorderLayout(0, 14));
        card.setPreferredSize(new Dimension(820, 640));
        card.setMinimumSize(new Dimension(700, 560));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel("Masuk atau Buat Akun Kozzy");
        lblTitle.setFont(UITheme.FONT_HEADER);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(lblTitle);

        JLabel lblSub = new JLabel("Daftar sekali dengan data diri lengkap, lalu booking kamar kapan saja.");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(lblSub);
        card.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BODY_BOLD);
        tabs.addTab("Masuk", createLoginTab());
        tabs.addTab("Daftar Akun Baru", createRegisterTab());
        card.add(tabs, BorderLayout.CENTER);

        add(card);
    }

    private JPanel createLoginTab() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.BG_CARD);

        JPanel p = new JPanel();
        p.setBackground(UITheme.BG_CARD);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(460, 290));
        p.setBorder(BorderFactory.createEmptyBorder(20, 16, 16, 16));

        p.add(label("Email"));
        p.add(Box.createVerticalStrut(4));
        txtLoginEmail = new JTextField();
        txtLoginEmail.setFont(UITheme.FONT_BODY);
        txtLoginEmail.putClientProperty("JTextField.placeholderText", "nama@email.com");
        txtLoginEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtLoginEmail.setPreferredSize(new Dimension(420, 38));
        txtLoginEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(txtLoginEmail);
        p.add(Box.createVerticalStrut(14));

        p.add(label("Password"));
        p.add(Box.createVerticalStrut(4));
        txtLoginPass = new JPasswordField();
        txtLoginPass.setFont(UITheme.FONT_BODY);
        txtLoginPass.putClientProperty("JTextField.placeholderText", "Masukkan password");
        txtLoginPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtLoginPass.setPreferredSize(new Dimension(420, 38));
        txtLoginPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtLoginPass.addActionListener(e -> doLogin());
        p.add(txtLoginPass);
        p.add(Box.createVerticalStrut(22));

        JButton btnMasuk = UITheme.createPrimaryButton("Masuk →");
        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnMasuk.setPreferredSize(new Dimension(420, 40));
        btnMasuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnMasuk.addActionListener(e -> doLogin());
        p.add(btnMasuk);
        p.add(Box.createVerticalStrut(14));

        JLabel lblLupa = new JLabel("<html>Lupa password? Hubungi admin melalui WhatsApp 0896-6132-7050<br>untuk reset password sementara.</html>");
        lblLupa.setFont(UITheme.FONT_SMALL);
        lblLupa.setForeground(UITheme.TEXT_MUTED);
        lblLupa.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lblLupa);

        wrapper.add(p);
        return wrapper;
    }

    private JScrollPane createRegisterTab() {
        JPanel p = new JPanel();
        p.setBackground(UITheme.BG_CARD);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(18, 24, 22, 24));

        p.add(sectionTitle("1. Data Akun"));
        p.add(Box.createVerticalStrut(8));

        JPanel rowAkun1 = new JPanel(new GridLayout(1, 2, 16, 0));
        rowAkun1.setOpaque(false);
        rowAkun1.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowAkun1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        txtRegNama = styleInput(new JTextField());
        txtRegNama.putClientProperty("JTextField.placeholderText", "Nama sesuai identitas");
        txtRegEmail = styleInput(new JTextField());
        txtRegEmail.putClientProperty("JTextField.placeholderText", "nama@email.com");
        rowAkun1.add(wrapField("Nama Lengkap", txtRegNama));
        rowAkun1.add(wrapField("Email", txtRegEmail));
        p.add(rowAkun1);
        p.add(Box.createVerticalStrut(10));

        JPanel passRow = new JPanel(new GridLayout(1, 2, 16, 0));
        passRow.setOpaque(false);
        passRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        txtRegPass = styleInput(new JPasswordField());
        txtRegPass2 = styleInput(new JPasswordField());
        passRow.add(wrapField("Password (min. 6 karakter)", txtRegPass));
        passRow.add(wrapField("Ulangi Password", txtRegPass2));
        p.add(passRow);
        p.add(Box.createVerticalStrut(6));

        char defaultEcho = txtRegPass.getEchoChar();
        JCheckBox chkShow = new JCheckBox("Tampilkan password");
        chkShow.setOpaque(false);
        chkShow.setFont(UITheme.FONT_SMALL);
        chkShow.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkShow.addActionListener(e -> {
            char c = chkShow.isSelected() ? (char) 0 : defaultEcho;
            txtRegPass.setEchoChar(c);
            txtRegPass2.setEchoChar(c);
        });
        p.add(chkShow);
        p.add(Box.createVerticalStrut(14));

        p.add(sectionTitle("2. Data Diri (Menentukan tipe kos yang bisa dipesan)"));
        p.add(Box.createVerticalStrut(6));
        JPanel jkRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        jkRow.setOpaque(false);
        jkRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        rbLaki = new JRadioButton("Laki-laki (Kos Putra)", true);
        rbPerempuan = new JRadioButton("Perempuan (Kos Putri)");
        rbLaki.setFont(UITheme.FONT_BODY);
        rbPerempuan.setFont(UITheme.FONT_BODY);
        rbLaki.setOpaque(false);
        rbPerempuan.setOpaque(false);
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbLaki); bg.add(rbPerempuan);
        jkRow.add(rbLaki); jkRow.add(rbPerempuan);
        p.add(jkRow);
        p.add(Box.createVerticalStrut(8));

        JPanel rowDiri = new JPanel(new GridLayout(2, 2, 16, 10));
        rowDiri.setOpaque(false);
        rowDiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowDiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 134));
        txtRegTelp = styleInput(new JTextField());
        txtRegTelp.putClientProperty("JTextField.placeholderText", "08xxxxxxxxxx");
        txtRegAsal = styleInput(new JTextField());
        txtRegAsal.putClientProperty("JTextField.placeholderText", "Kota, Provinsi");
        cmbStatus = new JComboBox<>(new String[]{"mahasiswa", "pekerja", "lainnya"});
        cmbStatus.setFont(UITheme.FONT_BODY);
        cmbStatus.setPreferredSize(new Dimension(0, 36));
        txtRegInstansi = styleInput(new JTextField());
        txtRegInstansi.putClientProperty("JTextField.placeholderText", "Nama kampus / perusahaan");
        rowDiri.add(wrapField("No. WhatsApp (08xx)", txtRegTelp));
        rowDiri.add(wrapField("Asal Daerah", txtRegAsal));
        rowDiri.add(wrapField("Status Penghuni", cmbStatus));
        rowDiri.add(wrapField("Kampus / Tempat Kerja", txtRegInstansi));
        p.add(rowDiri);
        p.add(Box.createVerticalStrut(14));

        p.add(sectionTitle("3. Data Wali (Kontak Darurat)"));
        p.add(Box.createVerticalStrut(8));
        JPanel rowWali = new JPanel(new GridLayout(1, 2, 16, 0));
        rowWali.setOpaque(false);
        rowWali.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowWali.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        txtRegWali = styleInput(new JTextField());
        txtRegWali.putClientProperty("JTextField.placeholderText", "Nama orang tua / wali");
        txtRegHpWali = styleInput(new JTextField());
        txtRegHpWali.putClientProperty("JTextField.placeholderText", "08xxxxxxxxxx");
        rowWali.add(wrapField("Nama Wali", txtRegWali));
        rowWali.add(wrapField("No. HP Wali (08xx)", txtRegHpWali));
        p.add(rowWali);
        p.add(Box.createVerticalStrut(16));

        JButton btnDaftar = UITheme.createPrimaryButton("Buat Akun →");
        btnDaftar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnDaftar.setPreferredSize(new Dimension(0, 42));
        btnDaftar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDaftar.addActionListener(e -> doRegister());
        p.add(btnDaftar);

        JScrollPane scroll = new JScrollPane(p);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private <T extends JTextField> T styleInput(T f) {
        f.setFont(UITheme.FONT_BODY);
        f.setPreferredSize(new Dimension(0, 36));
        return f;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_BODY_BOLD);
        l.setForeground(UITheme.PRIMARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD));
        l.setForeground(UITheme.TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel wrapField(String title, JComponent comp) {
        JPanel box = new JPanel(new BorderLayout(0, 5));
        box.setOpaque(false);
        box.setPreferredSize(new Dimension(0, 62));
        box.add(label(title), BorderLayout.NORTH);
        box.add(comp, BorderLayout.CENTER);
        return box;
    }

    private void doLogin() {
        String email = txtLoginEmail.getText().trim();
        String pass = new String(txtLoginPass.getPassword()).trim();
        if (email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email dan password wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (controller.login(email, pass)) {
            if (callback != null) callback.onLoginSuccess();
        } else {
            JOptionPane.showMessageDialog(this, "Email atau password salah.", "Gagal Masuk", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doRegister() {
        String jk = rbPerempuan.isSelected() ? "P" : "L";
        String err = controller.register(
                txtRegNama.getText(),
                txtRegEmail.getText(),
                new String(txtRegPass.getPassword()),
                new String(txtRegPass2.getPassword()),
                txtRegTelp.getText(),
                jk,
                txtRegAsal.getText(),
                String.valueOf(cmbStatus.getSelectedItem()),
                txtRegInstansi.getText(),
                txtRegWali.getText(),
                txtRegHpWali.getText()
        );
        if (err == null) {
            JOptionPane.showMessageDialog(this, "Pendaftaran berhasil! Selamat datang di Kozzy.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            if (callback != null) callback.onLoginSuccess();
        } else {
            JOptionPane.showMessageDialog(this, err, "Pendaftaran Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }
}
