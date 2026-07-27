package fr.stp_ws.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Settings
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class Settings {

	private static final Logger LOGGER = LogManager.getLogger(Settings.class);
	private final Properties properties;

	/**
	 * Constructor
	 */
	public Settings() {
		super();
		properties = new Properties();
		ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
		// Load 'settings.properties'
		try (InputStream settingsStream = classLoader.getResourceAsStream("settings.properties")) {
			if (settingsStream == null) {
				throw new IllegalStateException("settings.properties is missing from the classpath");
			}
			properties.load(settingsStream);
		} catch (IOException ioex) {
			LOGGER.error("Unable to load settings.properties", ioex);
			throw new IllegalStateException("Unable to load settings.properties", ioex);
		}
	}

	/* Getters */

	public String getString(String key) {
		return properties.getProperty(key, null);
	}

	public int getInt(String key) {
		String parametreStr = properties.getProperty(key, null);
		return Integer.parseInt(parametreStr);
	}

	public boolean getBoolean(String key) {
		String parametreStr = properties.getProperty(key, null);
		return Boolean.parseBoolean(parametreStr);
	}
}
