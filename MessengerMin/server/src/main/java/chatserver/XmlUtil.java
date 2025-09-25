package chatserver;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;

public class XmlUtil {

    private static final DocumentBuilderFactory DBF = DocumentBuilderFactory.newInstance();

    public static Document parse(byte[] bytes) throws Exception {
        return DBF.newDocumentBuilder().parse(new ByteArrayInputStream(bytes));

    }

public static byte[] toBytes(Document doc) throws Exception {
    Transformer t = TransformerFactory.newInstance().newTransformer();
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    t.transform(new DOMSource(doc), new StreamResult(bos));
    return bos.toByteArray();

}

public static Document newDoc(String rootName) {
    try {
        DocumentBuilder b = DBF.newDocumentBuilder();
        Document d = b.newDocument();
        d.appendChild(d.createElement(rootName));
        return d;

    }

catch (Exception e) {
    throw new RuntimeException(e);

}

}

}


