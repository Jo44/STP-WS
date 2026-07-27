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
import fr.stp_ws.domain.exception.NotExistPlaceException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PhotoMode;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.UserPreset;
import jakarta.persistence.PersistenceException;

/**
 * Place repository tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class PlaceRepoTest {

	private static Hibernate hibernate;
	private static PlaceRepo placeRepo;
	private User testUser;
	private Place testPlace;
	private User otherPrivatePlaceOwner;
	private Place otherPrivatePlace;
	private Place newPlace;
	private Place nonExistentPlace;
	private User associatedPlacelistOwner;
	private Placelist placelistContainingTestPlace;

	/**
	 * Constructor
	 */
	public PlaceRepoTest() {
		super();
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.TRANSIENT);
		testPlace = TestFixtures.getPlace(PlacePreset.TRANSIENT, testUser);
		otherPrivatePlaceOwner = TestFixtures.getUser(UserPreset.OTHER_TRANSIENT);
		otherPrivatePlace = TestFixtures.getPlace(PlacePreset.PRIVATE, otherPrivatePlaceOwner);
		newPlace = TestFixtures.getPlace(PlacePreset.NEW, testUser);
		nonExistentPlace = TestFixtures.getPlace(PlacePreset.NON_EXISTENT, testUser);
		associatedPlacelistOwner = TestFixtures.getUser(UserPreset.OTHER_TRANSIENT);
		placelistContainingTestPlace = TestFixtures.getPlacelistWithPlace(associatedPlacelistOwner, testPlace);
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
		// Initialize place repository
		placeRepo = new PlaceRepo(hibernate, HibernateUtils.getLoadingService(), HibernateUtils.getSettings());
	}

	/**
	 * Tear down class fixtures
	 *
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
			// Add place
			session.persist(testPlace);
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
	 * Get all places tests
	 */
	@Nested
	@DisplayName("Get all places tests")
	class GetAllTests {

		/**
		 * Should return the user's place list
		 */
		@Test
		@DisplayName("Should return the user's place list")
		void shouldReturnUserPlacesList() throws FunctionalException, TechnicalException {
			// When
			List<Place> places = placeRepo.getAll(true, testUser.getId(), EntityCategory.USER, null, 48.0, 49.0, 2.0,
					3.0);
			// Then
			assertNotNull(places);
			assertEquals(1, places.size());
			assertEquals(testPlace.getId(), places.get(0).getId());
		}

		/**
		 * Should return the public place list
		 */
		@Test
		@DisplayName("Should return the public place list")
		void shouldReturnPublicPlacesList() throws FunctionalException, TechnicalException {
			// When
			List<Place> places = placeRepo.getAll(false, testUser.getId(), EntityCategory.USER, null, 48.0, 49.0, 2.0,
					3.0);
			// Then
			assertNotNull(places);
			assertEquals(1, places.size());
			assertEquals(testPlace.getId(), places.get(0).getId());
		}

		/**
		 * Should return the place list filtered by type
		 */
		@Test
		@DisplayName("Should return the place list filtered by type")
		void shouldReturnPlacesListFilteredByType() throws FunctionalException, TechnicalException {
			// When
			List<Place> places = placeRepo.getAll(true, testUser.getId(), EntityCategory.USER, EntityType.CULTURE, 48.0,
					49.0, 2.0, 3.0);
			// Then
			assertNotNull(places);
			assertEquals(1, places.size());
			assertEquals(testPlace.getId(), places.get(0).getId());
			assertEquals(EntityType.CULTURE, places.get(0).getType());
		}

		/**
		 * Should not expose user B private place to user A
		 */
		@Test
		@DisplayName("Should not expose user B private place to user A")
		void shouldNotExposeUserBPrivatePlaceToUserA() throws FunctionalException, TechnicalException {
			// Given
			var session = hibernate.openSession();
			try {
				session.persist(otherPrivatePlaceOwner);
				session.persist(otherPrivatePlace);
				hibernate.commit(session);
			} catch (PersistenceException pex) {
				hibernate.rollback(session);
				throw new RuntimeException("Error during additional test data persistence", pex);
			}
			// When
			List<Place> placesVisibleToUserA = placeRepo.getAll(false, testUser.getId(), EntityCategory.USER, null,
					48.0, 49.0, 2.0, 3.0);
			// Then
			assertNotNull(placesVisibleToUserA);
			assertFalse(placesVisibleToUserA.stream()
					.anyMatch(place -> place.getId() != null && place.getId().equals(otherPrivatePlace.getId())));
		}
	}

	/**
	 * Get place by id tests
	 */
	@Nested
	@DisplayName("Get place by id tests")
	class GetTests {

		/**
		 * Should return an existing place
		 */
		@Test
		@DisplayName("Should return an existing place")
		void shouldReturnExistingPlace() throws FunctionalException, TechnicalException {
			// When
			Place place = placeRepo.get(testPlace.getId(), CommentMode.NONE, PhotoMode.NONE);
			// Then
			assertNotNull(place);
			assertEquals(testPlace.getId(), place.getId());
			assertEquals(testPlace.getType(), place.getType());
			assertEquals(testPlace.getTitle(), place.getTitle());
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() {
			// When & Then
			NotExistPlaceException nepex = assertThrows(NotExistPlaceException.class,
					() -> placeRepo.get(TestConstants.NON_EXISTENT_ID, CommentMode.NONE, PhotoMode.NONE));
			assertNotNull(nepex.getMessage());
		}
	}

	/**
	 * Add place tests
	 */
	@Nested
	@DisplayName("Add place tests")
	class AddTests {

		/**
		 * Should add a new place
		 */
		@Test
		@DisplayName("Should add a new place")
		void shouldAddNewPlace() throws FunctionalException, TechnicalException {
			// When
			Place addedPlace = placeRepo.add(newPlace);
			// Then
			assertNotNull(addedPlace);
			assertNotNull(addedPlace.getId());
			assertEquals(newPlace.getType(), addedPlace.getType());
			assertEquals(newPlace.getTitle(), addedPlace.getTitle());
		}
	}

	/**
	 * Update place tests
	 */
	@Nested
	@DisplayName("Update place tests")
	class UpdateTests {

		/**
		 * Should update an existing place
		 */
		@Test
		@DisplayName("Should update an existing place")
		void shouldUpdateExistingPlace() throws FunctionalException, TechnicalException {
			// Given
			Place placeToUpdate = placeRepo.get(testPlace.getId(), CommentMode.NONE, PhotoMode.NONE);
			TestFixtures.applyPlaceUpdate(placeToUpdate);
			// When
			Place updatedPlace = placeRepo.update(placeToUpdate);
			// Then
			assertNotNull(updatedPlace);
			assertEquals(placeToUpdate.getId(), updatedPlace.getId());
			assertEquals(EntityType.CULTURE, updatedPlace.getType());
			assertEquals("Updated Title", updatedPlace.getTitle());
			assertEquals("09:00 - 18:00", updatedPlace.getOpeningHours());
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() {
			// When & Then
			NotExistPlaceException nepex = assertThrows(NotExistPlaceException.class,
					() -> placeRepo.update(nonExistentPlace));
			assertNotNull(nepex.getMessage());
		}
	}

	/**
	 * Delete place tests
	 */
	@Nested
	@DisplayName("Delete place tests")
	class DeleteTests {

		/**
		 * Should delete an existing place
		 */
		@Test
		@DisplayName("Should delete an existing place")
		void shouldDeleteExistingPlace() throws FunctionalException, TechnicalException {
			// When
			Place deletedPlace = placeRepo.delete(testPlace.getId());
			// Then
			assertNotNull(deletedPlace);
			assertEquals(testPlace.getId(), deletedPlace.getId());
		}

		/**
		 * Should remove deleted place from associated placelists and update total
		 * places
		 */
		@Test
		@DisplayName("Should remove deleted place from associated placelists and update total places")
		void shouldRemoveDeletedPlaceFromAssociatedPlacelistsAndUpdateTotalPlaces()
				throws FunctionalException, TechnicalException {
			// Given
			Integer placelistId = createOtherUserPlacelistContainingTestPlace();
			// When
			placeRepo.delete(testPlace.getId());
			// Then
			assertPlacelistDoesNotContainDeletedPlace(placelistId);
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() {
			// When & Then
			NotExistPlaceException nepex = assertThrows(NotExistPlaceException.class,
					() -> placeRepo.delete(TestConstants.NON_EXISTENT_ID));
			assertNotNull(nepex.getMessage());
		}
	}

	/**
	 * Create a placelist owned by another user and containing the test place
	 *
	 * @return Integer
	 * @throws TechnicalException
	 */
	private Integer createOtherUserPlacelistContainingTestPlace() throws TechnicalException {
		Integer placelistId = null;
		var session = hibernate.openSession();
		try {
			// Retrieve and reattach place
			Place place = session.find(Place.class, testPlace.getId());
			placelistContainingTestPlace.getPlaces().clear();
			placelistContainingTestPlace.getPlaces().add(place);
			// Persist other user and placelist
			session.persist(associatedPlacelistOwner);
			session.persist(placelistContainingTestPlace);
			hibernate.commit(session);
			placelistId = placelistContainingTestPlace.getId();
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			throw new RuntimeException("Error during associated placelist persistence", pex);
		}
		return placelistId;
	}

	/**
	 * Count places tests
	 */
	@Nested
	@DisplayName("Count places tests")
	class CountTests {

		/**
		 * Should return the number of places for a user
		 */
		@Test
		@DisplayName("Should return the number of places for a user")
		void shouldReturnUserPlacesCount() throws TechnicalException {
			// When
			Integer count = placeRepo.count(testUser.getId());
			// Then
			assertNotNull(count);
			assertEquals(1, count);
		}
	}

	/**
	 * Assert the placelist survived the place deletion and no longer contains it
	 *
	 * @param placelistId Integer
	 * @throws TechnicalException
	 */
	private void assertPlacelistDoesNotContainDeletedPlace(Integer placelistId) throws TechnicalException {
		var session = hibernate.openSession();
		try {
			Placelist placelist = session.find(Placelist.class, placelistId);
			assertNotNull(placelist);
			assertEquals(0, placelist.getTotalPlaces());
			assertFalse(placelist.getPlaces().stream()
					.anyMatch(place -> place.getId() != null && place.getId().equals(testPlace.getId())));
			hibernate.commit(session);
		} catch (PersistenceException pex) {
			hibernate.rollback(session);
			throw new RuntimeException("Error during placelist assertion", pex);
		}
	}
}
