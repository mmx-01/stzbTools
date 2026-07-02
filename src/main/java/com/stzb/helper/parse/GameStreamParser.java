package com.stzb.helper.parse;

import com.stzb.helper.global.GlobalVariables;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.function.BiConsumer;

public class GameStreamParser {

    private byte[] fullbuf = new byte[0];
    private boolean waitbuf = false;

    public void feed(byte[] payload, boolean push, BiConsumer<Integer, byte[]> onPacket) {
        if (payload == null || payload.length == 0) {
            return;
        }

        byte[] buf;
        if (!push) {
            waitbuf = true;
            fullbuf = concat(fullbuf, payload);
            return;
        }

        if (waitbuf) {
            waitbuf = false;
            buf = concat(fullbuf, payload);
            fullbuf = new byte[0];
        } else {
            buf = payload;
        }

        parseBuffer(buf, onPacket);
    }

    private void parseBuffer(byte[] buf, BiConsumer<Integer, byte[]> onPacket) {
        if (buf.length < 8) {
            return;
        }

        ByteBuffer buffer = ByteBuffer.wrap(buf);
        int bufsize = buffer.getInt();
        int cmdId = buffer.getInt();

        if (buf.length <= 14) {
            return;
        }

        if (buf[12] == 3) {
            if (buf.length - bufsize != 4 && (cmdId == 103 || cmdId == 92)) {
                GlobalVariables.lossCmdId = cmdId;
                GlobalVariables.lossBytes = buf;
                GlobalVariables.packetLoss = true;
                GlobalVariables.needBufSize = bufsize;
                return;
            }
            onPacket.accept(cmdId, buf);
        } else if (buf[12] == 5) {
            onPacket.accept(cmdId, buf);
        } else if (cmdId > 99999 && GlobalVariables.packetLoss
                && (GlobalVariables.lossCmdId == 103 || GlobalVariables.lossCmdId == 92)) {
            byte[] result = concat(GlobalVariables.lossBytes, buf);
            if (result.length - GlobalVariables.needBufSize != 4) {
                GlobalVariables.lossBytes = result;
            } else {
                GlobalVariables.packetLoss = false;
                onPacket.accept(GlobalVariables.lossCmdId, result);
            }
        }
    }

    private byte[] concat(byte[] a, byte[] b) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        outputStream.write(a, 0, a.length);
        outputStream.write(b, 0, b.length);
        return outputStream.toByteArray();
    }
}
