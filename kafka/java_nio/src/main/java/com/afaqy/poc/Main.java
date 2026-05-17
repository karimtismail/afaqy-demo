package com.afaqy.poc;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        System.out.println(Paths.get("").toAbsolutePath());

        try (RandomAccessFile aFile = new RandomAccessFile("data/nio-data.txt", "rw")) {

            FileChannel inChannel = aFile.getChannel();
            ByteBuffer buf = ByteBuffer.allocate(48);
            int bytesRead = inChannel.read(buf);
            while (bytesRead != -1) {

                System.out.println("Read " + bytesRead);
                buf.flip();

                while (buf.hasRemaining()) {
                    System.out.print((char) buf.get());
                }

                buf.clear();

                bytesRead = inChannel.read(buf);
            }
        } catch (FileNotFoundException fe) {
            System.out.println("File not found: " + fe.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }
}