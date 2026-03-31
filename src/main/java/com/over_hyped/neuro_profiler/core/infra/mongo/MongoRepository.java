package com.over_hyped.neuro_profiler.core.infra.mongo;

import com.mongodb.client.*;
import com.mongodb.client.model.FindOneAndReplaceOptions;
import com.mongodb.client.model.ReturnDocument;
import com.over_hyped.neuro_profiler.core.infra.exceptions.MissingValueException;
import com.over_hyped.neuro_profiler.core.infra.filter.Filter;
import com.over_hyped.neuro_profiler.core.infra.filter.FilterBuilder;
import com.over_hyped.neuro_profiler.core.infra.lifecycle.OrderedAutoClosable;
import com.over_hyped.neuro_profiler.core.infra.props.ConfigProperties;
import com.over_hyped.neuro_profiler.core.infra.repository.BaseBean;
import com.over_hyped.neuro_profiler.core.infra.repository.Repository;
import com.over_hyped.neuro_profiler.core.infra.update.OperationBuilder;
import com.over_hyped.neuro_profiler.core.infra.update.Update;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.List;

public abstract class MongoRepository<TDocument extends BaseBean> implements Repository<TDocument>, OrderedAutoClosable {

    protected final ConfigProperties configProperties;
    protected MongoClient mongoClient;
    protected MongoCollection<TDocument> collection;
    protected MongoDatabase database;

    protected MongoRepository(ConfigProperties configProperties) {
        this.configProperties = configProperties;
        this.mongoClient = constructMongoClient();
        String databaseName = configProperties.getOrFail("mongo.database.name");
        this.database = this.mongoClient.getDatabase(databaseName);
        this.collection = this.database.getCollection(collectionClass().getSimpleName(), collectionClass());
    }

    @Override
    public int priority() {
        return Order.MONGO_RESOURCES;
    }

    @Override
    public void close() {
        if (this.mongoClient != null) {
            this.mongoClient.close();
        }
    }

    public abstract Class<TDocument> collectionClass();

    @Override
    public boolean insert(TDocument document) {
        return this.collection.insertOne(document).wasAcknowledged();
    }

    @Override
    public TDocument findById(String id) {
        return findOne(IDFilter(id));
    }

    public TDocument findOne(Filter filter) {
        return this.collection.find(MongoUtils.toMongoFilter(notDeleted(filter))).first();
    }

    @Override
    public List<TDocument> find(Filter filter) {
        try (var cursor = this.collection.find(MongoUtils.toMongoFilter(notDeleted(filter))).cursor()) {
            return toList(cursor);
        }
    }

    @Override
    public TDocument findAndReplace(String id, TDocument document) {
        return findAndReplace(id, document, true);
    }

    @Override
    public TDocument findAndReplace(String id, TDocument document, boolean returnUpdated) {
        FindOneAndReplaceOptions options = new FindOneAndReplaceOptions()
                .returnDocument(returnUpdated ? ReturnDocument.AFTER : ReturnDocument.BEFORE);

        return this.collection.findOneAndReplace(
            MongoUtils.toMongoFilter(notDeletedIDFilter(id)),
            document,
            options
        );
    }


    @Override
    public boolean updateOne(String id, Update update) {
        Bson updateQuery = MongoUtils.toMongoUpdate(update);
        if (updateQuery == null) {
            throw new MissingValueException("Atleast one update operation required");
        }
        return this.collection.updateOne(MongoUtils.toMongoFilter(notDeletedIDFilter(id)), updateQuery).wasAcknowledged();
    }

    @Override
    public long updateMany(Filter filter, Update update) {
        Bson updateQuery = MongoUtils.toMongoUpdate(update);
        if (updateQuery == null) {
            throw new MissingValueException("Atleast one update operation required");
        }
        return this.collection.updateMany(MongoUtils.toMongoFilter(notDeleted(filter)), updateQuery).getModifiedCount();
    }

    @Override
    public boolean deleteOne(String id) {
        return updateOne(id, deleteUpdate());
    }

    @Override
    public long deleteMany(Filter filter) {
        return updateMany(filter, deleteUpdate());
    }

    public long count(Filter filter) {
        return this.collection.countDocuments(MongoUtils.toMongoFilter(notDeleted(filter)));
    }

    private MongoClient constructMongoClient() {
        String connectionUri = configProperties.getOrFail("mongo.connection.uri");
        String maxPoolSize = configProperties.getOrDefault("mongo.connection.maxPoolSize", "100");
        String connectTimeout = configProperties.getOrDefault("mongo.connection.connectTimeoutMs", "5000");

        String connectionString = String.format("%s?maxPoolSize=%s&connectTimeoutMS=%s",
                connectionUri, maxPoolSize, connectTimeout);

        return MongoClients.create(connectionString);
    }

    private List<TDocument> toList(MongoCursor<TDocument> cursor) {
        List<TDocument> documents = new ArrayList<>();
        cursor.forEachRemaining(documents::add);
        return documents;
    }

    private static Filter IDFilter(String id) {
        return FilterBuilder.equals(BaseBean.ID, id);
    }

    private static Filter notDeleted(Filter filter) {
        Filter notDeletedFilter = FilterBuilder.equals(BaseBean.DELETED, false);
        return filter == null ? notDeletedFilter : FilterBuilder.and(filter, notDeletedFilter);
    }

    private static Update deleteUpdate() {
        return Update.of(OperationBuilder.set(BaseBean.DELETED, true));
    }

    private static Filter notDeletedIDFilter(String id) {
        return FilterBuilder.and(IDFilter(id), notDeleted(null));
    }
}