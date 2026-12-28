package de.auktion;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;

/** Einstellungen, gespeichert in config/auktion.properties */
public final class Config {
    public static final String[] messages = {
            "You received ${betrag} from {name}.",
            "{name} paid you $ {betrag}",
            ""
    };
    public static String title = "Auktionshaus";
    public static int position = 1; // 0 links, 1 mitte, 2 rechts
    public static int top = 3;
    public static boolean showWorth = true;

    public record Payment(String name, double amount) { }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("auktion.properties");
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file(), StandardCharsets.UTF_8)) {
            p.load(r);
            for (int i = 0; i < messages.length; i++) messages[i] = p.getProperty("message" + i, messages[i]);
            title = p.getProperty("title", title);
            position = Math.floorMod(Integer.parseInt(p.getProperty("position", "1")), 3);
            top = Math.max(1, Math.min(3, Integer.parseInt(p.getProperty("top", "3"))));
            showWorth = Boolean.parseBoolean(p.getProperty("showWorth", "true"));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Auktion: Einstellungen nicht lesbar: " + e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (int i = 0; i < messages.length; i++) p.setProperty("message" + i, messages[i]);
        p.setProperty("title", title);
        p.setProperty("position", String.valueOf(position));
        p.setProperty("top", String.valueOf(top));
        p.setProperty("showWorth", String.valueOf(showWorth));
        try (Writer w = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            p.store(w, "Auktion");
        } catch (IOException e) {
            System.err.println("Auktion: Einstellungen nicht gespeichert: " + e);
        }
    }

    /** Entfernt Farbcodes und vereinheitlicht Leerzeichen. */
    public static String clean(String raw) {
        return raw.replaceAll("§.", "").replaceAll("[\\p{Z}\\s]+", " ").trim();
    }

    /** Liefert die Zahlung, falls die Nachricht zu einer Vorlage passt, sonst null. */
    public static Payment parse(String raw) {
        String text = clean(raw);
        for (String template : messages) {
            if (!template.contains("{name}") || !template.contains("{betrag}")) continue;
            Matcher m = toPattern(template).matcher(text);
            if (!m.matches()) continue;
            double amount = Double.parseDouble(m.group("amount").replace(",", ""));
            String unit = m.group("unit") == null ? "" : m.group("unit").toLowerCase();
            switch (unit) {
                case "k" -> amount *= 1e3;
                case "m" -> amount *= 1e6;
                case "b" -> amount *= 1e9;
                case "t" -> amount *= 1e12;
                default -> { }
            }
            return new Payment(m.group("name"), amount);
        }
        return null;
    }

    private static Pattern toPattern(String template) {
        String t = clean(template).replaceAll("\\.+$", "");
        StringBuilder regex = new StringBuilder();
        boolean hasName = false, hasAmount = false;
        for (int i = 0; i < t.length(); ) {
            if (!hasName && t.startsWith("{name}", i)) {
                regex.append("\\s*(?<name>\\.?\\w{1,16})\\s*");
                hasName = true;
                i += 6;
            } else if (!hasAmount && t.startsWith("{betrag}", i)) {
                regex.append("\\s*(?<amount>[0-9][0-9,]*(?:\\.[0-9]+)?)\\s*(?<unit>[kKmMbBtT](?![A-Za-z]))?\\s*");
                hasAmount = true;
                i += 8;
            } else {
                char c = t.charAt(i++);
                regex.append(c == ' ' ? "\\s*" : Pattern.quote(String.valueOf(c)));
            }
        }
        regex.append("\\s*[.!]?");
        return Pattern.compile(regex.toString(), Pattern.CASE_INSENSITIVE);
    }
}
