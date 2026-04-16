package game;

import javax.swing.Timer;
import java.awt.event.ActionListener;

public class GameLoop {
    private Timer timer;

    public void start(int delay, ActionListener action) {
        timer = new Timer(delay, action);
        timer.start();
    }

    public void stop() {
        if (timer != null) {
            timer.stop();
        }
    }

    public boolean isRunning() {
        return timer != null && timer.isRunning();
    }
}
