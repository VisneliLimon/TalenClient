package com.talenclient.util;

import com.talenclient.TalenClient;
import net.minecraft.client.MinecraftClient;

import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class DiscordRpcManager {
    private static final String CLIENT_ID = "1583762789665603625";

    private RandomAccessFile pipe;
    private final long startEpochSeconds = System.currentTimeMillis() / 1000L;
    private volatile boolean running = false;
    private String lastDetails = "";

    public void start() {
        if (running) return;
        running = true;
        Thread t = new Thread(this::loop, "TalenClient-DiscordRPC");
        t.setDaemon(true);
        t.start();
    }

    public void stop() {
        running = false;
        closePipe();
    }

    private void loop() {
        while (running) {
            try {
                if (pipe == null) {
                    if (!connect()) {
                        Thread.sleep(5000L);
                        continue;
                    }
                    lastDetails = "";
                }

                String details = resolveCurrentDetails();
                if (!details.equals(lastDetails)) {
                    sendActivity(details, "TalenClient v" + TalenClient.VERSION + " • 1.20.1");
                    lastDetails = details;
                }
                Thread.sleep(4000L);
            } catch (Exception e) {
                closePipe();
                try { Thread.sleep(5000L); } catch (InterruptedException ignored) {}
            }
        }
    }

    private String resolveCurrentDetails() {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null) return "Baslatiliyor...";
            if (mc.getCurrentServerEntry() != null && mc.getCurrentServerEntry().address != null) {
                String ip = mc.getCurrentServerEntry().address.trim();
                if (!ip.isEmpty()) return "Sunucu: " + ip;
            }
            if (mc.isInSingleplayer()) return "Tek Oyunculu";
            if (mc.world != null) return "Cok Oyunculu";
            return "Ana Menude";
        } catch (Exception e) {
            return "TalenClient";
        }
    }

    private boolean connect() {
        for (int i = 0; i < 10; i++) {
            try {
                RandomAccessFile candidate = new RandomAccessFile("\\\\.\\pipe\\discord-ipc-" + i, "rw");
                this.pipe = candidate;
                sendPacket(0, "{\"v\":1,\"client_id\":\"" + CLIENT_ID + "\"}");
                readPacket();
                TalenClient.LOGGER.info("Connected to Discord RPC pipe discord-ipc-{}", i);
                return true;
            } catch (Exception ignored) {
                closePipe();
            }
        }
        return false;
    }

    private void sendActivity(String details, String state) throws Exception {
        long pid = ProcessHandle.current().pid();
        String safeDetails = escapeJson(details);
        String safeState = escapeJson(state);
        String nonce = UUID.randomUUID().toString();
        String json = "{"
                + "\"cmd\":\"SET_ACTIVITY\","
                + "\"args\":{"
                + "\"pid\":" + pid + ","
                + "\"activity\":{"
                + "\"details\":\"" + safeDetails + "\","
                + "\"state\":\"" + safeState + "\","
                + "\"timestamps\":{\"start\":" + startEpochSeconds + "},"
                + "\"assets\":{"
                + "\"large_image\":\"talenclient_logo\","
                + "\"large_text\":\"TalenClient v" + TalenClient.VERSION + "\""
                + "}"
                + "}"
                + "},"
                + "\"nonce\":\"" + nonce + "\""
                + "}";
        sendPacket(1, json);
        readPacket();
    }

    private void sendPacket(int opcode, String json) throws Exception {
        byte[] payload = json.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(8 + payload.length).order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(opcode);
        buf.putInt(payload.length);
        buf.put(payload);
        pipe.write(buf.array());
    }

    private void readPacket() throws Exception {
        byte[] header = new byte[8];
        pipe.readFully(header);
        ByteBuffer hb = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
        hb.getInt(); // opcode
        int len = hb.getInt();
        if (len > 0 && len < 65536) {
            byte[] body = new byte[len];
            pipe.readFully(body);
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void closePipe() {
        if (pipe != null) {
            try { pipe.close(); } catch (Exception ignored) {}
            pipe = null;
        }
    }
}
