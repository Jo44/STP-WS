package fr.stp_ws.data.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import fr.stp_ws.config.Hibernate;
import fr.stp_ws.config.HibernateUtils;
import fr.stp_ws.data.model.Comment;
import fr.stp_ws.data.model.CommentPlace;
import fr.stp_ws.data.model.CommentPlacelist;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.NotExistCommentException;
import fr.stp_ws.domain.exception.NotExistPlaceException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.CommentPreset;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.PlacelistPreset;
import fr.stp_ws.fixtures.preset.UserPreset;
import jakarta.persistence.PersistenceException;

/**
 * Comment repository tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class CommentRepoTest {

	private static Hibernate hibernate;
	private static CommentRepo commentRepo;
	private User testUser;
	private Place testPlace;
	private Placelist testPlacelist;
	private CommentPlace testCommentPlace;
	private CommentPlacelist testCommentPlacelist;
	private CommentPlace newPlaceComment;
	private CommentPlace placeCountComment;
	private CommentPlacelist newPlacelistComment;
	private CommentPlacelist placelistCountComment;
	private CommentPlace nonExistentPlaceComment;
	private User uncommentedUser;

	/**
	 * Constructor
	 */
	public CommentRepoTest() {
		super();
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.TRANSIENT);
		testPlace = TestFixtures.getPlace(PlacePreset.WITH_ONE_COMMENT, testUser);
		testPlacelist = TestFixtures.getPlacelist(PlacelistPreset.WITH_ONE_COMMENT, testUser);
		testCommentPlace = (CommentPlace) TestFixtures.getComment(CommentPreset.TRANSIENT, testUser, testPlace);
		testCommentPlacelist = (CommentPlacelist) TestFixtures.getComment(CommentPreset.TRANSIENT, testUser,
				testPlacelist);
		newPlaceComment = (CommentPlace) TestFixtures.getComment(CommentPreset.NEW, testUser, testPlace);
		placeCountComment = (CommentPlace) TestFixtures.getComment(CommentPreset.NEW, testUser, testPlace);
		newPlacelistComment = (CommentPlacelist) TestFixtures.getComment(CommentPreset.NEW, testUser, testPlacelist);
		placelistCountComment = (CommentPlacelist) TestFixtures.getComment(CommentPreset.NEW, testUser, testPlacelist);
		nonExistentPlaceComment = (CommentPlace) TestFixtures.getComment(CommentPreset.NEW, testUser, testPlace);
		uncommentedUser = TestFixtures.getUser(UserPreset.OTHER_TRANSIENT);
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
		// Initialize comment repository
		commentRepo = new CommentRepo(hibernate, HibernateUtils.getLoadingService(), HibernateUtils.getSettings());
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
		// Persist test entities
		var session = hibernate.openSession();
		try {
			// Add user
			session.persist(testUser);
			// Add place and placelist
			session.persist(testPlace);
			session.persist(testPlacelist);
			// Add comments
			session.persist(testCommentPlace);
			session.persist(testCommentPlacelist);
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
			// Delete comments
			session.createMutationQuery("DELETE FROM CommentPlace").executeUpdate();
			session.createMutationQuery("DELETE FROM CommentPlacelist").executeUpdate();
			// Delete places and placelists
			session.createMutationQuery("DELETE FROM PlaceUser").executeUpdate();
			session.createMutationQuery("DELETE FROM PlacelistUser").executeUpdate();
			// Delete users
			session.createMutationQuery("DELETE FROM User").executeUpdate();
			hibernate.commit(session);
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			throw new RuntimeException("Error during test data cleanup", pex);
		}
	}

	/**
	 * Get all comments tests
	 */
	@Nested
	@DisplayName("Get all comments tests")
	class GetAllTests {

		/**
		 * Should return a list of comments for a place
		 */
		@Test
		@DisplayName("Should return a list of comments for a place")
		void shouldReturnCommentsListForPlace() throws TechnicalException {
			// When
			List<Comment> comments = commentRepo.getAll(testPlace.getId(), testUser.getId(), Place.class);
			// Then
			assertNotNull(comments);
		}

		/**
		 * Should return a list of comments for a placelist
		 */
		@Test
		@DisplayName("Should return a list of comments for a placelist")
		void shouldReturnCommentsListForPlacelist() throws TechnicalException {
			// When
			List<Comment> comments = commentRepo.getAll(testPlacelist.getId(), testUser.getId(), Placelist.class);
			// Then
			assertNotNull(comments);
		}
	}

	/**
	 * Get comment by id tests
	 */
	@Nested
	@DisplayName("Get comment by id tests")
	class GetTests {

		/**
		 * Should return an existing place comment
		 */
		@Test
		@DisplayName("Should return an existing place comment")
		void shouldReturnExistingPlaceComment() throws FunctionalException, TechnicalException {
			// When
			Comment comment = commentRepo.get(testCommentPlace.getId(), testPlace.getId(), Place.class);
			// Then
			assertNotNull(comment);
			assertEquals(testCommentPlace.getId(), comment.getId());
		}

		/**
		 * Should return an existing placelist comment
		 */
		@Test
		@DisplayName("Should return an existing placelist comment")
		void shouldReturnExistingPlacelistComment() throws FunctionalException, TechnicalException {
			// When
			Comment comment = commentRepo.get(testCommentPlacelist.getId(), testPlacelist.getId(), Placelist.class);
			// Then
			assertNotNull(comment);
			assertEquals(testCommentPlacelist.getId(), comment.getId());
		}

		/**
		 * Should throw exception when place comment belongs to another place
		 */
		@Test
		@DisplayName("Should throw exception when place comment belongs to another place")
		void shouldThrowExceptionWhenPlaceCommentBelongsToAnotherPlace() {
			// When & Then
			NotExistCommentException necex = assertThrows(NotExistCommentException.class,
					() -> commentRepo.get(testCommentPlace.getId(), TestConstants.NON_EXISTENT_ID, Place.class));
			assertNotNull(necex.getMessage());
		}

		/**
		 * Should throw exception when placelist comment belongs to another placelist
		 */
		@Test
		@DisplayName("Should throw exception when placelist comment belongs to another placelist")
		void shouldThrowExceptionWhenPlacelistCommentBelongsToAnotherPlacelist() {
			// When & Then
			NotExistCommentException necex = assertThrows(NotExistCommentException.class, () -> commentRepo
					.get(testCommentPlacelist.getId(), TestConstants.NON_EXISTENT_ID, Placelist.class));
			assertNotNull(necex.getMessage());
		}

		/**
		 * Should throw exception when comment does not exist
		 */
		@Test
		@DisplayName("Should throw exception when comment does not exist")
		void shouldThrowExceptionWhenCommentDoesNotExist() {
			// When & Then
			NotExistCommentException necex = assertThrows(NotExistCommentException.class,
					() -> commentRepo.get(TestConstants.NON_EXISTENT_ID, testPlace.getId(), Place.class));
			assertNotNull(necex.getMessage());
		}
	}

	/**
	 * Add comment tests
	 */
	@Nested
	@DisplayName("Add comment tests")
	class AddTests {

		/**
		 * Should add a comment to a place
		 */
		@Test
		@DisplayName("Should add a comment to a place")
		void shouldAddCommentToPlace() throws FunctionalException, TechnicalException {
			// When
			Comment addedComment = commentRepo.add(testPlace.getId(), newPlaceComment, Place.class);
			// Then
			assertNotNull(addedComment);
			assertEquals(newPlaceComment.getMessage(), addedComment.getMessage());
		}

		/**
		 * Should increment place total comments when adding a comment
		 */
		@Test
		@DisplayName("Should increment place total comments when adding a comment")
		void shouldIncrementPlaceTotalCommentsWhenAddingComment() throws FunctionalException, TechnicalException {
			// When
			commentRepo.add(testPlace.getId(), placeCountComment, Place.class);
			// Then
			assertEquals(2, getPlaceTotalComments());
		}

		/**
		 * Should add a comment to a placelist
		 */
		@Test
		@DisplayName("Should add a comment to a placelist")
		void shouldAddCommentToPlacelist() throws FunctionalException, TechnicalException {
			// When
			Comment addedComment = commentRepo.add(testPlacelist.getId(), newPlacelistComment, Placelist.class);
			// Then
			assertNotNull(addedComment);
			assertEquals(newPlacelistComment.getMessage(), addedComment.getMessage());
		}

		/**
		 * Should increment placelist total comments when adding a comment
		 */
		@Test
		@DisplayName("Should increment placelist total comments when adding a comment")
		void shouldIncrementPlacelistTotalCommentsWhenAddingComment() throws FunctionalException, TechnicalException {
			// When
			commentRepo.add(testPlacelist.getId(), placelistCountComment, Placelist.class);
			// Then
			assertEquals(2, getPlacelistTotalComments());
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() {
			// When & Then
			NotExistPlaceException nepex = assertThrows(NotExistPlaceException.class,
					() -> commentRepo.add(TestConstants.NON_EXISTENT_ID, nonExistentPlaceComment, Place.class));
			assertNotNull(nepex.getMessage());
		}
	}

	/**
	 * Delete comment tests
	 */
	@Nested
	@DisplayName("Delete comment tests")
	class DeleteTests {

		/**
		 * Should delete a place comment
		 */
		@Test
		@DisplayName("Should delete a place comment")
		void shouldDeletePlaceComment() throws FunctionalException, TechnicalException {
			// When
			Comment deletedComment = commentRepo.delete(testCommentPlace.getId(), testPlace.getId(), Place.class);
			// Then
			assertNotNull(deletedComment);
			assertEquals(testCommentPlace.getId(), deletedComment.getId());
		}

		/**
		 * Should decrement place total comments when deleting a comment
		 */
		@Test
		@DisplayName("Should decrement place total comments when deleting a comment")
		void shouldDecrementPlaceTotalCommentsWhenDeletingComment() throws FunctionalException, TechnicalException {
			// When
			commentRepo.delete(testCommentPlace.getId(), testPlace.getId(), Place.class);
			// Then
			assertEquals(0, getPlaceTotalComments());
		}

		/**
		 * Should delete a placelist comment
		 */
		@Test
		@DisplayName("Should delete a placelist comment")
		void shouldDeletePlacelistComment() throws FunctionalException, TechnicalException {
			// When
			Comment deletedComment = commentRepo.delete(testCommentPlacelist.getId(), testPlacelist.getId(),
					Placelist.class);
			// Then
			assertNotNull(deletedComment);
			assertEquals(testCommentPlacelist.getId(), deletedComment.getId());
		}

		/**
		 * Should decrement placelist total comments when deleting a comment
		 */
		@Test
		@DisplayName("Should decrement placelist total comments when deleting a comment")
		void shouldDecrementPlacelistTotalCommentsWhenDeletingComment() throws FunctionalException, TechnicalException {
			// When
			commentRepo.delete(testCommentPlacelist.getId(), testPlacelist.getId(), Placelist.class);
			// Then
			assertEquals(0, getPlacelistTotalComments());
		}

		/**
		 * Should throw exception when deleting place comment from another place
		 */
		@Test
		@DisplayName("Should throw exception when deleting place comment from another place")
		void shouldThrowExceptionWhenDeletingPlaceCommentFromAnotherPlace() {
			// When & Then
			NotExistCommentException necex = assertThrows(NotExistCommentException.class,
					() -> commentRepo.delete(testCommentPlace.getId(), TestConstants.NON_EXISTENT_ID, Place.class));
			assertNotNull(necex.getMessage());
		}

		/**
		 * Should throw exception when deleting placelist comment from another placelist
		 */
		@Test
		@DisplayName("Should throw exception when deleting placelist comment from another placelist")
		void shouldThrowExceptionWhenDeletingPlacelistCommentFromAnotherPlacelist() {
			// When & Then
			NotExistCommentException necex = assertThrows(NotExistCommentException.class, () -> commentRepo
					.delete(testCommentPlacelist.getId(), TestConstants.NON_EXISTENT_ID, Placelist.class));
			assertNotNull(necex.getMessage());
		}

		/**
		 * Should throw exception when comment does not exist
		 */
		@Test
		@DisplayName("Should throw exception when comment does not exist")
		void shouldThrowExceptionWhenCommentDoesNotExist() {
			// When & Then
			NotExistCommentException necex = assertThrows(NotExistCommentException.class,
					() -> commentRepo.delete(TestConstants.NON_EXISTENT_ID, testPlace.getId(), Place.class));
			assertNotNull(necex.getMessage());
		}
	}

	/**
	 * User has commented tests
	 */
	@Nested
	@DisplayName("User has commented tests")
	class HasCommentedTests {

		/**
		 * Should return true when user has already commented the place
		 */
		@Test
		@DisplayName("Should return true when user has already commented the place")
		void shouldReturnTrueWhenUserHasCommentedPlace() throws TechnicalException {
			// When
			Boolean hasCommented = commentRepo.hasCommented(testPlace.getId(), testUser.getId(), Place.class);
			// Then
			assertTrue(hasCommented);
		}

		/**
		 * Should return true when user has already commented the placelist
		 */
		@Test
		@DisplayName("Should return true when user has already commented the placelist")
		void shouldReturnTrueWhenUserHasCommentedPlacelist() throws TechnicalException {
			// When
			Boolean hasCommented = commentRepo.hasCommented(testPlacelist.getId(), testUser.getId(), Placelist.class);
			// Then
			assertTrue(hasCommented);
		}

		/**
		 * Should return false when user has not commented the place
		 */
		@Test
		@DisplayName("Should return false when user has not commented the place")
		void shouldReturnFalseWhenUserHasNotCommentedPlace() throws TechnicalException {
			// Persist uncommented user
			var session = hibernate.openSession();
			try {
				session.persist(uncommentedUser);
				hibernate.commit(session);
			} finally {
				hibernate.rollback(session);
			}
			// When
			Boolean hasCommented = commentRepo.hasCommented(testPlace.getId(), uncommentedUser.getId(), Place.class);
			// Then
			assertFalse(hasCommented);
		}
	}

	/**
	 * Get the persisted total comments of the test place
	 *
	 * @return Integer
	 * @throws TechnicalException
	 */
	private Integer getPlaceTotalComments() throws TechnicalException {
		Integer totalComments = null;
		var session = hibernate.openSession();
		try {
			Place place = session.find(Place.class, testPlace.getId());
			totalComments = place.getTotalComments();
			hibernate.commit(session);
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			throw new RuntimeException("Error during place total comments retrieval");
		}
		return totalComments;
	}

	/**
	 * Get the persisted total comments of the test placelist
	 *
	 * @return Integer
	 * @throws TechnicalException
	 */
	private Integer getPlacelistTotalComments() throws TechnicalException {
		Integer totalComments = null;
		var session = hibernate.openSession();
		try {
			Placelist placelist = session.find(Placelist.class, testPlacelist.getId());
			totalComments = placelist.getTotalComments();
			hibernate.commit(session);
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			throw new RuntimeException("Error during placelist total comments retrieval");
		}
		return totalComments;
	}
}
