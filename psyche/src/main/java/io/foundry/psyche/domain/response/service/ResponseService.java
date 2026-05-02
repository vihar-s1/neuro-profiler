package io.foundry.psyche.domain.response.service;

import io.foundry.psyche.domain.response.model.Response;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class ResponseService implements PanacheRepositoryBase<Response, String> {

	@Transactional
	public Response create(Response response) {
		persist(response);
		return response;
	}

	@Transactional
	public Response update(String id, Response response) {
		response.setId(id);
		return getEntityManager().merge(response);
	}

	public List<Response> findByResultId(String resultId) {
		return find("resultId", resultId).list();
	}

	public Response findByResultIdAndQuestionId(String resultId, String questionId) {
		return find("resultId = ?1 and questionId = ?2", resultId, questionId).firstResult();
	}

	@Transactional
	public long deleteByResultId(String resultId) {
		return delete("resultId", resultId);
	}
}
