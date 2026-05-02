package io.foundry.psyche;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import org.jboss.logging.Logger;

@QuarkusMain
public class ServerMain implements QuarkusApplication {

	private static final Logger LOG = Logger.getLogger(ServerMain.class);

	@Override
	public int run(String... args) {
		try {
			LOG.info("Starting Psyche server");
			Quarkus.waitForExit();
			return 0;
		} catch (Exception ex) {
			LOG.error("Failed to start server", ex);
			return 1;
		}
	}
}
