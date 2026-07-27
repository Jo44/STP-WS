package fr.stp_ws.data.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.NotExistPlacelistException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PlacelistMode;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.PlacelistPreset;
import fr.stp_ws.fixtures.preset.UserPreset;
import jakarta.persistence.PersistenceException;

/**
 * Placelist repository tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class PlacelistRepoTest {

	private static Hibernate hibernate;
	private static PlacelistRepo placelistRepo;
	private User testUser;
	private Place testPlace;
	private Placelist testPlacelist;
	private User otherPrivatePlacelistOwner;
	private Placelist otherPrivatePlacelist;
	private Placelist newPlacelist;
	private Placelist nonExistentPlacelist;

	/**
	 * Constructor
	 */
	public PlacelistRepoTest() {
		super();
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.TRANSIENT);
		testPlace = TestFixtures.getPlace(PlacePreset.TRANSIENT, testUser);
		testPlacelist = TestFixtures.getPlacelist(PlacelistPreset.TRANSIENT, testUser);
		otherPrivatePlacelistOwner = TestFixtures.getUser(UserPreset.OTHER_TRANSIENT);
		otherPrivatePlacelist = TestFixtures.getPlacelist(PlacelistPreset.PRIVATE, otherPrivatePlacelistOwner);
		newPlacelist = TestFixtures.getPlacelist(PlacelistPreset.NEW, testUser);
		nonExistentPlacelist = TestFixtures.getPlacelist(PlacelistPreset.NON_EXISTENT, testUser);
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
		// Initialize placelist repository
		placelistRepo = new PlacelistRepo(hibernate, HibernateUtils.getLoadingService(), HibernateUtils.getSettings());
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
			// Delete place associations
			session.createNativeMutationQuery("DELETE FROM placelists_places").executeUpdate();
			// Delete placelists
			session.createMutationQuery("DELETE FROM PlacelistUser").executeUpdate();
			// Delete places
			session.createMutationQuery("DELETE FROM PlaceUser").executeUpdate();
			// Delete users
			session.createMutationQuery("DELETE FROM User").executeUpdate();
			hibernate.commit(session);
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			throw new RuntimeException("Error during test data cleanup", pex);
		}
	}

	/**
	 * Get all placelists tests
	 */
	@Nested
	@DisplayName("Get all placelists tests")
	class GetAllTests {

		/**
		 * Should return the user's placelist list
		 */
		@Test
		@DisplayName("Should return the user's placelist list")
		void shouldReturnUserPlacelistsList() throws FunctionalException, TechnicalException {
			// When
			List<Placelist> placelists = placelistRepo.getAll(true, testUser.getId(), EntityCategory.USER, null);
			// Then
			assertNotNull(placelists);
			assertEquals(1, placelists.size());
			assertEquals(testPlacelist.getId(), placelists.get(0).getId());
		}

		/**
		 * Should return the public placelist list
		 */
		@Test
		@DisplayName("Should return the public placelist list")
		void shouldReturnPublicPlacelistsList() throws FunctionalException, TechnicalException {
			// When
			List<Placelist> placelists = placelistRepo.getAll(false, testUser.getId(), EntityCategory.USER, null);
			// Then
			assertNotNull(placelists);
			assertEquals(1, placelists.size());
			assertEquals(testPlacelist.getId(), placelists.get(0).getId());
		}

		/**
		 * Should return the placelist list filtered by type
		 */
		@Test
		@DisplayName("Should return the placelist list filtered by type")
		void shouldReturnPlacelistsListFilteredByType() throws FunctionalException, TechnicalException {
			// When
			List<Placelist> placelists = placelistRepo.getAll(true, testUser.getId(), EntityCategory.USER,
					EntityType.CULTURE);
			// Then
			assertNotNull(placelists);
			assertEquals(1, placelists.size());
			assertEquals(testPlacelist.getId(), placelists.get(0).getId());
			assertEquals(EntityType.CULTURE, placelists.get(0).getType());
		}

		/**
		 * Should not expose user B private placelist to user A
		 */
		@Test
		@DisplayName("Should not expose user B private placelist to user A")
		void shouldNotExposeUserBPrivatePlacelistToUserA() throws FunctionalException, TechnicalException {
			// Given
			var session = hibernate.openSession();
			try {
				session.persist(otherPrivatePlacelistOwner);
				session.persist(otherPrivatePlacelist);
				hibernate.commit(session);
			} catch (PersistenceException pex) {
				hibernate.rollback(session);
				throw new RuntimeException("Error during additional test data persistence", pex);
			}
			// When
			List<Placelist> placelistsVisibleToUserA = placelistRepo.getAll(false, testUser.getId(),
					EntityCategory.USER, null);
			// Then
			assertNotNull(placelistsVisibleToUserA);
			assertFalse(placelistsVisibleToUserA.stream().anyMatch(
					placelist -> placelist.getId() != null && placelist.getId().equals(otherPrivatePlacelist.getId())));
		}
	}

	/**
	 * Get placelist by id tests
	 */
	@Nested
	@DisplayName("Get placelist by id tests")
	class GetOneTests {

		/**
		 * Should return an existing placelist
		 */
		@Test
		@DisplayName("Should return an existing placelist")
		void shouldReturnExistingPlacelist() throws FunctionalException, TechnicalException {
			// When
			Placelist placelist = placelistRepo.get(testPlacelist.getId(), PlacelistMode.WITHOUT_PLACES,
					CommentMode.NONE);
			// Then
			assertNotNull(placelist);
			assertEquals(testPlacelist.getId(), placelist.getId());
			assertEquals(testPlacelist.getType(), placelist.getType());
			assertEquals(testPlacelist.getTitle(), placelist.getTitle());
		}

		/**
		 * Should throw exception when placelist does not exist
		 */
		@Test
		@DisplayName("Should throw exception when placelist does not exist")
		void shouldThrowExceptionWhenPlacelistDoesNotExist() {
			// When & Then
			NotExistPlacelistException nepex = assertThrows(NotExistPlacelistException.class, () -> placelistRepo
					.get(TestConstants.NON_EXISTENT_ID, PlacelistMode.WITHOUT_PLACES, CommentMode.NONE));
			assertNotNull(nepex.getMessage());
		}
	}

	/**
	 * Add placelist tests
	 */
	@Nested
	@DisplayName("Add placelist tests")
	class AddTests {

		/**
		 * Should add a new placelist
		 */
		@Test
		@DisplayName("Should add a new placelist")
		void shouldAddNewPlacelist() throws FunctionalException, TechnicalException {
			// When
			Placelist addedPlacelist = placelistRepo.add(newPlacelist);
			// Then
			assertNotNull(addedPlacelist);
			assertNotNull(addedPlacelist.getId());
			assertEquals(newPlacelist.getType(), addedPlacelist.getType());
			assertEquals(newPlacelist.getTitle(), addedPlacelist.getTitle());
		}
	}

	/**
	 * Update placelist tests
	 */
	@Nested
	@DisplayName("Update placelist tests")
	class UpdateTests {

		/**
		 * Should update an existing placelist
		 */
		@Test
		@DisplayName("Should update an existing placelist")
		void shouldUpdateExistingPlacelist() throws FunctionalException, TechnicalException {
			// Given
			Placelist placelistToUpdate = placelistRepo.get(testPlacelist.getId(), PlacelistMode.WITHOUT_PLACES,
					CommentMode.NONE);
			TestFixtures.applyPlacelistUpdate(placelistToUpdate);
			// When
			Placelist updatedPlacelist = placelistRepo.update(placelistToUpdate);
			// Then
			assertNotNull(updatedPlacelist);
			assertEquals(placelistToUpdate.getId(), updatedPlacelist.getId());
			assertEquals(EntityType.CULTURE, updatedPlacelist.getType());
			assertEquals("Updated Title", updatedPlacelist.getTitle());
			assertEquals("Updated Description", updatedPlacelist.getDescription());
		}

		/**
		 * Should throw exception when placelist does not exist
		 */
		@Test
		@DisplayName("Should throw exception when placelist does not exist")
		void shouldThrowExceptionWhenPlacelistDoesNotExist() {
			// When & Then
			NotExistPlacelistException nepex = assertThrows(NotExistPlacelistException.class,
					() -> placelistRepo.update(nonExistentPlacelist));
			assertNotNull(nepex.getMessage());
		}
	}

	/**
	 * Delete placelist tests
	 */
	@Nested
	@DisplayName("Delete placelist tests")
	class DeleteTests {

		/**
		 * Should delete an existing placelist
		 */
		@Test
		@DisplayName("Should delete an existing placelist")
		void shouldDeleteExistingPlacelist() throws FunctionalException, TechnicalException {
			// When
			Placelist deletedPlacelist = placelistRepo.delete(testPlacelist.getId());
			// Then
			assertNotNull(deletedPlacelist);
			assertEquals(testPlacelist.getId(), deletedPlacelist.getId());
		}

		/**
		 * Should throw exception when placelist does not exist
		 */
		@Test
		@DisplayName("Should throw exception when placelist does not exist")
		void shouldThrowExceptionWhenPlacelistDoesNotExist() {
			// When & Then
			NotExistPlacelistException nepex = assertThrows(NotExistPlacelistException.class,
					() -> placelistRepo.delete(TestConstants.NON_EXISTENT_ID));
			assertNotNull(nepex.getMessage());
		}
	}

	/**
	 * Places in placelist tests
	 */
	@Nested
	@DisplayName("Places in placelist tests")
	class PlacesTests {

		/**
		 * Should increment placelist total places when adding a place
		 */
		@Test
		@DisplayName("Should increment placelist total places when adding a place")
		void shouldIncrementPlacelistTotalPlacesWhenAddingPlace() throws FunctionalException, TechnicalException {
			// When
			placelistRepo.addPlace(testPlacelist.getId(), testPlace.getId());
			// Then
			assertEquals(1, getPlacelistTotalPlaces());
		}

		/**
		 * Should decrement placelist total places when removing a place
		 */
		@Test
		@DisplayName("Should decrement placelist total places when removing a place")
		void shouldDecrementPlacelistTotalPlacesWhenRemovingPlace() throws FunctionalException, TechnicalException {
			// Given
			placelistRepo.addPlace(testPlacelist.getId(), testPlace.getId());
			// When
			placelistRepo.removePlace(testPlacelist.getId(), testPlace.getId());
			// Then
			assertEquals(0, getPlacelistTotalPlaces());
		}
	}

	/**
	 * Count placelists tests
	 */
	@Nested
	@DisplayName("Count placelists tests")
	class CountTests {

		/**
		 * Should return the number of placelists for a user
		 */
		@Test
		@DisplayName("Should return the number of placelists for a user")
		void shouldReturnUserPlacelistsCount() throws TechnicalException {
			// When
			Integer count = placelistRepo.count(testUser.getId());
			// Then
			assertNotNull(count);
			assertEquals(1, count);
		}

		/**
		 * Should return zero places in placelist when none are associated
		 */
		@Test
		@DisplayName("Should return zero places in placelist when none are associated")
		void shouldReturnZeroPlacesInPlacelistWhenEmpty() throws TechnicalException {
			// When
			Integer placeCount = placelistRepo.countPlacesIn(testPlacelist.getId());
			// Then
			assertNotNull(placeCount);
			assertEquals(0, placeCount);
		}
	}

	/**
	 * Get the persisted total places of the test placelist
	 *
	 * @return Integer
	 * @throws TechnicalException
	 */
	private Integer getPlacelistTotalPlaces() throws TechnicalException {
		// Retrieve the persisted total places of the test placelist
		Integer totalPlaces = null;
		var session = hibernate.openSession();
		try {
			// Retrieve the persisted placelist
			Placelist placelist = session.find(Placelist.class, testPlacelist.getId());
			totalPlaces = placelist.getTotalPlaces();
			hibernate.commit(session);
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			throw new RuntimeException("Error during placelist total places retrieval", pex);
		}
		return totalPlaces;
	}
}
