package io.foundry.psyche.domain.response.client.service;

import io.foundry.psyche.core.infra.query.MatchQuery;
import io.foundry.psyche.core.infra.update.Update;
import io.foundry.psyche.domain.response.model.Response;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface ResponseService {

	Response create(Response response);

	Response findById(String id);

	Map<String, Response> findByIds(Collection<String> ids);

	List<Response> find(MatchQuery query);

	List<Response> findByResultId(String resultId);

	Response findByResultIdAndQuestionId(String resultId, String questionId);

	Response update(String id, Response response);

	Response update(String id, Update update);

	long updateByQuery(MatchQuery query, Update update);

	boolean delete(String id);

	long deleteByQuery(MatchQuery query);

	long deleteByResultId(String resultId);
}
