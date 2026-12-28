package lab3.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ResultsBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<CheckResult> items = new ArrayList<>();

    public ResultsBean() { }

    public synchronized void add(CheckResult result) {
        items.add(0, result);
    }

    public synchronized List<CheckResult> getItems() {
        return new ArrayList<>(items);
    }
}
