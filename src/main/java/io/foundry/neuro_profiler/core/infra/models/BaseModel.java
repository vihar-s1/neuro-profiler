package io.foundry.neuro_profiler.core.infra.models;


public abstract class BaseModel {

    public static final String ID = "id";
    public static final String VERSION = "v";
    public static final String DELETED = "d";

    private String id;

    private Long version;

    private boolean deleted = false;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
}
