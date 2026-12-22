package dev.dockdroid;

import com.jcraft.jsch.*;
import java.io.*;

/** Runs one command over SSH and returns its output. */
public final class SshClient {
    public static byte[] run(String host, int port, String user, String password,
                             File knownHosts, String command) throws Exception {
        knownHosts.createNewFile();
        JSch jsch = new JSch();
        jsch.setKnownHosts(knownHosts.getAbsolutePath());
        Session session = jsch.getSession(user, host, port);
        session.setPassword(password);
        session.setConfig("StrictHostKeyChecking", "ask");
        session.setUserInfo(new UserInfo() {
            // Trust a server the first time, refuse it if its key changes.
            public boolean promptYesNo(String message) { return !message.contains("CHANGED"); }
            public String getPassword() { return password; }
            public String getPassphrase() { return null; }
            public boolean promptPassword(String m) { return true; }
            public boolean promptPassphrase(String m) { return false; }
            public void showMessage(String m) { }
        });
        session.connect(60000);
        try {
            ChannelExec channel = (ChannelExec) session.openChannel("exec");
            String quoted = "'" + command.replace("'", "'\\''") + "'";
            channel.setCommand("timeout 600 sh -c " + quoted + " 2>&1");
            InputStream in = channel.getInputStream();
            channel.connect(60000);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) != -1; )
                if (out.size() < 200000) out.write(buf, 0, n);
            return out.toByteArray();
        } finally {
            session.disconnect();
        }
    }
}
