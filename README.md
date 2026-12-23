# Thread dan Database pada Java

Aplikasi CRUD data mahasiswa dengan Java Swing dan MySQL.

## Fitur
- CRUD dengan DAO, PreparedStatement, ResultSet, dan transaksi
- Proses database di thread terpisah, GUI diperbarui lewat invokeLater
- Tombol nonaktif dan label status selama proses berjalan

## Cara Menjalankan
1. Jalankan MySQL (XAMPP).
2. Jalankan script `database.sql`.
3. Pastikan connector `.jar` di folder `lib` terbaca di Referenced Libraries.
4. Run `src/FormMahasiswa.java`.

## Screenshot

### Tampilan program
![Tampilan](screenshot/tampilan.png)

### Proses menyimpan
![Saving](screenshot/saving.png)

### Proses mengubah
![Proses ubah](screenshot/ubah.png)

### Setelah diubah
![Hasil ubah](screenshot/hasil-ubah.png)

### Log transaksi
![Log](screenshot/log.png)

## Identitas
- Nama: Muhamad Alfian Maulana
- NIM: F1D02510077