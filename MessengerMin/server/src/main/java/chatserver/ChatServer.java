package chatserver;

import shared.IO;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ChatServer {

    private final Config cfg;
    private final SessionManager sessions;
    private final MessageHistory history;

    private final ExecutorService pool = Executors.newCachedThreadPool();

    private final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

    private final java.util.concurrent.ConcurrentHashMap<String, ClientHandler> byName = new java.util.concurrent.ConcurrentHashMap<>();

    private final PrivateMailbox mailbox;

    static class PrivateMailbox {

        private final java.util.concurrent.ConcurrentHashMap<String, java.util.Deque<Models.ChatEvent>> store = new java.util.concurrent.ConcurrentHashMap<>();

        private final int limitPerUser;

        PrivateMailbox(int limitPerUser) {
            this.limitPerUser = Math.max(1, limitPerUser);

        }

    public void add(Models.ChatEvent ev) {

        store.compute(ev.to, (k, dq) -> {

            java.util.ArrayDeque<Models.ChatEvent> q = dq instanceof java.util.ArrayDeque ? (java.util.ArrayDeque<Models.ChatEvent>) dq : new java.util.ArrayDeque<>();

            q.addLast(ev);

            while (q.size() > limitPerUser) q.removeFirst();

            return q;

        }
    );

}

public java.util.List<Models.ChatEvent> drain(String user) {

    java.util.Deque<Models.ChatEvent> dq = store.remove(user);

    if (dq == null) return java.util.Collections.emptyList();

    return new java.util.ArrayList<>(dq);

}

}

public ChatServer(Config cfg) {
    this.cfg = cfg;
    this.sessions = new SessionManager(cfg.sessionTimeoutMillis);
    this.history = new MessageHistory(cfg.historyLimit);
    this.mailbox = new PrivateMailbox(cfg.historyLimit);

}

public void start() throws IOException {

    try (ServerSocket ss = new ServerSocket(cfg.port)) {

        log("Server started on port " + cfg.port);
        pool.submit(this::timeoutLoop);

        while (true) {
            Socket s = ss.accept();
            ClientHandler h = new ClientHandler(this, s);
            clients.add(h);
            pool.submit(h);

        }

}

}

void log(String s) {
    if (cfg.logging) System.out.println("[SERVER] " + s);

}

void enqueueMailbox(Models.ChatEvent ev) {
    mailbox.add(ev);

}

void registerClientName(String name, ClientHandler h) {
    if (name != null) byName.put(name, h);

}

ClientHandler getByName(String name) {
    return byName.get(name);

}

void sendTo(String name, org.w3c.dom.Document doc) {

    ClientHandler h = getByName(name);

    if (h == null) return;

    byte[] bytes;

    try {
        bytes = XmlUtil.toBytes(doc);

    }

catch (Exception e) {
    log("Serialize error: "+e);
    return;

}

h.sendAsync(bytes);

}

SessionManager sessions() {
    return sessions;

}
MessageHistory history() {
    return history;

}

void broadcast(org.w3c.dom.Document doc) {

    historyAddFromDoc(doc);
    byte[] bytes;
    try {
        bytes = XmlUtil.toBytes(doc);

    }

catch (Exception e) {
    log("Serialize error: "+e);
    return;

}

for (ClientHandler c : clients) c.sendAsync(bytes);

}

void remove(ClientHandler h) {
    clients.remove(h);
    if (h.userName != null) byName.remove(h.userName, h);

}

private void historyAddFromDoc(org.w3c.dom.Document d) {

    String name = d.getDocumentElement().getAttribute("name");

    switch (name) {

        case "message":
        String from = d.getElementsByTagName("name").item(0).getTextContent();

        String msg = d.getElementsByTagName("message").item(0).getTextContent();

        history.add(Models.ChatEvent.text(from, msg));
        break;

        case "userlogin":
        history.add(Models.ChatEvent.userlogin(d.getElementsByTagName("name").item(0).getTextContent()));
        break;

        case "userlogout":
        history.add(Models.ChatEvent.userlogout(d.getElementsByTagName("name").item(0).getTextContent()));
        break;

        case "file":
        String ffrom = d.getElementsByTagName("name").item(0).getTextContent();

        String filename = d.getElementsByTagName("filename").item(0).getTextContent();

        String mime = d.getElementsByTagName("mime").item(0).getTextContent();

        byte[] data = shared.Base64Util.fromBase64(d.getElementsByTagName("data").item(0).getTextContent());

        history.add(Models.ChatEvent.file(ffrom, filename, mime, data));
        break;

        case "privmsg": break;

        case "privfile": break;

    }

}

void sendHistory(OutputStream os) throws IOException {

    for (Models.ChatEvent ev : history.snapshot()) {

        org.w3c.dom.Document d;

        switch (ev.kind) {

            case "message": d = XmlProtocol.eventMessage(ev.from, ev.message);
            break;

            case "userlogin": d = XmlProtocol.eventUser("userlogin", ev.from);
            break;

            case "userlogout": d = XmlProtocol.eventUser("userlogout", ev.from);
            break;

            case "file": d = XmlProtocol.eventFile(ev.from, ev.filename, ev.mime, ev.data);
            break;

            default: continue;

        }

    try {
        IO.writeFramedMessage(os, XmlUtil.toBytes(d));

    }

catch (Exception ignored) {

}

}

}

void sendMailbox(String user, OutputStream os) {

    for (Models.ChatEvent ev : mailbox.drain(user)) {

        org.w3c.dom.Document d;

        if ("privmsg".equals(ev.kind)) {

            d = XmlProtocol.eventPrivMsg(ev.from, ev.to, ev.message);

        }

    else if ("privfile".equals(ev.kind)) {

        d = XmlProtocol.eventPrivFile(ev.from, ev.to, ev.filename, ev.mime, ev.data);

    }

else continue;

try {
    IO.writeFramedMessage(os, XmlUtil.toBytes(d));

}

catch (Exception ignored) {

}

}

}

private void timeoutLoop() {

    try {
        while (true) {
            Thread.sleep(2000);

            List<String> kicked = sessions.timeoutUsers();

            for (String sid : kicked) {
                for (ClientHandler c : clients) {
                    if (sid.equals(c.sessionId)) {
                        if (c.userName != null) broadcast(XmlProtocol.eventUser("userlogout", c.userName));
                        break;

                    }

            }

    }

}

}

catch (InterruptedException ignored) {

}

}

}


