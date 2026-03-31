package io.foundry.neuro_profiler.core.infra.query;

public class Sort {

    public enum Order {
        ASC, DESC;
    }

    private String field;
    private Order order;

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }
}
