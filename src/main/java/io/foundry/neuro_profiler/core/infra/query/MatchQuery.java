/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.query;

import io.foundry.neuro_profiler.core.infra.filter.Filter;
import java.util.List;

public class MatchQuery {

	private Filter filter;
	private List<Sort> sorts;
	private Page page;

	public Filter getFilter() {
		return filter;
	}

	public void setFilter(Filter filter) {
		this.filter = filter;
	}

	public MatchQuery withFilter(Filter filter) {
		setFilter(filter);
		return this;
	}

	public List<Sort> getSorts() {
		return sorts;
	}

	public void setSorts(List<Sort> sorts) {
		this.sorts = sorts;
	}

	public MatchQuery withSorts(List<Sort> sorts) {
		setSorts(sorts);
		return this;
	}

	public Page getPage() {
		return page;
	}

	public void setPage(Page page) {
		this.page = page;
	}

	public MatchQuery withPage(Page page) {
		setPage(page);
		return this;
	}
}
