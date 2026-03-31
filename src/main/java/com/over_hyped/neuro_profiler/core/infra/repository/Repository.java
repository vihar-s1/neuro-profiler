package com.over_hyped.neuro_profiler.core.infra.repository;

import com.over_hyped.neuro_profiler.core.infra.filter.Filter;
import com.over_hyped.neuro_profiler.core.infra.mongo.MongoBean;

import java.util.List;

public interface Repository<TDocument extends MongoBean> {

    boolean insert(TDocument document);

    TDocument findById(String id);

    List<TDocument> find(Filter filter);

    TDocument findAndReplace(String id, TDocument document);

    TDocument findAndReplace(String id, TDocument document, boolean returnUpdated);
}
