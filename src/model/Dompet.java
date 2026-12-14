package model;
import exception.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author Sofwan
 */

/**
 * Tempat menyimpan uang (Tunai, Bank, E-Wallet). Memiliki daftar transaksi (agregasi):
 * transaksi tetap ada walau dompet tidak lagi dipakai oleh objek lain.
 */

public class Dompet {

    private long id;
    private String nama;
    private long saldo;
    private final List<Transaksi> riwayat = new ArrayList<>();

    public Dompet(long id, String nama, long saldoAwal) throws DataTidakValidException {
        if (nama == null || nama.isBlank()) {
            throw new DataTidakValidException("Nama dompet tidak boleh kosong.");
        }
        if (saldoAwal < 0) {
            throw new DataTidakValidException("Saldo awal tidak boleh negatif.");
        }
        this.id = id;
        this.nama = nama.trim();
        this.saldo = saldoAwal;
    }

    /** Overloading: dompet baru yang belum punya id. */
    public Dompet(String nama, long saldoAwal) throws DataTidakValidException {
        this(0, nama, saldoAwal);
    }

    /**
        * Menerapkan transaksi ke saldo dompet. Perubahan baru dilakukan setelah dipastikan saldo tidak
        * menjadi negatif, sehingga bila gagal keadaan dompet tidak berubah.
        *
        * @param transaksi transaksi yang dampaknya dihitung lewat {@code hitungDampakSaldo()} (polimorfisme)
        * @throws SaldoTidakCukupException bila saldo setelah transaksi akan kurang dari nol
    */
    public void terapkan(Transaksi transaksi) throws SaldoTidakCukupException {
        long dampak = transaksi.hitungDampakSaldo();
        if (saldo + dampak < 0) {
            throw new SaldoTidakCukupException(nama, saldo, -dampak);
        }
        saldo += dampak;
        riwayat.add(transaksi);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }
    
    public void setNama(String nama) throws DataTidakValidException {
        if (nama == null || nama.isBlank()) {
            throw new DataTidakValidException("Nama dompet tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public long getSaldo() {
        return saldo;
    }

    /** Daftar hanya-baca; perubahan harus lewat {@link #terapkan(Transaksi)}. */
    public List<Transaksi> getRiwayat() {
        return Collections.unmodifiableList(riwayat);
    }

    @Override
    public String toString() {
        return nama;
    }
}
