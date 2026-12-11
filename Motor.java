import java.time.LocalDateTime;

public class Motor extends Kendaraan {

    private static final int TARIF_JAM_PERTAMA = 2000;
    private static final int TARIF_PER_JAM = 1000;
    private static final int DENDA = 10000;

    public Motor(String plat) {
        super(plat);
    }

    public Motor(String plat, LocalDateTime waktuMasuk) {
        super(plat, waktuMasuk);
    }

    @Override
    public String getJenis() {
        return "MOTOR";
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
