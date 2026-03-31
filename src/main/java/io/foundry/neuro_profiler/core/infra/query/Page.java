package io.foundry.neuro_profiler.core.infra.query;

public class Page {

    private int offset = 0;
    private int limit = 20;

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    public Page withOffset(int offset) {
        setOffset(offset);
        return this;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public Page withLimit(int limit) {
        setLimit(limit);
        return this;
    }
}
