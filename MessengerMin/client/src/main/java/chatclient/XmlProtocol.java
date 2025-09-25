package chatclient;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class XmlProtocol {

    public static Document cmdLogin(String name, String type) {

        Document d = XmlUtil.newDoc("command");
        d.getDocumentElement().setAttribute("name", "login");

        Element n = d.createElement("name");
        n.setTextContent(name);
        Element t = d.createElement("type");
        t.setTextContent(type);

        d.getDocumentElement().appendChild(n);
        d.getDocumentElement().appendChild(t);
        return d;

    }

public static Document cmdList(String session) {

    Document d = XmlUtil.newDoc("command");
    d.getDocumentElement().setAttribute("name", "list");

    Element s = d.createElement("session");
    s.setTextContent(session);
    d.getDocumentElement().appendChild(s);
    return d;

}

public static Document cmdMessage(String session, String msg) {

    Document d = XmlUtil.newDoc("command");
    d.getDocumentElement().setAttribute("name", "message");

    Element s = d.createElement("session");
    s.setTextContent(session);
    Element m = d.createElement("message");
    m.setTextContent(msg);

    d.getDocumentElement().appendChild(m);
    d.getDocumentElement().appendChild(s);
    return d;

}

public static Document cmdFile(String session, String filename, String mime, byte[] data) {

    Document d = XmlUtil.newDoc("command");
    d.getDocumentElement().setAttribute("name", "file");

    Element s = d.createElement("session");
    s.setTextContent(session);
    Element fn = d.createElement("filename");
    fn.setTextContent(filename);
    Element mt = d.createElement("mime");
    mt.setTextContent(mime);

    Element dat = d.createElement("data");
    dat.setAttribute("encoding", "base64");
    dat.setTextContent(shared.Base64Util.toBase64(data));

    d.getDocumentElement().appendChild(fn);
    d.getDocumentElement().appendChild(mt);
    d.getDocumentElement().appendChild(dat);
    d.getDocumentElement().appendChild(s);
    return d;

}

public static Document cmdPrivMsg(String session, String to, String msg) {

    Document d = XmlUtil.newDoc("command");
    d.getDocumentElement().setAttribute("name", "privmsg");

    Element s = d.createElement("session");
    s.setTextContent(session);

    Element t = d.createElement("to");
    t.setTextContent(to);

    Element m = d.createElement("message");
    m.setTextContent(msg);

    d.getDocumentElement().appendChild(m);
    d.getDocumentElement().appendChild(t);
    d.getDocumentElement().appendChild(s);

    return d;

}

public static Document cmdPrivFile(String session, String to, String filename, String mime, byte[] data) {

    Document d = XmlUtil.newDoc("command");
    d.getDocumentElement().setAttribute("name", "privfile");

    Element s = d.createElement("session");
    s.setTextContent(session);

    Element t = d.createElement("to");
    t.setTextContent(to);

    Element fn = d.createElement("filename");
    fn.setTextContent(filename);

    Element mt = d.createElement("mime");
    mt.setTextContent(mime);

    Element dat = d.createElement("data");
    dat.setAttribute("encoding", "base64");
    dat.setTextContent(shared.Base64Util.toBase64(data));

    d.getDocumentElement().appendChild(fn);
    d.getDocumentElement().appendChild(mt);
    d.getDocumentElement().appendChild(dat);
    d.getDocumentElement().appendChild(t);
    d.getDocumentElement().appendChild(s);

    return d;

}

public static Document cmdLogout(String session) {
    Document d = XmlUtil.newDoc("command");
    d.getDocumentElement().setAttribute("name", "logout");
    Element s = d.createElement("session");
    s.setTextContent(session);
    d.getDocumentElement().appendChild(s);
    return d;

}

public static Document cmdHeartbeat(String session) {
    Document d = XmlUtil.newDoc("command");
    d.getDocumentElement().setAttribute("name", "heartbeat");
    Element s = d.createElement("session");
    s.setTextContent(session);
    d.getDocumentElement().appendChild(s);
    return d;

}

}


