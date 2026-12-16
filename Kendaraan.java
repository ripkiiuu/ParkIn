import java.time.LocalDateTime;

public abstract class Kendaraan implements Tarif {

    private String noKarcis;
    private String plat;
    private LocalDateTime waktuMasuk;

    public Kendaraan(String plat) {
        this(plat, LocalDateTime.now());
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
        if (karcisHilang) {
            total += getDenda();
        }
        return total;
    }

    protected static int hitungJam(long menit) {
        return (int) Math.max(1, (menit + 59) / 60);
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
