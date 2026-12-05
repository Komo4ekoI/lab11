package it.unibo.oop.reactivegui03;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import it.unibo.oop.JFrameUtil;

import java.io.Serial;
import java.io.Serializable;

/**
 * Second example of reactive GUI.
 */
public final class AnotherConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(AnotherConcurrentGUI.class);
    private static final int DEADLINE_TIME_MILLS = 10 * 1000;

    /** Count display count. */
    private final JLabel display = new JLabel();
    /** Worker agent. */
    private final Agent agent = new Agent();
    /** Stop button. */
    private final JButton stop = new JButton("stop");
    /** Set counter to UP button. */
    private final JButton up = new JButton("up");
    /** Set counter to DOWN button. */
    private final JButton down = new JButton("down");

    /**
     * Asyncron up-down counter GUI.
     */
    public AnotherConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel panel = new JPanel();
        panel.add(display);
        // Init buttons
        panel.add(stop);
        panel.add(up);
        panel.add(down);
        // Set visibility
        this.getContentPane().add(panel);
        this.setVisible(true);
        // Action listeners
        stop.addActionListener(e -> stopCounter());
        up.addActionListener(e -> agent.goUp());
        down.addActionListener(e -> agent.goDown());
        new Thread(agent).start();
        new Thread(() -> {
            try {
                Thread.sleep(DEADLINE_TIME_MILLS);
            } catch (final InterruptedException e) {
                LOGGER.error(e.getMessage(), e);
            }
            stopCounter();
        }).start();
    }

    private void stopCounter() {
        agent.stopCounter();
        stop.setEnabled(false);
        up.setEnabled(false);
        down.setEnabled(false);
    }

    private final class Agent implements Runnable, Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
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
