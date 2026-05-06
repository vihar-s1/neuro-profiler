/*
 * Created On: 2025-08-23 23:13:15
 * Project: psyche
 */
package io.foundry.psyche.core.infra.models;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;

@MappedSuperclass
public abstract class BaseModel {

	public static final String ID = "id";
	public static final String VERSION = "v";
	public static final String DELETED = "d";

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = ID, length = 36)
	private String id;

	@Version
	@Column(name = VERSION)
	private Long version;

	@Column(name = DELETED, nullable = false)
	private boolean deleted = false;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Long getVersion() {
		return version;
	}

	public void setVersion(Long version) {
		this.version = version;
	}

	public boolean isDeleted() {
		return deleted;
	}

	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}
}
