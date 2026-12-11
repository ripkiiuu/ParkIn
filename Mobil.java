import java.time.LocalDateTime;

public class Mobil extends Kendaraan {

    private static final int TARIF_JAM_PERTAMA = 5000;
    private static final int TARIF_PER_JAM = 3000;
    private static final int DENDA = 25000;

    public Mobil(String plat) {
        super(plat);
    }

    public Mobil(String plat, LocalDateTime waktuMasuk) {
        super(plat, waktuMasuk);
    }

    @Override
    public String getJenis() {
        return "MOBIL";
    }

    @Override
    public int hitungTarif(long menit) {
        long jam = (menit + 59) / 60;
        if (jam < 1) {
            jam = 1;
        }
        return (int) (TARIF_JAM_PERTAMA + (jam - 1) * TARIF_PER_JAM);
    }

    @Override
    public int getDenda() {
        return DENDA;
    }
}
