package com.over_hyped.neuro_profiler.core.infra.mongo;

import org.bson.BsonType;
import org.bson.codecs.pojo.annotations.BsonRepresentation;

public abstract class MongoBean {

    public static final String ID = "_id";

    @BsonRepresentation(BsonType.OBJECT_ID)
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
