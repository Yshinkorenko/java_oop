package chatserver;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import shared.IO;
import java.io.*;
import java.net.Socket;
import java.util.concurrent.*;

public class ClientHandler implements Runnable {

    private final ChatServer server;
    private final Socket socket;
    private final OutputStream os;
    private final InputStream is;
    private final ExecutorService outPool = Executors.newSingleThreadExecutor();

    volatile String sessionId = null;
    volatile String userName = null;

    public ClientHandler(ChatServer server, Socket socket) throws IOException {
        this.server = server;
        this.socket = socket;
        this.os = socket.getOutputStream();
        this.is = socket.getInputStream();

    }

public void run() {

    server.log("Client connected: " + socket.getRemoteSocketAddress());

    try {
        while (true) {
            byte[] frame = IO.readFramedMessage(is);
            if (frame == null) break;
            Document d = XmlUtil.parse(frame);
            handle(d);

        }

}

catch (Exception e) {
    server.log("Client error: " + e);

}

finally {
    cleanup();

}

}

public void sendAsync(byte[] bytes) {
    outPool.submit(() -> {
        try {
            IO.writeFramedMessage(os, bytes);

        }

    catch (IOException ignored) {

    }

}
);

}

private void reply(Document d) {
    try {
        IO.writeFramedMessage(os, XmlUtil.toBytes(d));

    }

catch (Exception ignored) {

}

}

private void handle(Document d) {

    Element root = d.getDocumentElement();

    if (!"command".equals(root.getTagName())) {
        reply(XmlProtocol.error("Expected <command>"));
        return;

    }

String name = root.getAttribute("name");

try {

    switch (name) {

        case "login": handleLogin(root);
        break;

        case "list": handleList(root);
        break;

        case "message": handleMessage(root);
        break;

        case "file": handleFile(root);
        break;

        case "privmsg": handlePrivmsg(root);
        break;

        case "privfile": handlePrivfile(root);
        break;

        case "logout": handleLogout(root);
        break;

        case "heartbeat": handleHeartbeat(root);
        break;

        default: reply(XmlProtocol.error("Unknown command"));

    }

}

catch (Exception e) {
    reply(XmlProtocol.error(e.getMessage()));

}

}

private void handleLogin(Element root) throws Exception {

    String name = text(root, "name");
    String type = text(root, "type");
    Models.User u = server.sessions().login(name, type);

    this.sessionId = u.sessionId;
    this.userName = u.name;
    server.registerClientName(u.name, this);
    reply(XmlProtocol.successLogin(u.sessionId));
    server.broadcast(XmlProtocol.eventUser("userlogin", u.name));
    server.sendHistory(os);
    server.sendMailbox(u.name, os);

}

private void handleList(Element root) {

    String sid = text(root, "session");
    if (server.sessions().getBySession(sid) == null) {
        reply(XmlProtocol.error("Bad session"));
        return;

    }

reply(XmlProtocol.successList(sid, server.sessions().listUsers()));

}

private void handleMessage(Element root) {

    String sid = text(root, "session");
    String msg = text(root, "message");
    Models.User u = server.sessions().getBySession(sid);

    if (u == null) {
        reply(XmlProtocol.error("Bad session"));
        return;

    }
server.sessions().heartbeat(sid);
server.broadcast(XmlProtocol.eventMessage(u.name, msg));
reply(XmlProtocol.success());

}

private void handleFile(Element root) {

    String sid = text(root, "session");
    String filename = text(root, "filename");
    String mime = text(root, "mime");
    String dataB64 = text(root, "data");
    Models.User u = server.sessions().getBySession(sid);

    if (u == null) {
        reply(XmlProtocol.error("Bad session"));
        return;

    }
byte[] data = shared.Base64Util.fromBase64(dataB64);
server.sessions().heartbeat(sid);
server.broadcast(XmlProtocol.eventFile(u.name, filename, mime, data));
reply(XmlProtocol.success());

}

private void handlePrivmsg(Element root) {

    String sid = text(root, "session");
    String to = text(root, "to");
    String msg = text(root, "message");
    Models.User u = server.sessions().getBySession(sid);

    if (u == null) {
        reply(XmlProtocol.error("Bad session"));
        return;

    }
if (to == null || to.trim().isEmpty()) {
    reply(XmlProtocol.error("Empty 'to'"));
    return;

}

server.sessions().heartbeat(sid);

org.w3c.dom.Document ev = XmlProtocol.eventPrivMsg(u.name, to, msg);

server.sendTo(to, ev);

try {
    IO.writeFramedMessage(os, XmlUtil.toBytes(ev));

}

catch (Exception ignored) {

}

if (server.getByName(to) == null) {
    server.enqueueMailbox(Models.ChatEvent.privText(u.name, to, msg));

}

reply(XmlProtocol.success());

}

private void handlePrivfile(Element root) {

    String sid = text(root, "session");
    String to = text(root, "to");
    String filename = text(root, "filename");
    String mime = text(root, "mime");
    String dataB64 = text(root, "data");
    Models.User u = server.sessions().getBySession(sid);

    if (u == null) {
        reply(XmlProtocol.error("Bad session"));
        return;

    }
if (to == null || to.trim().isEmpty()) {
    reply(XmlProtocol.error("Empty 'to'"));
    return;

}

byte[] data = shared.Base64Util.fromBase64(dataB64);
server.sessions().heartbeat(sid);

org.w3c.dom.Document ev = XmlProtocol.eventPrivFile(u.name, to, filename, mime, data);

server.sendTo(to, ev);

try {
    IO.writeFramedMessage(os, XmlUtil.toBytes(ev));

}

catch (Exception ignored) {

}

if (server.getByName(to) == null) {
    server.enqueueMailbox(Models.ChatEvent.privFile(u.name, to, filename, mime, data));

}

reply(XmlProtocol.success());

}

private void handleLogout(Element root) {

    String sid = text(root, "session");
    Models.User u = server.sessions().getBySession(sid);

    if (u != null) {
        server.sessions().logout(sid);
        server.broadcast(XmlProtocol.eventUser("userlogout", u.name));

    }
reply(XmlProtocol.success());
cleanup();

}

private void handleHeartbeat(Element root) {
    String sid = text(root, "session");
    server.sessions().heartbeat(sid);
    reply(XmlProtocol.success());

}

private String text(Element parent, String tag) {
    if (parent.getElementsByTagName(tag).getLength()==0) return null;
    return parent.getElementsByTagName(tag).item(0).getTextContent();

}

private void cleanup() {
    try {
        socket.close();

    }

catch (IOException ignored) {

}
server.remove(this);

}

}


