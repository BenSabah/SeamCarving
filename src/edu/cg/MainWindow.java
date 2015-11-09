/*
 * This is the main application window.
 */

package edu.cg;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.EtchedBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

@SuppressWarnings("serial")
public class MainWindow extends JFrame {

    private final List<JButton> operationButtons = new ArrayList<JButton>();
    private BufferedImage img;
    private StringBuilder imgTitle;
    private JPanel contentPane;
    private JTextField txtFilename;
    private JFormattedTextField txtRetargetHeight;
    private JFormattedTextField txtRetargetWidth;
    private JTextArea txtStatus;

    /**
     * Create the frame.
     */
    public MainWindow() {
        // Fix the program ugly look.
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }

        setTitle("ex1: Image Processing Application");
        Image appIcon = loadAppIcon();
        if (appIcon != null) {
            setIconImage(appIcon);
        }
        // The following line makes sure that all application threads are
        // terminated when this window is closed.
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(new BorderLayout(0, 0));

        // Upper panel
        JPanel panelFileSelection = new JPanel();
        panelFileSelection.setBorder(new EtchedBorder(EtchedBorder.LOWERED, null, null));
        contentPane.add(panelFileSelection, BorderLayout.NORTH);
        panelFileSelection.setLayout(new BoxLayout(panelFileSelection, BoxLayout.X_AXIS));

