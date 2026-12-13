package model;

import java.sql.Date;

public class Kehadiran {

    private int idKehadiran;
    private int idPendaftaran;
    private int pertemuan;
    private Date tanggal;
    private String status;
    private String keterangan;

    // hasil join, hanya untuk ditampilkan di tabel
    private String namaPeserta;
    private String namaKelas;

    public int getIdKehadiran() { return idKehadiran; }
    public void setIdKehadiran(int idKehadiran) { this.idKehadiran = idKehadiran; }

    public int getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(int idPendaftaran) { this.idPendaftaran = idPendaftaran; }

    public int getPertemuan() { return pertemuan; }
    public void setPertemuan(int pertemuan) { this.pertemuan = pertemuan; }

    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getNamaPeserta() { return namaPeserta; }
    public void setNamaPeserta(String namaPeserta) { this.namaPeserta = namaPeserta; }

    public String getNamaKelas() { return namaKelas; }
    public void setNamaKelas(String namaKelas) { this.namaKelas = namaKelas; }
}