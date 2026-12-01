package model;

public class User {
    private final int idUser;
    private final String username;
    private final String role;
    private final boolean aktif;

    private String namaLengkap;
    private String email;
    private String noHp;
    private String foto;

    public User(int idUser, String username, String role, boolean aktif) {
        this(idUser, username, role, aktif, null, null, null, null);
    }

    public User(int idUser, String username, String role, boolean aktif,
                String namaLengkap, String email, String noHp, String foto) {
        this.idUser = idUser;
        this.username = username;
        this.role = role;
        this.aktif = aktif;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.noHp = noHp;
        this.foto = foto;
    }

    public int getIdUser() { return idUser; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isAktif() { return aktif; }
    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }
    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
}