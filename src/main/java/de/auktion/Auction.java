package de.auktion;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

public final class Auction {
    public static ItemStack item = ItemStack.EMPTY;
    public static String worth = "";
    public static boolean running = false;
    private static long endTime;
    private static final Map<String, Double> payments = new LinkedHashMap<>();
    private static String lastText = "";
    private static boolean lastOverlay;
    private static long lastTime;

    public static boolean exists() { return !item.isEmpty(); }

    public static void start(ItemStack stack, String value, int seconds) {
        item = stack.copy();
        worth = value;
        payments.clear();
        endTime = System.currentTimeMillis() + seconds * 1000L;
        running = true;
    }

    public static void stop() { running = false; }

    public static void cancel() {
        running = false;
        item = ItemStack.EMPTY;
        payments.clear();
    }

    public static void addTime(int seconds) {
        if (running) endTime += seconds * 1000L;
    }

    public static void tick() {
        if (running && System.currentTimeMillis() >= endTime) running = false;
    }

    public static long secondsLeft() {
        return running ? Math.max(0, (endTime - System.currentTimeMillis() + 999) / 1000) : 0;
    }

    public static String lastMessage = "";

    public static void onMessage(String raw, boolean overlay) {
        String text = Config.clean(raw);
        if (text.matches(".*[0-9].*")) lastMessage = text;
        Config.Payment payment = Config.parse(text);
        if (!running || payment == null) return;

        // Dieselbe Zahlung kommt oft im Chat UND in der Actionbar an: nur einmal zählen
        long now = System.currentTimeMillis();
        if (text.equals(lastText) && overlay != lastOverlay && now - lastTime < 1500) {
            lastText = "";
            return;
        }
        lastText = text;
        lastOverlay = overlay;
        lastTime = now;

        payments.merge(payment.name(), payment.amount(), Double::sum);
    }

    /** Höchste Summe zuerst; bei Gleichstand gewinnt, wer zuerst gezahlt hat. */
    public static List<Map.Entry<String, Double>> ranking() {
        List<Map.Entry<String, Double>> list = new ArrayList<>(payments.entrySet());
        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return list;
    }

    public static String format(double v) {
        String[] units = {"", "k", "m", "b", "t"};
        int i = 0;
        while (v >= 1000 && i < units.length - 1) { v /= 1000; i++; }
        String s = String.format(java.util.Locale.US, "%.2f", v).replaceAll("\\.?0+$", "");
        return s + units[i];
    }
}
