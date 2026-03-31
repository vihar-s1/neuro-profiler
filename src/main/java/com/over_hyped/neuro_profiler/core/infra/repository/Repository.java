package com.over_hyped.neuro_profiler.core.infra.repository;

import com.over_hyped.neuro_profiler.core.infra.filter.Filter;
import com.over_hyped.neuro_profiler.core.infra.update.Update;

import java.util.List;

public interface Repository<TDocument extends BaseBean> {

    boolean insert(TDocument document);

    TDocument findById(String id);

    List<TDocument> find(Filter filter);

    TDocument findAndReplace(String id, TDocument document);

    TDocument findAndReplace(String id, TDocument document, boolean returnUpdated);

    boolean updateOne(String id, Update update);

    long updateMany(Filter filter, Update update);

    boolean deleteOne(String id);

    long deleteMany(Filter filter);

    long count(Filter filter);
}
