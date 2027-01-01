package StreamLedger.auth_service.service;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CaptchaService {
    public record Captcha(String id, String image) { }
    private record Entry(String answer, Instant expires) { }

    private static final String CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();
    private final Map<String, Entry> store = new ConcurrentHashMap<>();

    public Captcha create() {
        store.values().removeIf(e -> e.expires().isBefore(Instant.now()));
        if (store.size() >= 10_000) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            text.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        String id = UUID.randomUUID().toString();
        store.put(id, new Entry(text.toString(), Instant.now().plusSeconds(120)));
        return new Captcha(id, draw(text.toString()));
    }

    public void verify(String id, String answer) {
        Entry entry = store.remove(id);   // one use only
        if (entry == null || entry.expires().isBefore(Instant.now())
                || !entry.answer().equalsIgnoreCase(answer.trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong or expired CAPTCHA");
        }
    }

    private String draw(String text) {
        BufferedImage image = new BufferedImage(170, 56, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 170, 56);
        g.setFont(new Font(Font.SERIF, Font.BOLD, 34));
        g.setColor(new Color(15, 61, 52));
        for (int i = 0; i < text.length(); i++) {
            Graphics2D letter = (Graphics2D) g.create();
            letter.translate(14 + i * 30, 40);
            letter.rotate((random.nextDouble() - 0.5) * 0.7);
            letter.drawString(String.valueOf(text.charAt(i)), 0, 0);
            letter.dispose();
        }
        for (int i = 0; i < 6; i++) {
            g.drawLine(random.nextInt(170), random.nextInt(56), random.nextInt(170), random.nextInt(56));
        }
        g.dispose();
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
