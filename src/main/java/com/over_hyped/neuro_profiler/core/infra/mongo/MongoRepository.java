package com.over_hyped.neuro_profiler.core.infra.mongo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.FindOneAndReplaceOptions;
import com.mongodb.client.model.ReturnDocument;
import com.over_hyped.neuro_profiler.core.infra.filter.Filter;
import com.over_hyped.neuro_profiler.core.infra.lifecycle.OrderedAutoClosable;
import com.over_hyped.neuro_profiler.core.infra.props.ConfigProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class MongoRepository<TDocument extends MongoBean> implements OrderedAutoClosable {

    protected final ConfigProperties configProperties;
    protected final MongoClient mongoClient;
    protected final MongoCollection<TDocument> collection;

    public MongoRepository(ConfigProperties configProperties) {
        this.configProperties = configProperties;
        this.mongoClient = constructMongoClient();
        String databaseName = configProperties.getOrFail("mongo.database.name");
        this.collection = this.mongoClient.getDatabase(databaseName).getCollection(collectionClass().getSimpleName(), collectionClass());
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

    public boolean insert(TDocument document) {
        return this.collection.insertOne(document).wasAcknowledged();
    }

    public TDocument findById(String id) {
        return Optional.of(find(IDFilter(id))).map(List::getFirst).orElse(null);
    }

    public List<TDocument> find(Filter filter) {
        return toList(this.collection.find(MongoUtils.toMongoFilter(notDeleted(filter))).cursor());
    }

    public TDocument findAndReplace(String id, TDocument document) {
        return findAndReplace(id, document, true);
    }

    public TDocument findAndReplace(String id, TDocument document, boolean returnUpdated) {
        FindOneAndReplaceOptions options = new FindOneAndReplaceOptions();
        options.returnDocument(returnUpdated ? ReturnDocument.AFTER : ReturnDocument.BEFORE);
        return this.collection.findOneAndReplace(MongoUtils.toMongoFilter(notDeletedIDFilter(id)), document, options);
    }

    private MongoClient constructMongoClient() {
        // logic to connect to mongodb
        String connectionUri = configProperties.getOrFail("mongo.connection.uri");
        return MongoClients.create(connectionUri);
    }

    private List<TDocument> toList(MongoCursor<TDocument> cursor) {
        List<TDocument> documents = new ArrayList<>();
        cursor.forEachRemaining(documents::add);
        return  documents;
    }

    private static Filter IDFilter(String id) {
        return new Filter.Builder().withOp(Filter.Op.EQUALS).withField(MongoBean.ID).addValue(id).build();
    }

    private static Filter notDeleted(Filter filter) {
        Filter notDeletedFilter = new Filter.Builder().withOp(Filter.Op.EQUALS).withField(MongoBean.DELETED).addValue(false).build();

        if (filter == null) {
            return notDeletedFilter;
        }
        return new Filter.Builder().withOp(Filter.Op.AND).addFilter(filter).addFilter(notDeletedFilter).build();
    }

    private static Filter notDeletedIDFilter(String id) {
        return new Filter.Builder().withOp(Filter.Op.AND)
                .addFilter(new Filter.Builder().withOp(Filter.Op.EQUALS).withField(MongoBean.ID).addValue(id).build())
                .addFilter(new Filter.Builder().withOp(Filter.Op.EQUALS).withField(MongoBean.DELETED).addValue(false).build())
                .build();
    }

}