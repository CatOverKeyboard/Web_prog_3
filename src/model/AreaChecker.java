package lab3.model;

import java.math.BigDecimal;

public final class AreaChecker {
    private static final BigDecimal TWO = BigDecimal.valueOf(2);

    private AreaChecker() { }

    public static boolean isHit(BigDecimal x, BigDecimal y, BigDecimal r) {
        boolean left = x.signum() <= 0;
        boolean right = x.signum() >= 0;
        boolean top = y.signum() >= 0;
        boolean bottom = y.signum() <= 0;
        
        boolean rectangle = left && top
                && x.multiply(TWO).compareTo(r.negate()) >= 0
                && y.compareTo(r) <= 0;

        boolean circle = right && top
                && x.multiply(x).add(y.multiply(y)).compareTo(r.multiply(r)) <= 0;

        boolean triangle = right && bottom
                && y.compareTo(x.multiply(TWO).subtract(r)) >= 0;

        return rectangle || circle || triangle;
    }
}
