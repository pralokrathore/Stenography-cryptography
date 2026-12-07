package com.example.stego;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;


@Service
public class SteganographyService {

    private static final String END_MARKER = "1111111111111110";

    public byte[] encode(byte[] imageBytes, String message) throws IOException {
        BufferedImage source = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if (source == null) {
            throw new IllegalArgumentException("Unsupported or corrupt image file.");
        }

        StringBuilder bits = new StringBuilder();
        for (byte b : message.getBytes(StandardCharsets.ISO_8859_1)) {
            String binary = Integer.toBinaryString(b & 0xFF);
            bits.append("0".repeat(8 - binary.length())).append(binary);
        }
        bits.append(END_MARKER);

        long capacity = (long) source.getWidth() * source.getHeight() * 3;
        if (bits.length() > capacity) {
            throw new IllegalArgumentException("The message is too large to fit in the image.");
        }

        // Copy into a plain RGB image (same as image.convert('RGB') in Pillow)
        BufferedImage output = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
        output.getGraphics().drawImage(source, 0, 0, null);

        int index = 0;
        outer:
        for (int y = 0; y < output.getHeight(); y++) {
            for (int x = 0; x < output.getWidth(); x++) {
                int rgb = output.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                if (index < bits.length()) {
                    r = (r & 0xFE) | (bits.charAt(index++) - '0');
                }
                if (index < bits.length()) {
                    g = (g & 0xFE) | (bits.charAt(index++) - '0');
                }
                if (index < bits.length()) {
                    b = (b & 0xFE) | (bits.charAt(index++) - '0');
                }

                output.setRGB(x, y, (r << 16) | (g << 8) | b);

                if (index >= bits.length()) {
                    break outer;
                }
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(output, "png", out); // PNG is lossless, so the hidden bits survive
        return out.toByteArray();
    }

    public String decode(byte[] imageBytes) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if (image == null) {
            throw new IllegalArgumentException("Unsupported or corrupt image file.");
        }

        StringBuilder bits = new StringBuilder();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, y);
                bits.append((rgb >> 16) & 1);
                bits.append((rgb >> 8) & 1);
                bits.append(rgb & 1);
            }
        }

        int end = bits.indexOf(END_MARKER);
        String payload = end != -1 ? bits.substring(0, end) : bits.toString();

        StringBuilder message = new StringBuilder();
        for (int i = 0; i + 8 <= payload.length(); i += 8) {
            message.append((char) Integer.parseInt(payload.substring(i, i + 8), 2));
        }
        return message.toString();
    }
}
