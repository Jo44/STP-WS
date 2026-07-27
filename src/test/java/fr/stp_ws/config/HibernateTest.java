package fr.stp_ws.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.hibernate.Session;
import org.hibernate.resource.transaction.spi.TransactionStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.exception.TechnicalException;

/**
 * Hibernate tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class HibernateTest {

	private Settings settings;
	private Hibernate hibernate;

	/**
	 * Set up test fixtures
	 */
	@BeforeEach
	void setUp() {
		Settings testSettings = new Settings();
		// Settings mock
		settings = mock(Settings.class);
		when(settings.getString("smtp.hostname")).thenReturn("smtp.test.com");
		when(settings.getInt("smtp.port")).thenReturn(587);
		when(settings.getBoolean("smtp.ssl")).thenReturn(true);
		when(settings.getString("smtp.user")).thenReturn("address@domain.com");
		when(settings.getString("smtp.pass")).thenReturn("password");
		when(settings.getString("db.url")).thenReturn(testSettings.getString("db.url"));
		when(settings.getString("db.username")).thenReturn(testSettings.getString("db.username"));
		when(settings.getString("db.password")).thenReturn(testSettings.getString("db.password"));
		when(settings.getString("email.target")).thenReturn("address@domain.com");
		when(settings.getString("email.object")).thenReturn("Object");
		when(settings.getString("email.content")).thenReturn("Content");
		// Hibernate initialization
		hibernate = new Hibernate(settings);
	}

	/**
	 * Tear down test fixtures
	 */
	@AfterEach
	void tearDown() {
		if (hibernate != null) {
			// Hibernate shutdown
			hibernate.shutdown();
		}
	}

	/**
	 * Session management tests
	 */
	@Nested
	@DisplayName("Session management tests")
	class SessionManagementTests {

		/**
		 * Should open a session successfully
		 */
		@Test
		@DisplayName("Should open a session successfully")
		void shouldOpenASessionSuccessfully() throws TechnicalException {
			// When
			Session session = hibernate.openSession();
			// Then
			assertNotNull(session);
			assertTrue(session.isOpen());
			assertEquals(TransactionStatus.ACTIVE, session.getTransaction().getStatus());
			// Cleanup
			hibernate.rollback(session);
		}

		/**
		 * Should commit a session successfully
		 */
		@Test
		@DisplayName("Should commit a session successfully")
		void shouldCommitASessionSuccessfully() throws TechnicalException {
			// Given
			Session session = hibernate.openSession();
			// When
			hibernate.commit(session);
			// Then
			assertFalse(session.isOpen());
		}

		/**
		 * Should rollback a session successfully
		 */
		@Test
		@DisplayName("Should rollback a session successfully")
		void shouldRollbackASessionSuccessfully() throws TechnicalException {
			// Given
			Session session = hibernate.openSession();
			// When
			hibernate.rollback(session);
			// Then
			assertFalse(session.isOpen());
		}
	}

	/**
	 * Connection tests
	 */
	@Nested
	@DisplayName("Connection tests")
	class ConnectionTests {

		/**
		 * Should test the connection successfully
		 */
		@Test
		@DisplayName("Should test the connection successfully")
		void shouldTestConnectionSuccessfully() {
			// When
			boolean isConnected = hibernate.testConnection();
			// Then
			assertTrue(isConnected);
		}
	}
}
