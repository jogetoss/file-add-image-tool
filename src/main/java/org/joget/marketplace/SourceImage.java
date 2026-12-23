package org.joget.marketplace;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;

/**
 * Reads the PNG or JPG that is stamped on: always in full colour, and upright.
 */
final class SourceImage {

    private SourceImage() {
    }

    static BufferedImage read(byte[] content, String fileExt) throws IOException {
        BufferedImage source = ImageIO.read(new ByteArrayInputStream(content));
        if (source == null) {
            throw new IOException("The file is not a readable image");
        }
        int width = source.getWidth();
        int height = source.getHeight();
        int orientation = orientation(content);
        boolean sideways = orientation >= 5;

        // grayscale, palette and 16 bit images are converted, so the stamp keeps its own colours
        boolean transparent = "png".equalsIgnoreCase(fileExt) && source.getColorModel().hasAlpha();
        BufferedImage image = new BufferedImage(sideways ? height : width, sideways ? width : height,
                transparent ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        if (!transparent) {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, image.getWidth(), image.getHeight());
        }
        g.drawImage(source, upright(orientation, width, height), null);
        g.dispose();
        return image;
    }

    /** How a camera photo has to be turned or mirrored to be seen the right way up. */
    private static AffineTransform upright(int orientation, int width, int height) {
        switch (orientation) {
            case 2: return new AffineTransform(-1, 0, 0, 1, width, 0);
            case 3: return new AffineTransform(-1, 0, 0, -1, width, height);
            case 4: return new AffineTransform(1, 0, 0, -1, 0, height);
            case 5: return new AffineTransform(0, 1, 1, 0, 0, 0);
            case 6: return new AffineTransform(0, 1, -1, 0, height, 0);
            case 7: return new AffineTransform(0, -1, -1, 0, height, width);
            case 8: return new AffineTransform(0, -1, 1, 0, 0, width);
            default: return new AffineTransform();
        }
    }

    /** The orientation a camera wrote into a JPG (Exif tag 0x0112), 1 when there is none. */
    private static int orientation(byte[] data) {
        try {
            if ((data[0] & 0xFF) != 0xFF || (data[1] & 0xFF) != 0xD8) {
                return 1;
            }
            int pos = 2;
            while ((data[pos] & 0xFF) == 0xFF && (data[pos + 1] & 0xFF) != 0xDA) {
                int length = ((data[pos + 2] & 0xFF) << 8) | (data[pos + 3] & 0xFF);
                if ((data[pos + 1] & 0xFF) == 0xE1 && "Exif".equals(new String(data, pos + 4, 4, StandardCharsets.US_ASCII))) {
                    ByteBuffer tiff = ByteBuffer.wrap(data, pos + 10, length - 8).slice();
                    tiff.order(tiff.get(0) == 'I' ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN);
                    int directory = tiff.getInt(4);
                    int entries = tiff.getShort(directory) & 0xFFFF;
                    for (int i = 0; i < entries; i++) {
                        int entry = directory + 2 + i * 12;
                        if ((tiff.getShort(entry) & 0xFFFF) == 0x0112) {
                            int value = tiff.getShort(entry + 8);
                            return value >= 1 && value <= 8 ? value : 1;
                        }
                    }
                    return 1;
                }
                pos += 2 + length;
            }
        } catch (IndexOutOfBoundsException | IllegalArgumentException e) {
            // damaged or unusual header, use the image as it is
        }
        return 1;
    }
}
