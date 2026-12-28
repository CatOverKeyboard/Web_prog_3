package lab3.model;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/** Проверка параметров на сервере: JavaScript в браузере можно обойти. */
public final class PointParser {
    // до 2 цифр в целой части и до 10 после запятой
    private static final Pattern NUMBER = Pattern.compile("[+-]?[0-9]{1,2}([.,][0-9]{1,10})?");

    private PointParser() { }

    /** X из текстового поля: от -3 до 5. */
    public static BigDecimal parseX(String text) {
        return inRange(number(text, "X"), -3, 5, "X");
    }

    /** Y из кнопок: целое число от -5 до 3. */
    public static BigDecimal parseY(String text) {
        return integer(inRange(number(text, "Y"), -5, 3, "Y"), "Y");
    }

    /** R из checkbox: целое число от 1 до 5. */
    public static BigDecimal parseR(String text) {
        return integer(inRange(number(text, "R"), 1, 5, "R"), "R");
    }

    /** Координата клика: любое число в пределах картинки (от -6 до 6). */
    public static BigDecimal parseClick(String text, String name) {
        return inRange(number(text, name), -6, 6, name);
    }

    private static BigDecimal number(String text, String name) {
        String value = text.trim();
        if (!NUMBER.matcher(value).matches()) {
            throw new IllegalArgumentException(name + " должен быть числом (не более 10 знаков после запятой)");
        }
        BigDecimal number = new BigDecimal(value.replace(',', '.'));
        return number.signum() == 0 ? BigDecimal.ZERO : number.stripTrailingZeros();
    }

    private static BigDecimal inRange(BigDecimal value, int min, int max, String name) {
        if (value.compareTo(BigDecimal.valueOf(min)) < 0 || value.compareTo(BigDecimal.valueOf(max)) > 0) {
            throw new IllegalArgumentException(name + " должен быть от " + min + " до " + max);
        }
        return value;
    }

    private static BigDecimal integer(BigDecimal value, String name) {
        if (value.scale() > 0) {
            throw new IllegalArgumentException(name + " должен быть целым числом");
        }
        return value;
    }
}
