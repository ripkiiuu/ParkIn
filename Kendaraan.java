package model;
import java.time.LocalDateTime;


public abstract class Kendaraan implements Tarif {

    private static int counter = 0;     
    private String noKarcis;
    private String plat;
    private LocalDateTime waktuMasuk;


    public Kendaraan(String plat) {
        counter++;
        this.noKarcis = "PRK-" + counter;
        setPlat(plat);
        this.waktuMasuk = localDateTime.now();
    }


    public Kendaraan(String plat, LocalDateTime waktuMasuk) {
        setPlat(plat);
        this.waktuMasuk = waktuMasuk;
    }

    public abstract String getJenis();

    public int hitungTotal(long menit) {
        return hitungTarif(menit);
    }

    public int hitungTotal(long menit, boolean karcisHilang) {
        int total = hitungTotal(menit);
        if(karcisHilang) {
            total += getDenda();
        }
        return total;
    }

    public static void setCounter(int nilai) {
        counter = nilai;
    }

    public static int getCounter() {
        return counter;
    }

    public static String formatRupiah(int nominal) {
        return "Rp" + String.format("%,d", nominal).replace(',', '.');
    }

    public String getNoKarcis() {
        return noKarcis;
    }

    public void setNoKarcis(String noKarcis) {
        this.noKarcis = noKarcis;
    }

    public String getPlat() {
        return plat;
    }

    public void setPlat(String plat) {
        this.plat = plat.trim().toUpperCase();
    }

    public LocalDateTime getWaktuMasuk() {
        return waktuMasuk;
    }

    public void setWaktuMasuk(LocalDateTime waktuMasuk) {
        this.waktuMasuk = waktuMasuk;
    }
}
