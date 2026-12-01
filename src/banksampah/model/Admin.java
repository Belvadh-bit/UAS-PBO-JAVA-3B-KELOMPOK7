package banksampah.model;

/**
 * ENCAPSULATION: akun admin / petugas bank sampah.
 * Hash password hanya dipakai untuk verifikasi login dan tidak ditampilkan di UI.
 */
public class Admin {

    private int id;
    private String username;
    private String namaLengkap;
    private String salt;
    private String passwordHash;

    public Admin(String username, String namaLengkap) {
        setUsername(username);
        setNamaLengkap(namaLengkap);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        this.username = username.trim();
    }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama admin tidak boleh kosong.");
        }
        this.namaLengkap = namaLengkap.trim();
    }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    /** Huruf pertama nama untuk avatar. */
    public String getInisial() {
        return namaLengkap.substring(0, 1).toUpperCase();
    }
}