        txtFilename = new JTextField();
        txtFilename.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                open(txtFilename.getText());
            }
        });
        panelFileSelection.add(txtFilename);
        txtFilename.setColumns(40);

        JButton btnBrowse = new JButton("Browse...");
        btnBrowse.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent arg0) {
                JFileChooser fileChooser = new JFileChooser();
                int ret = fileChooser.showOpenDialog(MainWindow.this);
                if (ret == JFileChooser.APPROVE_OPTION) {
                    String filename = fileChooser.getSelectedFile().getPath();
                    txtFilename.setText(filename);
                    open(filename);
                }
            }
        });
        panelFileSelection.add(btnBrowse);

        JButton btnReload = new JButton("Reset to original");
        btnReload.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                open(txtFilename.getText());
            }
        });
        panelFileSelection.add(btnReload);

        JPanel panelOperations = new JPanel();
        contentPane.add(panelOperations, BorderLayout.CENTER);
        panelOperations.setLayout(new GridLayout(0, 1, 0, 0));

        // Retarget horizontal
        JPanel panelRetargetH = new JPanel();
        panelRetargetH.setBorder(new EtchedBorder(EtchedBorder.LOWERED, null, null));
        panelOperations.add(panelRetargetH);
        panelRetargetH.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));

        JButton btnRetargetH = new JButton("Retarget Horizontal");
        btnRetargetH.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final int width = getTargetDimension(txtRetargetWidth);
                if (width <= 0) {
                    return;
                }
                final BufferedImage source = MainWindow.this.img;
                runImageTask("RetargetH(w=[" + width + "])", "Error in Horizontal Retargeting!",
                        new Callable<BufferedImage>() {
                            public BufferedImage call() {
                                return ImageProc.retargetHorizontal(source, width);
                            }
                        });
            }
        });
        btnRetargetH.setEnabled(false);
        panelRetargetH.add(btnRetargetH);
        operationButtons.add(btnRetargetH);

        JButton btnShowSeamsH = new JButton("Show seams");
        btnShowSeamsH.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final int width = getTargetDimension(txtRetargetWidth);
                if (width <= 0) {
                    return;
                }
                final BufferedImage source = MainWindow.this.img;
                runImageTask("ShowSeamsH(w=[" + width + "])", "Error Showing Horizontal Seams!",
                        new Callable<BufferedImage>() {
                            public BufferedImage call() {
                                return ImageProc.showSeamsHorizontal(source, width);
                            }
                        });
            }
        });
        btnShowSeamsH.setEnabled(false);
        panelRetargetH.add(btnShowSeamsH);
        operationButtons.add(btnShowSeamsH);

        JLabel lblRetargetWidth = new JLabel("Width:");
        panelRetargetH.add(lblRetargetWidth);

        txtRetargetWidth = new JFormattedTextField(Integer.valueOf(640));
        txtRetargetWidth.setColumns(5);
        panelRetargetH.add(txtRetargetWidth);

        // Retarget vertical
        JPanel panelRetargetV = new JPanel();
        panelRetargetV.setBorder(new EtchedBorder(EtchedBorder.LOWERED, null, null));
        panelOperations.add(panelRetargetV);
        panelRetargetV.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));

        JButton btnRetargetV = new JButton("Retarget Vertical");
        btnRetargetV.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final int height = getTargetDimension(txtRetargetHeight);
                if (height <= 0) {
                    return;
                }
                final BufferedImage source = MainWindow.this.img;
                runImageTask("RetargetV(h=[" + height + "])", "Error in Vertical Retargeting!",
                        new Callable<BufferedImage>() {
                            public BufferedImage call() {
                                return ImageProc.retargetVertical(source, height);
                            }
                        });
            }
        });
        btnRetargetV.setEnabled(false);
        panelRetargetV.add(btnRetargetV);
        operationButtons.add(btnRetargetV);

        JButton btnShowSeamsV = new JButton("Show seams");
        btnShowSeamsV.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final int height = getTargetDimension(txtRetargetHeight);
                if (height <= 0) {
                    return;
                }
                final BufferedImage source = MainWindow.this.img;
                runImageTask("ShowSeamsV(h=[" + height + "])", "Error Showing Vertical Seams!",
                        new Callable<BufferedImage>() {
                            public BufferedImage call() {
                                return ImageProc.showSeamsVertical(source, height);
                            }
                        });
            }
        });
        btnShowSeamsV.setEnabled(false);
        panelRetargetV.add(btnShowSeamsV);
        operationButtons.add(btnShowSeamsV);

        JLabel lblRetargetHeight = new JLabel("Height:");
        panelRetargetV.add(lblRetargetHeight);

        txtRetargetHeight = new JFormattedTextField(Integer.valueOf(480));
        txtRetargetHeight.setColumns(5);
        panelRetargetV.add(txtRetargetHeight);

        // Multi-Sizing.
        JPanel panelBonus = new JPanel();
        panelBonus.setBorder(new EtchedBorder(EtchedBorder.LOWERED, null, null));
        panelBonus.setLayout(new FlowLayout(FlowLayout.CENTER, 2, 5));
        panelOperations.add(panelBonus);

        String text = "<HTML><CENTER>BONUS:<BR>it's not exacly what you asked for, but,<BR>try to resize the image-window itself and it will resize on its own</CENTER></HTML>";
        JLabel lblBonusMsg = new JLabel(text);
        panelBonus.add(lblBonusMsg, BorderLayout.CENTER);

        // Gray-scale, gradient-magnitude & Rotations.
        JPanel panelMisc = new JPanel();
        panelMisc.setBorder(new EtchedBorder(EtchedBorder.LOWERED, null, null));
        panelOperations.add(panelMisc);
        panelMisc.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));

        JButton btnGrayScale = new JButton("Gray scale");
        btnGrayScale.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final BufferedImage source = MainWindow.this.img;
                runImageTask("GrayScale", "Error in gray scale!", new Callable<BufferedImage>() {
                    public BufferedImage call() {
                        return ImageProc.grayScale(source);
                    }
                });
            }
        });
        btnGrayScale.setEnabled(false);
        panelMisc.add(btnGrayScale);
        operationButtons.add(btnGrayScale);

        JButton btnGradientMag = new JButton("Gradient magnitude");
        btnGradientMag.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final BufferedImage source = MainWindow.this.img;
                runImageTask("GradientMag", "Error in gradient magnitude!", new Callable<BufferedImage>() {
                    public BufferedImage call() {
                        return ImageProc.gradientMagnitude(source);
                    }
                });
            }
        });
        btnGradientMag.setEnabled(false);
        panelMisc.add(btnGradientMag);
        operationButtons.add(btnGradientMag);

        JButton rotateCW = new JButton("Rotate CW");
        rotateCW.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final BufferedImage source = MainWindow.this.img;
                runImageTask("Rotated clockwise", "Error rotating clockwise!", new Callable<BufferedImage>() {
                    public BufferedImage call() {
                        return ImageProc.rotatePictureCW(source);
                    }
                });
            }
        });
        rotateCW.setEnabled(false);
        panelMisc.add(rotateCW);
        operationButtons.add(rotateCW);

        JButton rotateCCW = new JButton("Rotate CCW");
        rotateCCW.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final BufferedImage source = MainWindow.this.img;
                runImageTask("Rotated counter-clockwise", "Error rotating counter-clockwise!",
                        new Callable<BufferedImage>() {
                            public BufferedImage call() {
                                return ImageProc.rotatePictureCCW(source);
                            }
                        });
            }
        });
        rotateCCW.setEnabled(false);
        panelMisc.add(rotateCCW);
        operationButtons.add(rotateCCW);

        // Lower panel
        JPanel panelStatus = new JPanel();
        panelStatus.setBorder(new EtchedBorder(EtchedBorder.LOWERED, null, null));
        panelOperations.add(panelStatus);
        panelStatus.setLayout(new BorderLayout(0, 0));

        JLabel lblStatus = new JLabel(" Current image:   ");
        panelStatus.add(lblStatus, BorderLayout.WEST);

        txtStatus = new JTextArea();
        txtStatus.setEditable(false);
        txtStatus.setLineWrap(true);
        JScrollPane scrollStatus = new JScrollPane(txtStatus);
        panelStatus.add(scrollStatus);

        pack();
        setLocation((getScreenWidth() - getWidth()) / 2, (getScreenHeight() - getHeight()) / 2);
    }

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        JFrame wnd = new MainWindow();
        wnd.setVisible(true);
    }

    static Image loadAppIcon() {
        try {
            URL resource = MainWindow.class.getResource("/Assets/logo.png");
            if (resource != null) {
                return ImageIO.read(resource);
            }
            File file = new File("Assets/logo.png");
            if (file.isFile()) {
                return ImageIO.read(file);
            }
        } catch (IOException ignored) {
            // Fall back to default window icon if the asset cannot be loaded.
        }
        return null;
    }

    static int getScreenWidth() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().width;
    }

    static int getScreenHeight() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height;
    }

    private int getTargetDimension(JFormattedTextField field) {
        try {
            field.commitEdit();
        } catch (Exception ignored) {
            // Fall back to existing value check below.
        }
        Object value = field.getValue();
        if (value instanceof Number) {
            int dim = ((Number) value).intValue();
            if (dim > 0) {
                return dim;
            }
        }
        JOptionPane.showMessageDialog(this, "Please enter a positive integer dimension.", "Invalid dimension",
                JOptionPane.ERROR_MESSAGE);
        return -1;
    }

    private void setOperationButtonsEnabled(boolean enabled) {
        for (JButton btn : operationButtons) {
            btn.setEnabled(enabled);
        }
    }

    private void runImageTask(final String label, final String errorTitle, final Callable<BufferedImage> task) {
        setOperationButtonsEnabled(false);
        new SwingWorker<BufferedImage, Void>() {
            @Override
            protected BufferedImage doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                setOperationButtonsEnabled(MainWindow.this.img != null);
                try {
                    BufferedImage result = get();
                    MainWindow.this.img = result;
                    present(label);
                } catch (Exception ex) {
                    Throwable cause = (ex.getCause() != null) ? ex.getCause() : ex;
                    cause.printStackTrace();
                    JOptionPane.showMessageDialog(MainWindow.this, errorTitle + "\n" + cause.getMessage(), "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    void open(String filename) {
        try {
            BufferedImage loaded = ImageIO.read(new File(filename));
            if (loaded == null)
                throw new NullPointerException();
            this.img = loaded;
            imgTitle = new StringBuilder();
            present("Opened " + new File(filename).getName());
            txtRetargetHeight.setValue(Integer.valueOf(loaded.getHeight()));
            txtRetargetWidth.setValue(Integer.valueOf(loaded.getWidth()));
            setOperationButtonsEnabled(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Can't open file!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    void present(String txt) {
        imgTitle.append(txt + "; ");
        txtStatus.setText(imgTitle.toString());
        new ImageWindow(img, imgTitle.toString()).setVisible(true);
    }
}
