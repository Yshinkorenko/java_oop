package chatserver;

import org.w3c.dom.*;
import java.util.List;

public class XmlProtocol {

    public static org.w3c.dom.Document successList(String session, List<Models.User> users) {

        org.w3c.dom.Document d = XmlUtil.newDoc("success");
        Element root = d.getDocumentElement();
        Element list = d.createElement("listusers");

        for (Models.User u : users) {
            Element user = d.createElement("user");
            Element name = d.createElement("name");
            name.setTextContent(u.name);
            Element type = d.createElement("type");
            type.setTextContent(u.type);
            user.appendChild(name);
            user.appendChild(type);
            list.appendChild(user);

        }

    root.appendChild(list);
    return d;

}

public static org.w3c.dom.Document successLogin(String session) {
    org.w3c.dom.Document d = XmlUtil.newDoc("success");
    Element s = d.createElement("session");
    s.setTextContent(session);
    d.getDocumentElement().appendChild(s);
    return d;

}

public static org.w3c.dom.Document success() {
    return XmlUtil.newDoc("success");

}

public static org.w3c.dom.Document error(String reason) {
    org.w3c.dom.Document d = XmlUtil.newDoc("error");
    Element m = d.createElement("message");
    m.setTextContent(reason);
    d.getDocumentElement().appendChild(m);
    return d;

}

public static org.w3c.dom.Document eventMessage(String from, String msg) {
    org.w3c.dom.Document d = XmlUtil.newDoc("event");
    Element root = d.getDocumentElement();
    root.setAttribute("name", "message");
    Element m = d.createElement("message");
    m.setTextContent(msg);
    Element n = d.createElement("name");
    n.setTextContent(from);
    root.appendChild(m);
    root.appendChild(n);
    return d;

}

public static org.w3c.dom.Document eventUser(String kind, String name) {
    org.w3c.dom.Document d = XmlUtil.newDoc("event");
    d.getDocumentElement().setAttribute("name", kind);
    Element n = d.createElement("name");
    n.setTextContent(name);
    d.getDocumentElement().appendChild(n);
    return d;

}

public static org.w3c.dom.Document eventFile(String from, String filename, String mime, byte[] data) {

    org.w3c.dom.Document d = XmlUtil.newDoc("event");
    Element root = d.getDocumentElement();
    root.setAttribute("name", "file");

    Element n = d.createElement("name");
    n.setTextContent(from);

    Element fn = d.createElement("filename");
    fn.setTextContent(filename);

    Element mt = d.createElement("mime");
    mt.setTextContent(mime);

    Element dat = d.createElement("data");
    dat.setAttribute("encoding", "base64");
    dat.setTextContent(shared.Base64Util.toBase64(data));

    root.appendChild(n);
    root.appendChild(fn);
    root.appendChild(mt);
    root.appendChild(dat);

    return d;

}

public static org.w3c.dom.Document eventPrivMsg(String from, String to, String msg) {

    org.w3c.dom.Document d = XmlUtil.newDoc("event");

    Element root = d.getDocumentElement();
    root.setAttribute("name", "privmsg");

    Element m = d.createElement("message");
    m.setTextContent(msg);

    Element n = d.createElement("name");
    n.setTextContent(from);

    Element t = d.createElement("to");
    t.setTextContent(to);

    root.appendChild(m);
    root.appendChild(n);
    root.appendChild(t);

    return d;

}

public static org.w3c.dom.Document eventPrivFile(String from, String to, String filename, String mime, byte[] data) {

    org.w3c.dom.Document d = XmlUtil.newDoc("event");

    Element root = d.getDocumentElement();
    root.setAttribute("name", "privfile");

    Element n = d.createElement("name");
    n.setTextContent(from);

    Element t = d.createElement("to");
    t.setTextContent(to);

    Element fn = d.createElement("filename");
    fn.setTextContent(filename);

    Element mt = d.createElement("mime");
    mt.setTextContent(mime);

    Element dat = d.createElement("data");
    dat.setAttribute("encoding", "base64");
    dat.setTextContent(shared.Base64Util.toBase64(data));

    root.appendChild(n);
    root.appendChild(t);
    root.appendChild(fn);
    root.appendChild(mt);
    root.appendChild(dat);

    return d;

}

}


