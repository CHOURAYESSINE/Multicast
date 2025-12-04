package receiver;

import javax.swing.*;

public class MainReceivers {

    public static void main(String[] args) {
        String input = JOptionPane.showInputDialog("Combien de récepteurs voulez-vous lancer ?");
        int n = 1;
        try { n = Integer.parseInt(input); } catch(Exception e){}

        for(int i=1; i<=n; i++){
            new ReceiverGUI("Récepteur " + i);
        }
    }
}

