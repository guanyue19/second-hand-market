package com.example.market.util;

import lombok.Data;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CaptchaUtil {

    private static final int EXPIRE_SECONDS = 300;
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final Map<String, Captcha> cache = new ConcurrentHashMap<>();

    public CaptchaResult generate() {
        int width = 120;
        int height = 40;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(245, 245, 245));
        g.fillRect(0, 0, width, height);
        java.util.Random random = new java.util.Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            char c = CHARS.charAt(random.nextInt(CHARS.length()));
            code.append(c);
            g.setFont(new Font("Arial", Font.BOLD, 26));
            g.setColor(new Color(random.nextInt(120), random.nextInt(120), random.nextInt(120)));
            g.drawString(String.valueOf(c), 18 + i * 25, 29);
        }
        for (int i = 0; i < 6; i++) {
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            g.drawLine(random.nextInt(width), random.nextInt(height),
                    random.nextInt(width), random.nextInt(height));
        }
        g.dispose();

        String key = UUID.randomUUID().toString();
        cache.put(key, new Captcha(code.toString(), System.currentTimeMillis() + EXPIRE_SECONDS * 1000L));
        return new CaptchaResult(key, toBase64(image));
    }

    public boolean verify(String key, String code) {
        Captcha c = cache.get(key);
        if (c == null || System.currentTimeMillis() > c.expireAt) {
            cache.remove(key);
            return false;
        }
        boolean ok = c.code.equalsIgnoreCase(code == null ? "" : code);
        cache.remove(key);
        return ok;
    }

    private String toBase64(BufferedImage image) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("验证码生成失败", e);
        }
    }

    @Data
    public static class CaptchaResult {
        private final String captchaKey;
        private final String captchaImage;
    }

    private static class Captcha {
        private final String code;
        private final long expireAt;

        Captcha(String code, long expireAt) {
            this.code = code;
            this.expireAt = expireAt;
        }
    }
}
