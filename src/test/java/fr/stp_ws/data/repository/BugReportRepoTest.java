package fr.stp_ws.data.repository;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import fr.stp_ws.config.Hibernate;
import fr.stp_ws.config.HibernateUtils;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.UserPreset;
import jakarta.persistence.PersistenceException;

/**
 * Bug report repository tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class BugReportRepoTest {

	private static Hibernate hibernate;
	private static BugReportRepo bugReportRepo;
	private static UserRepo userRepo;
	private User testUser;

	/**
	 * Constructor
	 */
	public BugReportRepoTest() {
		super();
		// Initialize test fixture
		testUser = TestFixtures.getUser(UserPreset.TRANSIENT);
	}

	/**
	 * Set up class fixtures
	 *
	 * @throws TechnicalException
	 */
	@BeforeAll
	static void setUpClass() throws TechnicalException {
		// Initialize Hibernate
		HibernateUtils.initialize();
		hibernate = HibernateUtils.getHibernate();
		// Initialize repositories
		userRepo = new UserRepo(hibernate, HibernateUtils.getSettings());
		bugReportRepo = new BugReportRepo(hibernate, userRepo);
	}

	/**
	 * Tear down class fixtures
	 */
	@AfterAll
	static void tearDownClass() {
		// Shut down Hibernate
		HibernateUtils.shutdown();
	}

	/**
	 * Set up test fixtures
	 *
	 * @throws TechnicalException
	 */
	@BeforeEach
	void setUp() throws TechnicalException {
		// Persist test entity
		var session = hibernate.openSession();
		try {
			// Add user
			session.persist(testUser);
			hibernate.commit(session);
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			throw new RuntimeException("Error during test data persistence", pex);
		}
	}

	/**
	 * Tear down test fixtures
	 *
	 * @throws TechnicalException
	 */
	@AfterEach
	void tearDown() throws TechnicalException {
		// Remove test entities
		var session = hibernate.openSession();
		try {
			// Delete bug reports
			session.createMutationQuery("DELETE FROM BugReport").executeUpdate();
			// Delete users
			session.createMutationQuery("DELETE FROM User").executeUpdate();
			hibernate.commit(session);
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			throw new RuntimeException("Error during test data cleanup", pex);
		}
	}

	/**
	 * Collect bug report tests
	 */
	@Nested
	@DisplayName("Collect bug report tests")
	class AddTests {

		/**
		 * Should add a bug report successfully
		 */
		@Test
		@DisplayName("Should add a bug report successfully")
		void shouldAddABugReportSuccessfully() throws FunctionalException, TechnicalException {
			// When
			bugReportRepo.add(testUser.getId(), "error.log", "Test error description");
			// Then
			var session = hibernate.openSession();
			try {
				long count = session
						.createQuery("SELECT COUNT(b) FROM BugReport b WHERE b.user.id = :userId", Long.class)
						.setParameter("userId", testUser.getId()).getSingleResult();
				assertNotNull(count);
				assert count > 0 : "Bug report should have been persisted";
				hibernate.commit(session);
			} catch (PersistenceException pex) {
				hibernate.rollback(session);
				throw new RuntimeException("Error during verification", pex);
			}
		}

		/**
		 * Should throw exception when user does not exist
		 */
		@Test
		@DisplayName("Should throw exception when user does not exist")
		void shouldThrowExceptionWhenUserDoesNotExist() throws FunctionalException, TechnicalException {
			// When & Then
			FunctionalException exception = assertThrows(FunctionalException.class,
					() -> bugReportRepo.add(9999, "error.log", "Test error description"));
			assertNotNull(exception.getMessage());
		}
	}
}
