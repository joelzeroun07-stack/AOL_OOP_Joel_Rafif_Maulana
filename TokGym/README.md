# TokGym — Simple MVP

Aplikasi desktop Java OOP (Swing + SQLite) untuk reservasi kelas gym berbasis token.

## Fitur MVP
1. **Registrasi Member** — tambah member (ID otomatis, WhatsApp unik, saldo awal `0`) & tabel member.
2. **Beli Token (Top-Up)** — tambah saldo token member dan catat riwayat `TOPUP`.
3. **Tambah Kelas** — tambah kelas gym (ID otomatis, nama kelas, biaya token) & tabel kelas.
4. **Redeem Token (Daftar Kelas)** — tukar token untuk mengikuti kelas dan catat riwayat `REDEEM`.
5. **Validasi Token Habis** — menolak redeem dan menampilkan dialog `Token tidak cukup!` jika saldo kurang.

## Penerapan 4 Pilar OOP
- **Encapsulation**: atribut `private` + validasi pada `Member`, `GymClass`, `TokenTransaction`.
- **Abstraction**: `TokenTransaction` adalah `abstract class` dengan method abstrak `getTransactionType()`, `getDescription()`.
- **Inheritance**: `TopUpTransaction` dan `RedeemTransaction` mewarisi `TokenTransaction`.
- **Polymorphism**: `DatabaseManager.getTransactions()` mengembalikan `List<TokenTransaction>`, dan `HistoryPanel` memanggil method transaksi secara polimorfik.

## Cara Menjalankan
### Opsi 1: Double-click / terminal
Jalankan `run.bat` dari dalam folder `TokGym/`. File database `database/tok_gym.db` akan dibuat otomatis saat aplikasi pertama kali dijalankan.

### Opsi 2: Manual
```powershell
cd "D:\AOL OOP\TokGym"
javac -encoding UTF-8 -cp "lib\sqlite-jdbc.jar" -d bin src\Main.java src\model\*.java src\db\*.java src\service\*.java src\view\*.java
java -cp "bin;lib\sqlite-jdbc.jar" Main
```

### Opsi 3: VS Code
Buka folder `D:\AOL OOP\TokGym` di VS Code (file `.vscode/settings.json` sudah dikonfigurasi agar `lib\sqlite-jdbc.jar` otomatis terbaca), lalu jalankan `Main.java`.