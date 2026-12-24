package dev.smartphone;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.math.BigDecimal;
import java.math.MathContext;

final class CalculatorScreen extends BaseScreen {
    private static final String[] KEYS = {
            "7", "8", "9", "/", "4", "5", "6", "*",
            "1", "2", "3", "-", "C", "0", "=", "+"};

    private String display = "0";
    private BigDecimal stored;
    private String operation;
    private boolean fresh = true;

    CalculatorScreen() {
        super("Калькулятор");
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < KEYS.length; i++) {
            String key = KEYS[i];
            button(key, 10 + (i % 4) * 36, 60 + (i / 4) * 33, 32, 28, () -> press(key));
        }
        backButton();
    }

    private void press(String key) {
        if (key.equals("C")) {
            reset("0");
        } else if (Character.isDigit(key.charAt(0))) {
            if (fresh || display.equals("0")) display = key;
            else if (display.length() < 15) display += key;
            fresh = false;
        } else {
            if (display.equals("Ошибка")) return;
            if (operation != null && !fresh) calculate();
            if (display.equals("Ошибка")) return;
            stored = new BigDecimal(display);
            operation = key.equals("=") ? null : key;
            fresh = true;
        }
    }

    private void calculate() {
        BigDecimal value = new BigDecimal(display);
        if (operation.equals("/") && value.signum() == 0) {
            reset("Ошибка");
            return;
        }
        BigDecimal result = switch (operation) {
            case "+" -> stored.add(value, MathContext.DECIMAL64);
            case "-" -> stored.subtract(value, MathContext.DECIMAL64);
            case "*" -> stored.multiply(value, MathContext.DECIMAL64);
            default -> stored.divide(value, new MathContext(10));
        };
        display = result.stripTrailingZeros().toString();
    }

    private void reset(String text) {
        display = text;
        stored = null;
        operation = null;
        fresh = true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        rounded(g, left + 10, top + 37, W - 20, 18, 0xFF0B1220);
        centered(g, display, 42, 0xFF80FFB0);
    }
}
