package com.stzb.helper.parse;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.function.BiConsumer;

public class GameStreamParser {

    private byte[] pending = new byte[0];
    private byte[] lossBytes = new byte[0];
    private int lossCmdId = 0;
    private int needBufSize = 0;
    private boolean packetLoss = false;

    public void feed(byte[] payload, boolean push, BiConsumer<Integer, byte[]> onPacket) {
        if (payload == null || payload.length == 0) {
            return;
        }

        pending = concat(pending, payload);

        if (!push && pending.length < 17) {
            return;
        }

        drainPending(onPacket);
    }

    private void drainPending(BiConsumer<Integer, byte[]> onPacket) {
        while (pending.length >= 17) {
            ByteBuffer buffer = ByteBuffer.wrap(pending);
            int bufsize = buffer.getInt(0);
            int cmdId = buffer.getInt(4);
            byte dataType = pending[12];

            if (bufsize <= 0 || bufsize > 10_000_000) {
                pending = dropFirstByte(pending);
                continue;
            }

            if (dataType == 3) {
                int expectedLen = bufsize + 4;
                if (pending.length < expectedLen && (cmdId == 103 || cmdId == 92)) {
                    packetLoss = true;
                    lossCmdId = cmdId;
                    lossBytes = pending;
                    needBufSize = bufsize;
                    return;
                }
                if (pending.length < expectedLen) {
                    return;
                }
                byte[] packet = copyOf(pending, expectedLen);
                pending = copyOfRange(pending, expectedLen, pending.length);
                packetLoss = false;
                onPacket.accept(cmdId, packet);
                continue;
            }

            if (dataType == 5) {
                int expectedLen = bufsize + 4;
                if (pending.length < expectedLen) {
                    return;
                }
                byte[] packet = copyOf(pending, expectedLen);
                pending = copyOfRange(pending, expectedLen, pending.length);
                onPacket.accept(cmdId, packet);
                continue;
            }

            if (cmdId > 99999 && packetLoss && (lossCmdId == 103 || lossCmdId == 92)) {
                byte[] merged = concat(lossBytes, pending);
                int expectedLen = needBufSize + 4;
                if (merged.length < expectedLen) {
                    lossBytes = merged;
                    pending = new byte[0];
                    return;
                }
                byte[] packet = copyOf(merged, expectedLen);
                pending = copyOfRange(merged, expectedLen, merged.length);
                packetLoss = false;
                onPacket.accept(lossCmdId, packet);
                continue;
            }

            pending = dropFirstByte(pending);
        }
    }

    private static byte[] dropFirstByte(byte[] data) {
        if (data.length <= 1) {
            return new byte[0];
        }
        return copyOfRange(data, 1, data.length);
    }

    private static byte[] copyOf(byte[] data, int len) {
        byte[] out = new byte[len];
        System.arraycopy(data, 0, out, 0, Math.min(len, data.length));
        return out;
    }

    private static byte[] copyOfRange(byte[] data, int from, int to) {
        int len = Math.max(0, to - from);
        byte[] out = new byte[len];
        if (len > 0) {
            System.arraycopy(data, from, out, 0, len);
        }
        return out;
    }

    private static byte[] concat(byte[] a, byte[] b) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        outputStream.write(a, 0, a.length);
        outputStream.write(b, 0, b.length);
        return outputStream.toByteArray();
    }
}
