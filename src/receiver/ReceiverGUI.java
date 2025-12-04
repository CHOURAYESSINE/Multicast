package receiver;

import javax.swing.*;
import java.awt.*;
import java.net.*;
import java.io.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class ReceiverGUI extends JFrame implements Runnable {

    private JPanel imagePanel;
    private InetAddress group;
    private int port = 5000;

    public ReceiverGUI(String title) {
        setTitle(title);
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        imagePanel = new JPanel();
        imagePanel.setLayout(new BoxLayout(imagePanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(imagePanel);

        add(scroll, BorderLayout.CENTER);

        try { group = InetAddress.getByName("230.0.0.1"); }
        catch(Exception e){ e.printStackTrace(); }

        setVisible(true);
        new Thread(this).start();
    }

    @Override
    public void run() {
        try {
            MulticastSocket socket = new MulticastSocket(port);
            socket.joinGroup(group);

            byte[] buffer = new byte[65535];

            while(true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String header = new String(packet.getData(), 0, packet.getLength());

                if(header.startsWith("TEXT:")) {
                    JLabel lbl = new JLabel("Reçu: " + header.substring(5));
                    SwingUtilities.invokeLater(() -> {
                        imagePanel.add(lbl);
                        imagePanel.revalidate();
                        imagePanel.repaint();
                    });
                }
                else if(header.startsWith("IMAGE")) {
                    // 1) recevoir taille
                    byte[] buf2 = new byte[65535];
                    DatagramPacket p2 = new DatagramPacket(buf2, buf2.length);
                    socket.receive(p2);
                    int size = Integer.parseInt(new String(p2.getData(), 0, p2.getLength()));

                    // 2) recevoir image
                    byte[] imgBytes = new byte[size];
                    DatagramPacket p3 = new DatagramPacket(imgBytes, imgBytes.length);
                    socket.receive(p3);

                    BufferedImage img = ImageIO.read(new ByteArrayInputStream(imgBytes));
                    if(img != null){
                        ImageIcon icon = new ImageIcon(img.getScaledInstance(200, -1, Image.SCALE_SMOOTH));
                        JLabel lbl = new JLabel(icon);
                        SwingUtilities.invokeLater(() -> {
                            imagePanel.add(lbl);
                            imagePanel.revalidate();
                            imagePanel.repaint();
                        });
                    }
                }
            }
        } catch(Exception e){ e.printStackTrace(); }
    }
}


