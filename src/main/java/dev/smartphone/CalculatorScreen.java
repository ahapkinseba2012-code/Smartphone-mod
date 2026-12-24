package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

import java.math.BigDecimal;
import java.math.MathContext;

final class CalculatorScreen extends BaseScreen {
    private static final String[] KEYS = {
            "C", "⌫", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "−",
            "1", "2", "3", "+",
            "±", "0", ",", "="};

    private String display = "0";
    private BigDecimal stored;
    private String operation;
    private boolean fresh = true;

    CalculatorScreen() {
        super("Калькулятор");
    }

    private int pitch() {
        return Math.min(36, (H - 84) / 5);
    }

    private int keyX(int i) {
        return (W - 4 * pitch() + 4) / 2 + (i % 4) * pitch();
    }

    private int keyY(int i) {
        return H - 12 - (5 - i / 4) * pitch();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        // крупное число, прижатое вправо
        float scale = Math.min(2.5f, (W - 24) / (float) Math.max(1, font.width(display)));
        g.pose().pushMatrix();
        g.pose().translate(left + W - 12, top + keyY(0) - 28);
        g.pose().scale(scale, scale);
        g.text(font, display, -font.width(display), 0, 0xFFFFFFFF, false);
        g.pose().popMatrix();

        int size = pitch() - 4;
        for (int i = 0; i < KEYS.length; i++) {
            int x = left + keyX(i);
            int y = top + keyY(i);
            boolean hover = mouseX >= x && mouseX < x + size && mouseY >= y && mouseY < y + size;
            boolean active = KEYS[i].equals(operation) && fresh;
            int color = i % 4 == 3 ? 0xFFFF9F0A : i < 3 ? 0xFFA5A5AA : 0xFF333338;
            if (active) color = 0xFFFFFFFF;
            if (hover) rounded(g, x - 1, y - 1, size + 2, size + 2, size / 2 + 1, 0xFFE2E8F0);
            rounded(g, x, y, size, size, size / 2, color);
            int textColor = active ? 0xFFFF9F0A : i < 3 ? 0xFF000000 : 0xFFFFFFFF;
            g.text(font, KEYS[i], x + (size - font.width(KEYS[i])) / 2, y + (size - 8) / 2, textColor, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int size = pitch() - 4;
        for (int i = 0; i < KEYS.length; i++) {
            if (inside(event, keyX(i), keyY(i), size, size)) {
                press(KEYS[i]);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private BigDecimal value() {
        return new BigDecimal(display.replace(',', '.'));
    }

    private void press(String key) {
        if (key.equals("C")) {
            reset("0");
            return;
        }
        if (Character.isDigit(key.charAt(0))) {
            if (fresh || display.equals("0")) display = key;
            else if (display.length() < 15) display += key;
            fresh = false;
            return;
        }
        if (key.equals(",")) {
            if (fresh) display = "0,";
            else if (!display.contains(",")) display += ",";
            fresh = false;
            return;
        }
        if (display.equals("Ошибка")) return;
        switch (key) {
            case "⌫" -> {
                if (fresh) return;
                display = display.substring(0, display.length() - 1);
                if (display.isEmpty() || display.equals("-")) display = "0";
            }
            case "±" -> {
                show(value().negate());
                fresh = false;
            }
            case "%" -> {
                show(value().movePointLeft(2));
                fresh = false;
            }
            default -> {
                if (operation != null && !fresh) calculate();
                if (display.equals("Ошибка")) return;
                stored = value();
                operation = key.equals("=") ? null : key;
                fresh = true;
            }
        }
    }

    private void calculate() {
        BigDecimal value = value();
        if (operation.equals("÷") && value.signum() == 0) {
            reset("Ошибка");
            return;
        }
        show(switch (operation) {
            case "+" -> stored.add(value, MathContext.DECIMAL64);
            case "−" -> stored.subtract(value, MathContext.DECIMAL64);
            case "×" -> stored.multiply(value, MathContext.DECIMAL64);
            default -> stored.divide(value, new MathContext(10));
        });
    }

    private void show(BigDecimal number) {
        BigDecimal clean = number.stripTrailingZeros();
        String plain = clean.toPlainString();
        display = (plain.length() <= 16 ? plain : clean.round(new MathContext(10)).toString()).replace('.', ',');
    }

    private void reset(String text) {
        display = text;
        stored = null;
        operation = null;
        fresh = true;
    }
}
