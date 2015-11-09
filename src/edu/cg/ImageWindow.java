/*
 * This class displays an image in a new window and allows to save it as a PNG file.
 */

package edu.cg;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

@SuppressWarnings("serial")
public class ImageWindow extends JFrame {

    private final ImagePanel panelImage;
    private final Timer resizeTimer;
    private BufferedImage img;
    private JPanel contentPane;
    private boolean initialized;
    private SwingWorker<BufferedImage, Void> activeWorker;

    /**
     * Create the window.
     */
    public ImageWindow(BufferedImage img, String title) {
        this.img = img;

        setTitle(title);
        Image appIcon = MainWindow.loadAppIcon();
        if (appIcon != null) {
            setIconImage(appIcon);
        }
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(new BorderLayout(0, 0));

        JButton btnSaveAs = new JButton("Save as...");
        btnSaveAs.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                int ret = fileChooser.showSaveDialog(ImageWindow.this);
                if (ret == JFileChooser.APPROVE_OPTION)
                    save(fileChooser.getSelectedFile());
            }
        });
        contentPane.add(btnSaveAs, BorderLayout.NORTH);

        panelImage = new ImagePanel();
        contentPane.add(panelImage, BorderLayout.CENTER);

        pack();
        initialized = true;

        /**
         * BONUS: debounced dynamic retargeting when the user resizes the window.
         */
        resizeTimer = new Timer(150, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                retargetToPanelSize();
            }
        });
        resizeTimer.setRepeats(false);

        addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent evt) {
                if (!initialized) {
                    return;
                }
                resizeTimer.restart();
            }
        });
    }

    private void retargetToPanelSize() {
        final int targetWidth = panelImage.getWidth();
        final int targetHeight = panelImage.getHeight();
        final BufferedImage currentImg = this.img;
        if (currentImg == null || targetWidth <= 2 || targetHeight <= 2) {
            return;
        }
        if (targetWidth == currentImg.getWidth() && targetHeight == currentImg.getHeight()) {
            return;
        }

        if (activeWorker != null && !activeWorker.isDone()) {
            activeWorker.cancel(true);
        }

        activeWorker = new SwingWorker<BufferedImage, Void>() {
            @Override
            protected BufferedImage doInBackground() {
                BufferedImage resized = currentImg;
                if (targetWidth != resized.getWidth()) {
                    resized = ImageProc.retargetHorizontal(resized, targetWidth);
                }
                if (targetHeight != resized.getHeight()) {
                    resized = ImageProc.retargetVertical(resized, targetHeight);
                }
                return resized;
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return;
                }
                try {
                    BufferedImage result = get();
                    if (result != null) {
                        ImageWindow.this.img = result;
                        panelImage.repaint();
                    }
                } catch (Exception ignored) {
                    // Ignore interrupted or cancelled resize operations.
                }
            }
        };
        activeWorker.execute();
    }

    private void save(File file) {
        try {
            ImageIO.write(img, "png", file);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Can't save file!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class ImagePanel extends JPanel {
        public ImagePanel() {
            setPreferredSize(new Dimension(img.getWidth(), img.getHeight()));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (img != null) {
                g.drawImage(img, 0, 0, null);
            }
        }
    }
}
