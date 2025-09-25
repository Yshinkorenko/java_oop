package shared;

import java.util.Base64;

public class Base64Util {

    public static String toBase64(byte[] data) {
        return Base64.getEncoder().encodeToString(data);

    }

public static byte[] fromBase64(String s) {
    return Base64.getDecoder().decode(s);

}

}


