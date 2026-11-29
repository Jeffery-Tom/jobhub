package com.tom.xmprov2.service;

import com.tom.xmprov2.exception.CustomException;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * 图形验证码：生成 4 位字符画成 PNG，code 存 Redis（2 分钟有效、一次性）。
 * 登录/注册时校验 captchaId + 用户输入。
 */
@Service
public class CaptchaService {

    @Resource
    private StringRedisTemplate redis;

    private static final String PREFIX = "captcha:";
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // 去掉易混淆的 I/O/0/1
    private final Random random = new Random();

    public Map<String, String> generate() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        String code = sb.toString();
        String id = UUID.randomUUID().toString().replace("-", "");
        redis.opsForValue().set(PREFIX + id, code, Duration.ofMinutes(2));

        Map<String, String> res = new HashMap<>();
        res.put("captchaId", id);
        res.put("image", "data:image/png;base64," + draw(code));
        return res;
    }

    /** 校验并作废（一次性），忽略大小写 */
    public boolean verify(String id, String code) {
        if (id == null || code == null || code.isBlank()) {
            return false;
        }
        String key = PREFIX + id;
        String expect = redis.opsForValue().get(key);
        if (expect == null) {
            return false;
        }
        redis.delete(key);
        return expect.equalsIgnoreCase(code.trim());
    }

    private String draw(String code) {
        int w = 120, h = 40;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(245, 247, 250));
        g.fillRect(0, 0, w, h);

        // 干扰线
        for (int i = 0; i < 6; i++) {
            g.setColor(randColor());
            g.drawLine(random.nextInt(w), random.nextInt(h), random.nextInt(w), random.nextInt(h));
        }
        // 字符（轻微旋转 + 随机颜色）
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        for (int i = 0; i < code.length(); i++) {
            g.setColor(randColor());
            double angle = (random.nextDouble() - 0.5) * 0.5;
            int x = 12 + i * 26;
            g.rotate(angle, x + 8, 28);
            g.drawString(String.valueOf(code.charAt(i)), x, 30);
            g.rotate(-angle, x + 8, 28);
        }
        g.dispose();

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            ImageIO.write(img, "png", bos);
            return Base64.getEncoder().encodeToString(bos.toByteArray());
        } catch (Exception e) {
            throw new CustomException("500", "验证码生成失败");
        }
    }

    private Color randColor() {
        return new Color(random.nextInt(120), random.nextInt(120), random.nextInt(120));
    }
}
