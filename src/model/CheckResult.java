package lab3.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Одна проверка: точка, радиус, результат и время. */
public class CheckResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final BigDecimal x;
    private final BigDecimal y;
    private final BigDecimal r;
    private final boolean hit;
    private final String time;

    public CheckResult(BigDecimal x, BigDecimal y, BigDecimal r, boolean hit) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
    }

    public String getX() { return x.toPlainString(); }
    public String getY() { return y.toPlainString(); }
    public String getR() { return r.toPlainString(); }
    public boolean isHit() { return hit; }
    public String getTime() { return time; }
}
