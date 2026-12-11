import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

public class JamThread extends Thread {

    private final JLabel lblJam;
    private final Runnable updateDurasi;
    private volatile boolean berjalan = true;

    public JamThread(JLabel lblJam, Runnable updateDurasi) {
        this.lblJam = lblJam;
        this.updateDurasi = updateDurasi;
        setDaemon(true);
    }

    @Override
    public void run() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm:ss");
        while (berjalan) {
            String jam = LocalTime.now().format(format);
            SwingUtilities.invokeLater(() -> {
                lblJam.setText(jam);
                if (updateDurasi != null) {
                    updateDurasi.run();
                }
            });
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    public void berhenti() {
        berjalan = false;
        interrupt();
    }
}
