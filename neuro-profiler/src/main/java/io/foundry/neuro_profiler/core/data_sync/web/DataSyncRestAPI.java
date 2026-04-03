package io.foundry.neuro_profiler.core.data_sync.web;

import io.foundry.neuro_profiler.core.data_sync.client.service.DataSyncService;
import io.foundry.neuro_profiler.core.data_sync.client.service.DataSyncService.SyncResult;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.ext.Provider;
import java.util.List;

@Provider
@RunOnVirtualThread
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/internal/sync")
public class DataSyncRestAPI {

	private final DataSyncService dataSyncService;

	@Inject
	public DataSyncRestAPI(DataSyncService dataSyncService) {
		this.dataSyncService = dataSyncService;
	}

	@POST
	@Path("/all")
	public List<SyncResult> syncAll() {
		return dataSyncService.syncAll();
	}

	@POST
	@Path("/file")
	public SyncResult syncFile(SyncRequest request) {
		return dataSyncService.syncFile(request.filePath);
	}

	@GET
	@Path("/files")
	public List<String> listFiles() {
		return dataSyncService.listDataFiles();
	}

	public record SyncRequest(String filePath) {}
}
