package fr.stp_ws.config;

import org.apache.commons.mail.DefaultAuthenticator;
import org.apache.commons.mail.Email;
import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.SimpleEmail;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.resource.transaction.spi.TransactionStatus;

import fr.stp_ws.domain.exception.TechnicalException;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;

/**
 * Hibernate
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class Hibernate {

	private static final Logger LOGGER = LogManager.getLogger(Hibernate.class);
	private StandardServiceRegistry registry;
	private SessionFactory factory;
	private final String dbUrl;
	private final String dbUsername;
	private final String dbPassword;
	private final String smtpHostname;
	private final int smtpPort;
	private final boolean smtpSsl;
	private final String smtpUser;
	private final String smtpPass;
	private final String emailTarget;
	private final String emailObject;
	private final String emailContent;
	private static final int MAX_RETRY_NB = 5;

	/**
	 * Constructor
	 *
	 * @param settings Settings
	 */
	@Inject
	public Hibernate(Settings settings) {
		super();
		// Load parameters
		dbUrl = settings.getString("db.url");
		dbUsername = settings.getString("db.username");
		dbPassword = settings.getString("db.password");
		smtpHostname = settings.getString("smtp.hostname");
		smtpPort = settings.getInt("smtp.port");
		smtpSsl = settings.getBoolean("smtp.ssl");
		smtpUser = settings.getString("smtp.user");
		smtpPass = settings.getString("smtp.pass");
		emailTarget = settings.getString("email.target");
		emailObject = settings.getString("email.object");
		emailContent = settings.getString("email.content");
		// Initialize Hibernate
		initialize();
	}

	/**
	 * Initialize Hibernate
	 */
	private void initialize() {
		try {
			LOGGER.info("Hibernate initialization ...");
			// Load 'hibernate.cfg.xml'
			StandardServiceRegistryBuilder registryBuilder = new StandardServiceRegistryBuilder()
					.configure("hibernate.cfg.xml");
			registryBuilder.applySetting("hibernate.connection.url", dbUrl);
			registryBuilder.applySetting("hibernate.connection.username", dbUsername);
			registryBuilder.applySetting("hibernate.connection.password", dbPassword);
			registry = registryBuilder.build();
			MetadataSources sources = new MetadataSources(registry);
			Metadata metadata = sources.getMetadataBuilder().build();
			factory = metadata.getSessionFactoryBuilder().build();
			LOGGER.info("Hibernate initialized");
		} catch (Exception ex) {
			LOGGER.error("Error while Hibernate initialization : {}", ex.getMessage());
			if (registry != null) {
				StandardServiceRegistryBuilder.destroy(registry);
			}
			throw new IllegalStateException("Unable to initialize Hibernate", ex);
		}
	}

	/**
	 * Shut down Hibernate
	 */
	public void shutdown() {
		if (factory != null && !factory.isClosed()) {
			factory.close();
		}
		if (registry != null) {
			StandardServiceRegistryBuilder.destroy(registry);
		}
		LOGGER.info("Hibernate shutdowned");
	}

	/**
	 * Get a "ready-to-use" session (with an active transaction)
	 *
	 * @return Session
	 * @throws TechnicalException
	 */
	public Session openSession() throws TechnicalException {
		Session session = null;
		for (int attempt = 1; attempt <= MAX_RETRY_NB && session == null; attempt++) {
			try {
				if (factory == null || factory.isClosed()) {
					throw new IllegalStateException("Hibernate session factory is unavailable");
				}
				// Open a new session
				session = factory.openSession();
				LOGGER.debug("Session opened");
				// Begin transaction
				session.beginTransaction();
			} catch (Exception ex) {
				if (session != null && session.isOpen()) {
					session.close();
				}
				session = null;
				LOGGER.error("Error #{} while beginning transaction : {}", attempt, ex.getMessage());
			}
		}
		// Return exception if the transaction is still not active
		if (session == null || session.getTransaction() == null
				|| session.getTransaction().getStatus() != TransactionStatus.ACTIVE) {
			sendEmail(emailTarget, emailObject, emailContent);
			throw new TechnicalException("Unable to begin transaction after " + MAX_RETRY_NB + " attempts !");
		}
		LOGGER.debug("Transaction begun");
		return session;
	}

	/**
	 * Commit the transaction and close the session
	 *
	 * @param session Session
	 * @throws PersistenceException
	 */
	public void commit(Session session) throws PersistenceException {
		if (session != null && session.isOpen() && session.getTransaction() != null) {
			try (session) {
				session.flush();
				session.getTransaction().commit();
				LOGGER.debug("Transaction commited");
			} catch (PersistenceException pex) {
				LOGGER.error("Transaction auto roll-backed");
				throw pex;
			} finally {
				session.close();
				LOGGER.debug("Hibernate session closed");
			}
		}
	}

	/**
	 * Roll-back the transaction and close the session
	 *
	 * @param session Session
	 * @throws PersistenceException
	 */
	public void rollback(Session session) throws PersistenceException {
		if (session != null && session.isOpen()) {
			try (session) {
				if (session.getTransaction() != null) {
					session.getTransaction().rollback();
					LOGGER.debug("Transaction roll-backed");
				}
			} catch (PersistenceException pex) {
				LOGGER.error("Transaction auto roll-backed");
				throw pex;
			} finally {
				session.close();
				LOGGER.debug("Hibernate session closed");
			}
		}
	}

	/**
	 * Test Hibernate connection
	 *
	 * @return boolean
	 */
	public boolean testConnection() {
		LOGGER.info("Hibernate connection test :");
		boolean ready = false;
		try (Session session = factory.openSession()) {
			if (session != null && session.isConnected()) {
				session.beginTransaction();
				session.getTransaction().commit();
				session.close();
				ready = true;
				LOGGER.info("Hibernate connection test successful !");
			}
		} catch (Exception ex) {
			LOGGER.error("Error while testing Hibernate connection : {}", ex.getMessage());
		}
		return ready;
	}

	/**
	 * Send an email to the administrator
	 *
	 * @param target  String
	 * @param subject String
	 * @param message String
	 */
	private void sendEmail(String target, String subject, String message) {
		try {
			Email email = new SimpleEmail();
			email.setHostName(smtpHostname);
			email.setSmtpPort(smtpPort);
			email.setSSLOnConnect(smtpSsl);
			email.setAuthenticator(new DefaultAuthenticator(smtpUser, smtpPass));
			email.setFrom(smtpUser);
			email.setSubject(subject);
			email.setMsg(message);
			email.addTo(target);
			email.send();
			LOGGER.info("Email sent to the administrator : {}", target);
		} catch (EmailException eex) {
			LOGGER.error("Error while sending email to the administrator : {}", eex.getMessage());
		}
	}
}
