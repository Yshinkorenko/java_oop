package chatclient.gui;

import chatclient.Models;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;

public class MessageCellRenderer extends JPanel implements ListCellRenderer<Models.IncomingItem> {

    private final JLabel lbl = new JLabel();
    private final JLabel img = new JLabel();

    public MessageCellRenderer() {
        setLayout(new BorderLayout(8, 8));
        add(lbl, BorderLayout.NORTH);
        add(img, BorderLayout.CENTER);

    }

@Override public Component getListCellRendererComponent(JList<? extends Models.IncomingItem> list, Models.IncomingItem value, int index, boolean isSelected, boolean cellHasFocus) {

    setBackground(isSelected? new Color(230, 240, 255): Color.WHITE);
    lbl.setOpaque(false);
    img.setOpaque(false);
    img.setIcon(null);
    img.setText("");

    switch (value.kind) {

        case "message": lbl.setText("<html><b>"+value.from+"</b>: "+escape(value.text)+"</html>");
        break;

        case "userlogin": lbl.setText("<html><i>➕ "+value.from+" вошёл в чат</i></html>");
        break;

        case "userlogout": lbl.setText("<html><i>➖ "+value.from+" вышел из чата</i></html>");
        break;

        case "file":
        lbl.setText("<html><b>"+value.from+"</b> отправил файл: "+value.filename+" ("+value.mime+")</html>");

        renderImageIfPossible(value);
        break;

        case "privmsg":
        lbl.setText("<html><b>"+value.from+" → "+(value.to==null?"?":value.to)+"</b>: "+escape(value.text)+"</html>");

        break;

        case "privfile":
        lbl.setText("<html><b>"+value.from+" → "+(value.to==null?"?":value.to)+"</b> отправил файл: "+value.filename+" ("+value.mime+")</html>");

        renderImageIfPossible(value);
        break;

    }
return this;

}

private void renderImageIfPossible(Models.IncomingItem value) {

    if (value.mime != null && value.mime.toLowerCase().startsWith("image/")) {

        try {
            BufferedImage bi = ImageIO.read(new ByteArrayInputStream(value.data));

            if (bi != null) {
                int w = Math.min(480, bi.getWidth());
                int h = (int)((double)w / bi.getWidth() * bi.getHeight());
                Image scaled = bi.getScaledInstance(w, h, Image.SCALE_SMOOTH);
                img.setIcon(new ImageIcon(scaled));

            }

    }

catch (Exception ignored) {

}

}

else {
    img.setText("(неизображение)");

}

}

private static String escape(String s) {
    return s==null?"":s.replace("<", "&lt;").replace(">", "&gt;");

}

}


