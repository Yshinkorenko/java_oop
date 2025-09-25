package chatclient;

public class Models {

    public static class IncomingItem {

        public final String kind;
        public final String from;
        public final String to;
        public final String text;
        public final String filename;
        public final String mime;
        public final byte[] data;

        public IncomingItem(String kind, String from, String to, String text, String filename, String mime, byte[] data) {
            this.kind=kind;
            this.from=from;
            this.to=to;
            this.text=text;
            this.filename=filename;
            this.mime=mime;
            this.data=data;

        }

    public static IncomingItem text(String from, String text) {
        return new IncomingItem("message", from, null, text, null, null, null);

    }

public static IncomingItem user(String kind, String name) {
    return new IncomingItem(kind, name, null, null, null, null, null);

}

public static IncomingItem file(String from, String filename, String mime, byte[] data) {
    return new IncomingItem("file", from, null, null, filename, mime, data);

}

public static IncomingItem priv(String from, String to, String text) {
    return new IncomingItem("privmsg", from, to, text, null, null, null);

}

public static IncomingItem privFile(String from, String to, String filename, String mime, byte[] data) {
    return new IncomingItem("privfile", from, to, null, filename, mime, data);

}

}

}


