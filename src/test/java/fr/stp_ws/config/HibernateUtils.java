package fr.stp_ws.config;

import fr.stp_ws.data.service.LoadingService;
import fr.stp_ws.domain.exception.TechnicalException;

/**
 * Hibernate utilities
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class HibernateUtils {

	private static Hibernate hibernate;
	private static LoadingService loadingService;
	private static Settings settings;
	private static boolean initialized = false;

	/**
	 * Initialize Hibernate
	 *
	 * @throws TechnicalException
	 */
	public static synchronized void initialize() throws TechnicalException {
		if (!initialized) {
			settings = new Settings();
			loadingService = new LoadingService();
			hibernate = new Hibernate(settings);
			initialized = true;
		}
	}

	/**
	 * Retrieve Hibernate instance
	 *
	 * @return Hibernate
	 * @throws TechnicalException
	 */
	public static Hibernate getHibernate() throws TechnicalException {
		if (!initialized) {
			initialize();
		}
		return hibernate;
	}

	/**
	 * Retrieve LoadingService instance
	 *
	 * @return LoadingService
	 * @throws TechnicalException
	 */
	public static LoadingService getLoadingService() throws TechnicalException {
		if (!initialized) {
			initialize();
		}
		return loadingService;
	}

	/**
	 * Retrieve Settings instance
	 *
	 * @return Settings
	 * @throws TechnicalException
	 */
	public static Settings getSettings() throws TechnicalException {
		if (!initialized) {
			initialize();
		}
		return settings;
	}

	/**
	 * Shut down Hibernate
	 */
	public static void shutdown() {
		if (initialized && hibernate != null) {
			hibernate.shutdown();
			initialized = false;
			hibernate = null;
			loadingService = null;
			settings = null;
		}
	}
}
