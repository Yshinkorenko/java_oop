package shared;

import java.io.*;

import java.nio.ByteBuffer;

public class IO {

    public static void writeFramedMessage(OutputStream os, byte[] payload) throws IOException {

        ByteBuffer len = ByteBuffer.allocate(4);

        len.putInt(payload.length);

        os.write(len.array());

        os.write(payload);

        os.flush();

    }

public static byte[] readFramedMessage(InputStream is) throws IOException {

    byte[] header = readFully(is, 4);

    if (header == null) return null;

    int length = ByteBuffer.wrap(header).getInt();

    if (length < 0 || length > (64 * 1024 * 1024)) throw new IOException("Bad frame length: " + length);

    return readFully(is, length);

}

private static byte[] readFully(InputStream is, int len) throws IOException {

    byte[] buf = new byte[len];

    int off = 0;

    while (off < len) {

        int r = is.read(buf, off, len - off);

        if (r == -1) {

            if (off == 0) return null;

            throw new EOFException("Unexpected EOF");

        }

    off += r;

}

return buf;

}

}


