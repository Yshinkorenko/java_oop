package chatclient;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import shared.IO;
import java.io.*;
import java.net.Socket;
import java.util.Timer;
import java.util.TimerTask;
import java.util.function.Consumer;

public class ChatClient implements Closeable {

    private final String host;
    private final int port;
    private Socket socket;
    private InputStream is;
    private OutputStream os;

    private String session;
    private String name;
    private final Consumer<Models.IncomingItem> onEvent;
    private final Consumer<String> onSystem;

    private final Timer heartbeat = new Timer(true);

    public ChatClient(String host, int port, Consumer<Models.IncomingItem> onEvent, Consumer<String> onSystem) {
        this.host=host;
        this.port=port;
        this.onEvent=onEvent;
        this.onSystem=onSystem;

    }

public void connect(String name, String type) throws Exception {

    this.socket = new Socket(host, port);
    this.is = socket.getInputStream();
    this.os = socket.getOutputStream();

    Document login = XmlProtocol.cmdLogin(name, type);
    IO.writeFramedMessage(os, XmlUtil.toBytes(login));

    Document ans = XmlUtil.parse(IO.readFramedMessage(is));

    if (!"success".equals(ans.getDocumentElement().getTagName())) throw new IOException(ans.getElementsByTagName("message").item(0).getTextContent());

    this.session = ans.getElementsByTagName("session").item(0).getTextContent();
    this.name = name;

    onSystem.accept("Logged in as "+name);

    Thread t = new Thread(this::readLoop, "reader");
    t.setDaemon(true);
    t.start();

    heartbeat.scheduleAtFixedRate(new TimerTask() {
        public void run() {
            try {
                IO.writeFramedMessage(os, XmlUtil.toBytes(XmlProtocol.cmdHeartbeat(session)));

            }

        catch (Exception ignored) {

        }

}

}
, 10000, 10000);

}

private void readLoop() {

    try {
        while (true) {
            byte[] frame = IO.readFramedMessage(is);
            if (frame == null) break;

            Document d = XmlUtil.parse(frame);
            Element root = d.getDocumentElement();

            if ("event".equals(root.getTagName())) {

                String kind = root.getAttribute("name");

                switch (kind) {

                    case "message": String from = text(root, "name");
                    String msg = text(root, "message");
                    onEvent.accept(Models.IncomingItem.text(from, msg));
                    break;

                    case "userlogin": onEvent.accept(Models.IncomingItem.user("userlogin", text(root, "name")));
                    break;

                    case "userlogout": onEvent.accept(Models.IncomingItem.user("userlogout", text(root, "name")));
                    break;

                    case "file": String f = text(root, "name");
                    String fn = text(root, "filename");
                    String mt = text(root, "mime");
                    byte[] data = shared.Base64Util.fromBase64(text(root, "data"));
                    onEvent.accept(Models.IncomingItem.file(f, fn, mt, data));
                    break;

                    case "privmsg": String pf = text(root, "name");
                    String pt = text(root, "to");
                    String pm = text(root, "message");
                    onEvent.accept(Models.IncomingItem.priv(pf, pt, pm));
                    break;

                    case "privfile": String pf2 = text(root, "name");
                    String pt2 = text(root, "to");
                    String pfn = text(root, "filename");
                    String pmt = text(root, "mime");
                    byte[] pdata = shared.Base64Util.fromBase64(text(root, "data"));
                    onEvent.accept(Models.IncomingItem.privFile(pf2, pt2, pfn, pmt, pdata));
                    break;

                }

        }

}

}

catch (Exception e) {
    onSystem.accept("Disconnected: "+e.getMessage());

}

}

private String text(Element parent, String tag) {
    return parent.getElementsByTagName(tag).item(0).getTextContent();

}

public void sendText(String msg) throws Exception {
    IO.writeFramedMessage(os, XmlUtil.toBytes(XmlProtocol.cmdMessage(session, msg)));

}

public void sendFile(String filename, String mime, byte[] data) throws Exception {
    IO.writeFramedMessage(os, XmlUtil.toBytes(XmlProtocol.cmdFile(session, filename, mime, data)));

}

public void requestList() throws Exception {
    IO.writeFramedMessage(os, XmlUtil.toBytes(XmlProtocol.cmdList(session)));

}

public String getMyName() {
    return name;

}

public void sendPrivate(String to, String msg) throws Exception {
    IO.writeFramedMessage(os, XmlUtil.toBytes(XmlProtocol.cmdPrivMsg(session, to, msg)));

}

public void sendPrivateFile(String to, String filename, String mime, byte[] data) throws Exception {
    IO.writeFramedMessage(os, XmlUtil.toBytes(XmlProtocol.cmdPrivFile(session, to, filename, mime, data)));

}

@Override public void close() {
    try {
        if (socket!=null && !socket.isClosed()) {
            IO.writeFramedMessage(os, XmlUtil.toBytes(XmlProtocol.cmdLogout(session)));
            socket.close();

        }

}

catch (Exception ignored) {

}

}

}


