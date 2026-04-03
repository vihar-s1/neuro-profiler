package io.foundry.neuro_profiler.core.data_sync.client.service;

import java.util.List;

public interface DataSyncService {

	/**
	 * Sync all data files from config directory
	 * @return List of sync results
	 */
	List<SyncResult> syncAll();

	/**
	 * Sync a specific data file
	 * @param filePath Path to the file relative to config directory
	 * @return Sync result
	 */
	SyncResult syncFile(String filePath);

	/**
	 * List all available data files
	 * @return List of file paths
	 */
	List<String> listDataFiles();

	record SyncResult(String filePath, String status, String message, int recordsProcessed) {}
}
