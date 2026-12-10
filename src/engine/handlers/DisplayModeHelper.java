package engine.handlers;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.Window;

public class DisplayModeHelper {

    public static void applyDisplayMode(JPanel canvas, boolean fullscreenTarget) {
        SwingUtilities.invokeLater(() -> {
            Window top = SwingUtilities.getWindowAncestor(canvas);
            if (!(top instanceof JFrame)) return;

            JFrame frame = (JFrame) top;
            GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();

            if (fullscreenTarget) {
                frame.dispose();
                frame.setUndecorated(true);
                frame.setResizable(false);

                if (gd.isFullScreenSupported()) {
                    gd.setFullScreenWindow(frame);
                } else {
                    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                    frame.setBounds(0, 0, screenSize.width, screenSize.height);
                    frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
                    frame.setVisible(true);
                }
            } else {
                boolean wasUndecorated = frame.isUndecorated();
                if (gd.getFullScreenWindow() == frame) {
                    gd.setFullScreenWindow(null);
                }
                if (wasUndecorated) {
                    frame.dispose();
                    frame.setUndecorated(false);
                }
                frame.setResizable(true);
                frame.setMinimumSize(new Dimension(960, 540));
                frame.setExtendedState(JFrame.NORMAL);

                canvas.setPreferredSize(new Dimension(1280, 720));
                frame.pack();
                frame.setLocationRelativeTo(null);
                if (!frame.isVisible()) {
                    frame.setVisible(true);
                }
            }

            canvas.revalidate();
            canvas.repaint();
            canvas.requestFocusInWindow();
        });
    }
}
