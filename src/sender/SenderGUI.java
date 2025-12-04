package sender;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class SenderGUI extends JFrame {

    private JTextField textField;
    private JButton sendTextBtn, sendImageBtn;
    private JPanel imagePanel;

    private InetAddress group;
    private int port = 5000;

    public SenderGUI() {
        setTitle("Multicast Sender");
        setSize(500, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel bottomPanel = new JPanel(new BorderLayout());
        textField = new JTextField();
        sendTextBtn = new JButton("Envoyer texte");
        sendImageBtn = new JButton("Envoyer image");

        JPanel btnPanel = new JPanel(new GridLayout(1,2));
        btnPanel.add(sendTextBtn);
        btnPanel.add(sendImageBtn);

        bottomPanel.add(textField, BorderLayout.CENTER);
        bottomPanel.add(btnPanel, BorderLayout.EAST);

        imagePanel = new JPanel();
        imagePanel.setLayout(new BoxLayout(imagePanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(imagePanel);

        add(scroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        try {
            group = InetAddress.getByName("230.0.0.1");
        } catch (Exception e) { e.printStackTrace(); }

        sendTextBtn.addActionListener(e -> sendText());
        sendImageBtn.addActionListener(e -> sendImage());

        setVisible(true);
    }

    private void sendText() {
        try {
            String msg = textField.getText().trim();
            if(msg.isEmpty()) return;

            byte[] data = ("TEXT:" + msg).getBytes();
            MulticastSocket socket = new MulticastSocket();
            DatagramPacket packet = new DatagramPacket(data, data.length, group, port);
            socket.send(packet);
            socket.close();

            JLabel lbl = new JLabel("Moi: " + msg);
            imagePanel.add(lbl);
            imagePanel.revalidate();

            textField.setText("");
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void sendImage() {
        try {
            JFileChooser chooser = new JFileChooser();
            if(chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

            BufferedImage img = ImageIO.read(chooser.getSelectedFile());

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", baos);
            byte[] imgBytes = baos.toByteArray();

            // 1) Envoi header "IMAGE"
            byte[] header = "IMAGE".getBytes();
            MulticastSocket socket = new MulticastSocket();
            socket.send(new DatagramPacket(header, header.length, group, port));

            // 2) Envoi taille
            byte[] sizeBytes = String.valueOf(imgBytes.length).getBytes();
            socket.send(new DatagramPacket(sizeBytes, sizeBytes.length, group, port));

            // 3) Envoi image
            socket.send(new DatagramPacket(imgBytes, imgBytes.length, group, port));
            socket.close();

            // Afficher dans émetteur
            ImageIcon icon = new ImageIcon(img.getScaledInstance(200, -1, Image.SCALE_SMOOTH));
            JLabel lbl = new JLabel(icon);
            imagePanel.add(lbl);
            imagePanel.revalidate();

        } catch(Exception e){ e.printStackTrace(); }
    }

    public static void main(String[] args) {
        new SenderGUI();
    }
}


