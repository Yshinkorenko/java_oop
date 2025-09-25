package chatclient;

import chatclient.gui.ChatWindow;

public class ClientMain {

    public static void main(String[] args) {

        javax.swing.SwingUtilities.invokeLater(() -> {

            ChatWindow w = new ChatWindow();

            w.setVisible(true);

            w.connect();

        }
    );

}

}


