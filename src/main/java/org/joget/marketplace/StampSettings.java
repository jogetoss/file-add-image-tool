package org.joget.marketplace;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.Base64;
import java.util.Iterator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

/**
 * The stamp settings an end user can change in the File Stamp Preview element.
 * They are kept as a url encoded string (key=value&amp;key=value) in the element's field.
 * Everything coming from the browser is validated here before it is used.
 */
public class StampSettings {

    private static final Set<String> BOOLEANS = new HashSet<>(Arrays.asList("addImage", "addText"));
    private static final Set<String> POSITION_TYPES = new HashSet<>(Arrays.asList("staticPosition", "manualPosition"));
    private static final Set<String> DIRECTIONS = new HashSet<>(Arrays.asList("topLeft", "topRight", "bottomLeft", "bottomRight"));
    private static final Pattern NUMBER = Pattern.compile("^-?\\d{1,5}$");
    private static final Pattern PADDING = Pattern.compile("^\\d{1,4}$");
    private static final Pattern COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");
    private static final int MAX_TEXT_LENGTH = 200;
    // an image chosen by the user, kept as a data URL (the browser makes it small before it is sent)
    private static final String PNG_PREFIX = "data:image/png;base64,";
    private static final String JPEG_PREFIX = "data:image/jpeg;base64,";
    private static final int MAX_IMAGE_CHARS = 1500000;
    private static final int MAX_IMAGE_SIDE = 4000;
    private static final long MAX_IMAGE_PIXELS = 12000000L;

    /** Settings the user is allowed to change, in the order they are stored. */
    public static final String[] KEYS = {
        "addImage", "sourceImgPosition", "positionDirectionImg", "sourceImgPositionx", "sourceImgPositiony", "sourceImgPadding", "sourceImgScale",
        "addText", "text", "textFontSize", "textColor", "textPosition", "positionDirectionText", "textPositionx", "textPositiony", "textPadding",
        "customImage"
    };

    private StampSettings() {
    }

    /**
     * Keeps only the known keys with valid values, anything else is dropped.
     */
    public static Map<String, String> sanitize(Map<String, String> raw) {
        Map<String, String> result = new LinkedHashMap<>();
        if (raw == null) {
            return result;
        }
        for (String key : KEYS) {
            String value = raw.get(key);
            if (value == null) {
                continue;
            }
            value = value.trim();
            if (isValid(key, value)) {
                result.put(key, value);
            }
        }
        return result;
    }

    private static boolean isValid(String key, String value) {
        if (BOOLEANS.contains(key)) {
            return value.equals("true") || value.equals("false");
        }
        switch (key) {
            case "sourceImgPosition":
            case "textPosition":
                return POSITION_TYPES.contains(value);
            case "positionDirectionImg":
            case "positionDirectionText":
                return DIRECTIONS.contains(value);
            case "sourceImgPositionx":
            case "sourceImgPositiony":
            case "textPositionx":
            case "textPositiony":
                return NUMBER.matcher(value).matches();
            case "sourceImgPadding":
            case "textPadding":
                return PADDING.matcher(value).matches();
            case "sourceImgScale":
                return PADDING.matcher(value).matches() && Integer.parseInt(value) >= 5 && Integer.parseInt(value) <= 400;
            case "textFontSize":
                return PADDING.matcher(value).matches() && Integer.parseInt(value) >= 1 && Integer.parseInt(value) <= 200;
            case "textColor":
                return COLOR.matcher(value).matches();
            case "text":
                return value.length() <= MAX_TEXT_LENGTH;
            case "customImage":
                return isImageDataUrl(value);
            default:
                return false;
        }
    }

    private static boolean isImageDataUrl(String value) {
        if (value.length() > MAX_IMAGE_CHARS) {
            return false;
        }
        int start;
        if (value.startsWith(PNG_PREFIX)) {
            start = PNG_PREFIX.length();
        } else if (value.startsWith(JPEG_PREFIX)) {
            start = JPEG_PREFIX.length();
        } else {
            return false;
        }
        if (value.length() == start) {
            return false;
        }
        for (int i = start; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '+' || c == '/' || c == '=')) {
                return false;
            }
        }
        return true;
    }

    /**
     * Turns the image a user chose into PNG bytes, or null when it is not a real, reasonably sized PNG/JPG.
     * The image is decoded and written again, so nothing else that could be hidden in the file is kept.
     */
    public static byte[] decodeImage(String dataUrl) {
        if (dataUrl == null || !isImageDataUrl(dataUrl)) {
            return null;
        }
        try {
            byte[] raw = Base64.getDecoder().decode(dataUrl.substring(dataUrl.indexOf(',') + 1));
            try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(raw))) {
                Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
                if (!readers.hasNext()) {
                    return null;
                }
                ImageReader reader = readers.next();
                try {
                    reader.setInput(in);
                    String format = reader.getFormatName().toLowerCase();
                    if (!format.equals("png") && !format.equals("jpeg") && !format.equals("jpg")) {
                        return null;
                    }
                    long width = reader.getWidth(0);
                    long height = reader.getHeight(0);
                    if (width < 1 || height < 1 || width > MAX_IMAGE_SIDE || height > MAX_IMAGE_SIDE || width * height > MAX_IMAGE_PIXELS) {
                        return null;
                    }
                    BufferedImage image = reader.read(0);
                    ByteArrayOutputStream os = new ByteArrayOutputStream();
                    ImageIO.write(image, "png", os);
                    return os.toByteArray();
                } finally {
                    reader.dispose();
                }
            }
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parses the stored string and validates it.
     */
    public static Map<String, String> parse(String stored) {
        Map<String, String> raw = new HashMap<>();
        if (stored != null && !stored.trim().isEmpty()) {
            for (String pair : stored.split("&")) {
                int index = pair.indexOf('=');
                if (index > 0) {
                    try {
                        raw.put(URLDecoder.decode(pair.substring(0, index), "UTF-8"), URLDecoder.decode(pair.substring(index + 1), "UTF-8"));
                    } catch (UnsupportedEncodingException | IllegalArgumentException e) {
                        // skip malformed pair
                    }
                }
            }
        }
        return sanitize(raw);
    }

    public static String serialize(Map<String, String> settings) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sanitize(settings).entrySet()) {
            try {
                if (sb.length() > 0) {
                    sb.append('&');
                }
                sb.append(URLEncoder.encode(entry.getKey(), "UTF-8")).append('=').append(URLEncoder.encode(entry.getValue(), "UTF-8"));
            } catch (UnsupportedEncodingException e) {
                // UTF-8 is always supported
            }
        }
        return sb.toString();
    }
}
