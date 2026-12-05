package it.unibo.oop.reactivegui02;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import it.unibo.oop.JFrameUtil;

import java.io.Serial;

/**
 * Second example of reactive GUI.
 */
public final class ConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(ConcurrentGUI.class);
    private final JLabel display = new JLabel();

    /**
     * Asyncron up-down counter GUI.
     */
    public ConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel panel = new JPanel();
        panel.add(display);
        // Init buttons
        final JButton stop = new JButton("stop");
        panel.add(stop);
        final JButton up = new JButton("up");
        panel.add(up);
        final JButton down = new JButton("down");
        panel.add(down);
        // Set visibility
        this.getContentPane().add(panel);
        this.setVisible(true);
        // Setup thread agent
        final Agent agent = new Agent();
        // Action listeners
        stop.addActionListener(e -> {
            agent.stopCounter();
            stop.setEnabled(false);
            up.setEnabled(false);
            down.setEnabled(false);
        });
        up.addActionListener(e -> agent.goUp());
        down.addActionListener(e -> agent.goDown());
        new Thread(agent).start();
    }

    private final class Agent implements Runnable {
        private volatile boolean stop;
        private volatile int stepIndex = 1;
        private int counter;

        @Override
        public void run() {
            while (!stop) {
                    counter += stepIndex;
                    SwingUtilities.invokeLater(() -> display.setText(Integer.toString(counter)));
                try {
                    Thread.sleep(100);
                } catch (final InterruptedException e) {
                    LOGGER.error(e.getMessage(), e);
                } 
            }
        }

        void stopCounter() {
            stop = true;
        }

        void goUp() {
            stepIndex = 1;
        }

        void goDown() {
            stepIndex = -1;
        }
    }
}
