package chatclient.gui;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {

    public JTextField tfHost = new JTextField("127.0.0.1");

    public JTextField tfPort = new JTextField("5050");

    public JTextField tfName = new JTextField("student");

    public boolean ok = false;

    public LoginDialog(Frame owner) {

        super(owner, "Подключение", true);

        setLayout(new GridLayout(0, 2, 6, 6));

        add(new JLabel("Host:"));
        add(tfHost);

        add(new JLabel("Port:"));
        add(tfPort);

        add(new JLabel("Ник:"));
        add(tfName);

        JButton bOk = new JButton("OK");
        JButton bCancel = new JButton("Отмена");

        bOk.addActionListener(e-> {
            ok=true;
            setVisible(false);

        }
    );

    bCancel.addActionListener(e-> {
        ok=false;
        setVisible(false);

    }
);

add(bOk);
add(bCancel);

pack();
setLocationRelativeTo(owner);

}

}


