package lab3.model;

import java.math.BigDecimal;

/** Проверка попадания точки в область варианта 17576883. */
public final class AreaChecker {
    private static final BigDecimal TWO = BigDecimal.valueOf(2);

    private AreaChecker() { }

    public static boolean isHit(BigDecimal x, BigDecimal y, BigDecimal r) {
        boolean left = x.signum() <= 0;
        boolean right = x.signum() >= 0;
        boolean top = y.signum() >= 0;
        boolean bottom = y.signum() <= 0;

        // 2-я четверть: прямоугольник, -R/2 <= x <= 0, 0 <= y <= R
        boolean rectangle = left && top
                && x.multiply(TWO).compareTo(r.negate()) >= 0
                && y.compareTo(r) <= 0;

        // 1-я четверть: четверть круга, x^2 + y^2 <= R^2
        boolean circle = right && top
                && x.multiply(x).add(y.multiply(y)).compareTo(r.multiply(r)) <= 0;

        // 4-я четверть: треугольник (0,0), (R/2,0), (0,-R), y >= 2x - R
        boolean triangle = right && bottom
                && y.compareTo(x.multiply(TWO).subtract(r)) >= 0;

        return rectangle || circle || triangle;
    }
}
