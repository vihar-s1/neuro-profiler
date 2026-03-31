package com.over_hyped.neuro_profiler.core.infra.mongo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.over_hyped.neuro_profiler.core.infra.lifecycle.OrderedAutoClosable;
import com.over_hyped.neuro_profiler.core.infra.props.ConfigProperties;

public abstract class Repository<TDocument> implements OrderedAutoClosable {

    protected final ConfigProperties configProperties;
    protected final MongoClient mongoClient;
    protected final MongoCollection<TDocument> collection;

    public Repository(ConfigProperties configProperties) {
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

    private MongoClient constructMongoClient() {
        // logic to connect to mongodb
        String connectionUri = configProperties.getOrFail("mongo.connection.uri");
        return MongoClients.create(connectionUri);
    }
}