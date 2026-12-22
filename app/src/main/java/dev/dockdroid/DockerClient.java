package dev.dockdroid;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Docker Engine API over an SSH tunnel on this phone. */
public final class DockerClient {
    private static final String BASE = "http://127.0.0.1:2375";

    public static final class Reply {
        public final int code;
        public final byte[] body;
        Reply(int code, byte[] body) { this.code = code; this.body = body; }
        public String text() { return new String(body, StandardCharsets.UTF_8); }
    }

    public static Reply request(String method, String path, String json) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE + path).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(5000);
        c.setReadTimeout(600000);
        if (method.equals("POST")) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json");
            try (OutputStream o = c.getOutputStream()) {
                o.write(json.getBytes(StandardCharsets.UTF_8));
            }
        }
        int code = c.getResponseCode();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (InputStream in = code < 400 ? c.getInputStream() : c.getErrorStream()) {
            byte[] buf = new byte[8192];
            for (int n; in != null && (n = in.read(buf)) != -1; ) out.write(buf, 0, n);
        } finally {
            c.disconnect();
        }
        return new Reply(code, out.toByteArray());
    }
}
