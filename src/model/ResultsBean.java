package lab3.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Bean-компонент: хранит результаты проверок пользователя.
 * Лежит в сессии под именем "results".
 */
public class ResultsBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<CheckResult> items = new ArrayList<>();

    public ResultsBean() { }

    /** Новые результаты идут первыми. */
    public synchronized void add(CheckResult result) {
        items.add(0, result);
    }

    /** Копия списка: JSP может читать её, пока другой запрос добавляет точку. */
    public synchronized List<CheckResult> getItems() {
        return new ArrayList<>(items);
    }
}
