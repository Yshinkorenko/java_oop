package chatserver;

import java.time.Instant;

public class Models {

    public static class User {

        public final String name;
        public final String type;
        public final String sessionId;
        public volatile Instant lastSeen;

        public User(String name, String type, String sessionId) {
            this.name=name;
            this.type=type;
            this.sessionId=sessionId;
            this.lastSeen=Instant.now();

        }

}

public static class ChatEvent {

    public final String kind;
    public final String from;
    public final String to;
    public final String message;
    public final String filename;
    public final String mime;
    public final byte[] data;

    public final Instant ts = Instant.now();

    private ChatEvent(String kind, String from, String to, String message, String filename, String mime, byte[] data) {

        this.kind=kind;
        this.from=from;
        this.to=to;
        this.message=message;
        this.filename=filename;
        this.mime=mime;
        this.data=data;

    }

public static ChatEvent text(String from, String msg) {
    return new ChatEvent("message", from, null, msg, null, null, null);

}

public static ChatEvent userlogin(String name) {
    return new ChatEvent("userlogin", name, null, null, null, null, null);

}

public static ChatEvent userlogout(String name) {
    return new ChatEvent("userlogout", name, null, null, null, null, null);

}

public static ChatEvent file(String from, String filename, String mime, byte[] data) {
    return new ChatEvent("file", from, null, null, filename, mime, data);

}

public static ChatEvent privText(String from, String to, String msg) {
    return new ChatEvent("privmsg", from, to, msg, null, null, null);

}

public static ChatEvent privFile(String from, String to, String filename, String mime, byte[] data) {
    return new ChatEvent("privfile", from, to, null, filename, mime, data);

}

}

}


