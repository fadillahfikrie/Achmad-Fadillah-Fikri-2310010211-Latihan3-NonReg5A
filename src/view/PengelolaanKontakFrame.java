package view;

import controller.KontakController;
import model.Kontak;
import java.io.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class PengelolaanKontakFrame extends javax.swing.JFrame {
    
    private DefaultTableModel model;
    private KontakController controller;

    public PengelolaanKontakFrame() {
        initComponents();
        controller = new KontakController();
        model = new DefaultTableModel(new String[]{"ID", "Nama", "Nomor Telepon", "Kategori"}, 0);
        tblKontak.setModel(model);
        loadContacts(); // tampilkan data dari database

        // Klik tabel → tampilkan di input
        tblKontak.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblKontakMouseClicked(evt);
            }
        });

        // Event tombol
        btnTambah.addActionListener(evt -> addContact());
        btnEdit.addActionListener(evt -> editContact());
        btnHapus.addActionListener(evt -> deleteContact());
        btnExport.addActionListener(evt -> exportContacts());
        btnImport.addActionListener(evt -> importContacts());

        // Pencarian otomatis
        txtPencariaan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String keyword = txtPencariaan.getText().trim();
                if (keyword.isEmpty()) loadContacts();
                else searchContacts(keyword);
            }
        });
    }

    // 🔹 Load semua data dari database
    private void loadContacts() {
        try {
            model.setRowCount(0);
            List<Kontak> contacts = controller.getAllContacts();
            for (Kontak c : contacts) {
                model.addRow(new Object[]{c.getId(), c.getNama(), c.getNomorTelepon(), c.getKategori()});
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    // 🔹 Cari data
    private void searchContacts(String keyword) {
        try {
            model.setRowCount(0);
            List<Kontak> contacts = controller.searchContacts(keyword);
            for (Kontak c : contacts) {
                model.addRow(new Object[]{c.getId(), c.getNama(), c.getNomorTelepon(), c.getKategori()});
            }
        } catch (SQLException e) {
            showError("Gagal mencari kontak: " + e.getMessage());
        }
    }

    // 🔹 Tambah data
    private void addContact() {
        String nama = txtNama.getText().trim();
        String nomor = txtNomorTelepon.getText().trim();
        String kategori = (String) cmbKategori.getSelectedItem();

        if (!validatePhoneNumber(nomor)) return;

        try {
            if (controller.isDuplicatePhoneNumber(nomor, null)) {
                JOptionPane.showMessageDialog(this, "Nomor ini sudah digunakan.", "Kesalahan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            controller.addContact(nama, nomor, kategori);
            JOptionPane.showMessageDialog(this, "Kontak berhasil ditambahkan!");
            loadContacts();
            clearInputFields();
        } catch (SQLException e) {
            showError("Gagal menambah kontak: " + e.getMessage());
        }
    }

    // 🔹 Edit data
    private void editContact() {
        int row = tblKontak.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kontak terlebih dahulu!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String nama = txtNama.getText().trim();
        String nomor = txtNomorTelepon.getText().trim();
        String kategori = (String) cmbKategori.getSelectedItem();

        if (!validatePhoneNumber(nomor)) return;

        try {
            if (controller.isDuplicatePhoneNumber(nomor, id)) {
                JOptionPane.showMessageDialog(this, "Nomor telepon sudah digunakan oleh kontak lain!");
                return;
            }

            controller.updateContact(id, nama, nomor, kategori);
            JOptionPane.showMessageDialog(this, "Kontak berhasil diperbarui!");
            loadContacts();
            clearInputFields();
        } catch (SQLException e) {
            showError("Gagal memperbarui kontak: " + e.getMessage());
        }
    }

    // 🔹 Hapus data
    private void deleteContact() {
        int row = tblKontak.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kontak yang akan dihapus!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String nama = model.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this, "Hapus kontak \"" + nama + "\" ?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.deleteContact(id);
                JOptionPane.showMessageDialog(this, "Kontak berhasil dihapus!");
                loadContacts();
                clearInputFields();
            } catch (SQLException e) {
                showError("Gagal menghapus kontak: " + e.getMessage());
            }
        }
    }

    // 🔹 Export ke CSV
    private void exportContacts() {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Simpan file CSV");
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                if (!file.getName().endsWith(".csv")) {
                    file = new File(file.getAbsolutePath() + ".csv");
                }

                try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                    bw.write("id,nama,nomor_telepon,kategori");
                    bw.newLine();
                    for (int i = 0; i < model.getRowCount(); i++) {
                        bw.write(model.getValueAt(i, 0) + "," +
                                 model.getValueAt(i, 1) + "," +
                                 model.getValueAt(i, 2) + "," +
                                 model.getValueAt(i, 3));
                        bw.newLine();
                    }
                }
                JOptionPane.showMessageDialog(this, "Data berhasil diexport ke: " + file.getAbsolutePath());
            }
        } catch (IOException e) {
            showError("Gagal export data: " + e.getMessage());
        }
    }

    // 🔹 Import dari CSV
    private void importContacts() {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Pilih file CSV untuk diimport");
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();

                try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                    String line;
                    br.readLine(); // skip header
                    while ((line = br.readLine()) != null) {
                        String[] data = line.split(",");
                        if (data.length == 4) {
                            String nama = data[1];
                            String nomor = data[2];
                            String kategori = data[3];
                            if (!controller.isDuplicatePhoneNumber(nomor, null)) {
                                controller.addContact(nama, nomor, kategori);
                            }
                        }
                    }
                }
                JOptionPane.showMessageDialog(this, "Data berhasil diimport!");
                loadContacts();
            }
        } catch (IOException | SQLException e) {
            showError("Gagal import data: " + e.getMessage());
        }
    }

    // 🔹 Saat klik tabel
    private void tblKontakMouseClicked(java.awt.event.MouseEvent evt) {
        int row = tblKontak.getSelectedRow();
        if (row != -1) {
            txtNama.setText(model.getValueAt(row, 1).toString());
            txtNomorTelepon.setText(model.getValueAt(row, 2).toString());
            cmbKategori.setSelectedItem(model.getValueAt(row, 3).toString());
        }
    }

    // 🔹 Validasi nomor telepon
    private boolean validatePhoneNumber(String phoneNumber) {
        if (phoneNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nomor telepon tidak boleh kosong!");
            return false;
        }
        if (!phoneNumber.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Nomor telepon hanya boleh berisi angka!");
            return false;
        }
        return true;
    }

    private void clearInputFields() {
        txtNama.setText("");
        txtNomorTelepon.setText("");
        cmbKategori.setSelectedIndex(0);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblJudul = new javax.swing.JLabel();
        lblNama = new javax.swing.JLabel();
        lblNomor = new javax.swing.JLabel();
        lblKategori = new javax.swing.JLabel();
        lblCari = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        txtNomorTelepon = new javax.swing.JTextField();
        txtPencariaan = new javax.swing.JTextField();
        cmbKategori = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblKontak = new javax.swing.JTable();
        btnTambah = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnExport = new javax.swing.JButton();
        btnImport = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblJudul.setFont(new java.awt.Font("Times New Roman", 0, 11)); // NOI18N
        lblJudul.setText("Aplikasi Pengelolaan Kontak");

        lblNama.setText("Nama Kontak");

        lblNomor.setText("Nomor Telepon");

        lblKategori.setText("Kategori");

        lblCari.setText("Pencarian");
        lblCari.setToolTipText("");

        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Keluarga", "Teman", "Kantor" }));

        tblKontak.setFont(new java.awt.Font("Times New Roman", 0, 11)); // NOI18N
        tblKontak.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblKontak);

        btnTambah.setText("Tambah");
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });

        btnEdit.setText("Edit");

        btnHapus.setText("Hapus");

        btnExport.setText("Export");

        btnImport.setText("Import");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnExport)
                        .addGap(18, 18, 18)
                        .addComponent(btnImport))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 481, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNomor)
                            .addComponent(lblKategori)
                            .addComponent(lblCari)
                            .addComponent(lblNama))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtNama)
                            .addComponent(txtNomorTelepon)
                            .addComponent(txtPencariaan)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblJudul)
                .addGap(184, 184, 184))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudul, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNama)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNomor)
                    .addComponent(txtNomorTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKategori)
                    .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnEdit)
                    .addComponent(btnHapus))
                .addGap(19, 19, 19)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCari)
                    .addComponent(txtPencariaan, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(37, 37, 37)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 343, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnImport)
                    .addComponent(btnExport))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
       addContact();
    }//GEN-LAST:event_btnTambahActionPerformed


    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PengelolaanKontakFrame().setVisible(true);
            }
        });
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnImport;
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKategori;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblNomor;
    private javax.swing.JTable tblKontak;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNomorTelepon;
    private javax.swing.JTextField txtPencariaan;
    // End of variables declaration//GEN-END:variables
}
