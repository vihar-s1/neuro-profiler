package com.over_hyped.neuro_profiler.core.infra.repository;

import org.bson.BsonType;
import org.bson.codecs.pojo.annotations.BsonProperty;
import org.bson.codecs.pojo.annotations.BsonRepresentation;

public abstract class BaseBean {

    public static final String ID = "_id";
    public static final String VERSION = "v";
    public static final String DELETED = "d";

    @BsonRepresentation(BsonType.OBJECT_ID)
    private String id;

    @BsonProperty(VERSION)
    private Long version;
    
    @BsonProperty(DELETED)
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
