package com.over_hyped.neuro_profiler.core.infra.utils;

import com.alibaba.fastjson2.*;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public final class JsonUtils {

    private JsonUtils() {}

    public static @Nullable <T> String toJson(T obj, JSONWriter.Feature... features) {
        if (obj == null) {
            return null;
        }
        return JSON.toJSONString(obj, handleJSONFeatures(obj.getClass(), features));
    }

    public static @Nullable <T> T fromJson(String json, Class<T> clz, JSONReader.Feature... features) {
        TypeReference<T> typeRef = new TypeReference<>() {};
        return fromJson(json, typeRef, features);
    }

    public static @Nullable <T> T fromJson(String json, TypeReference<T> typeReference, JSONReader.Feature... features) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        return JSON.parseObject(json, typeReference.getType(), features);
    }

    private static JSONWriter.Feature[] handleJSONFeatures(Class<?> objClass, JSONWriter.Feature... features) {
        // scope for handling json-features if needed
        return features;
    }
}
