package fr.stp_ws.data.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import fr.stp_ws.data.model.Photo;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.NotExistPhotoException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.PhotoPreset;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.UserPreset;
import jakarta.persistence.PersistenceException;

/**
 * Photo repository tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class PhotoRepoTest {

	private static Hibernate hibernate;
	private static PhotoRepo photoRepo;
	private User testUser;
	private Place testPlace;
	private Photo testPhoto;
	private Photo newPhoto;
	private Place nonExistentPlace;
	private Photo photoWithNonExistentPlace;

	/**
	 * Constructor
	 */
	public PhotoRepoTest() {
		super();
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.TRANSIENT);
		testPlace = TestFixtures.getPlace(PlacePreset.TRANSIENT, testUser);
		testPhoto = TestFixtures.getPhoto(PhotoPreset.TRANSIENT, testPlace);
		newPhoto = TestFixtures.getPhoto(PhotoPreset.TRANSIENT, testPlace);
		nonExistentPlace = TestFixtures.getPlace(PlacePreset.NON_EXISTENT, testUser);
		photoWithNonExistentPlace = TestFixtures.getPhoto(PhotoPreset.TRANSIENT, nonExistentPlace);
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
		// Initialize photo repository
		photoRepo = new PhotoRepo(hibernate, HibernateUtils.getLoadingService(), HibernateUtils.getSettings());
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
			// Add place
			session.persist(testPlace);
			// Add photo
			session.persist(testPhoto);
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
			// Delete photos
			session.createMutationQuery("DELETE FROM Photo").executeUpdate();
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
	 * Get all photos tests
	 */
	@Nested
	@DisplayName("Get all photos tests")
	class GetAllTests {

		/**
		 * Should return a list of photos for a place
		 */
		@Test
		@DisplayName("Should return a list of photos for a place")
		void shouldReturnPhotosListForPlace() throws TechnicalException, FunctionalException {
			// When
			List<Photo> photos = photoRepo.getAll(testPlace.getId(), testUser.getId());
			// Then
			assertNotNull(photos);
			assertEquals(1, photos.size());
			assertEquals(testPhoto.getId(), photos.get(0).getId());
		}
	}

	/**
	 * Get photo by id tests
	 */
	@Nested
	@DisplayName("Get photo by id tests")
	class GetTests {

		/**
		 * Should return an existing photo
		 */
		@Test
		@DisplayName("Should return an existing photo")
		void shouldReturnExistingPhoto() throws FunctionalException, TechnicalException {
			// When
			Photo photo = photoRepo.get(testPhoto.getId(), testPlace.getId());
			// Then
			assertNotNull(photo);
			assertEquals(testPhoto.getId(), photo.getId());
		}

		/**
		 * Should throw exception when photo belongs to another place
		 */
		@Test
		@DisplayName("Should throw exception when photo belongs to another place")
		void shouldThrowExceptionWhenPhotoBelongsToAnotherPlace() throws FunctionalException {
			// When & Then
			NotExistPhotoException nepex = assertThrows(NotExistPhotoException.class,
					() -> photoRepo.get(testPhoto.getId(), TestConstants.NON_EXISTENT_ID));
			assertNotNull(nepex.getMessage());
		}

		/**
		 * Should throw exception when photo does not exist
		 */
		@Test
		@DisplayName("Should throw exception when photo does not exist")
		void shouldThrowExceptionWhenPhotoDoesNotExist() throws FunctionalException {
			// When & Then
			NotExistPhotoException nepex = assertThrows(NotExistPhotoException.class,
					() -> photoRepo.get(TestConstants.NON_EXISTENT_ID, testPlace.getId()));
			assertNotNull(nepex.getMessage());
		}
	}

	/**
	 * Add photo tests
	 */
	@Nested
	@DisplayName("Add photo tests")
	class AddTests {

		/**
		 * Should add a photo to a place
		 */
		@Test
		@DisplayName("Should add a photo to a place")
		void shouldAddPhotoToPlace() throws FunctionalException, TechnicalException {
			// Given
			Integer previousTotal = testPlace.getTotalPhotos();
			// When
			Photo addedPhoto = photoRepo.add(newPhoto);
			// Then
			assertNotNull(addedPhoto);
			assertEquals(newPhoto.getUrl(), addedPhoto.getUrl());
			var session = hibernate.openSession();
			Place updatedPlace = session.find(Place.class, testPlace.getId());
			hibernate.commit(session);
			assertEquals(previousTotal + 1, updatedPlace.getTotalPhotos());
		}

		/**
		 * Should throw exception when adding a photo to a non-existent place
		 */
		@Test
		@DisplayName("Should throw exception when adding a photo to a non-existent place")
		void shouldThrowExceptionWhenAddingPhotoToNonExistentPlace() {
			// When & Then
			TechnicalException tecex = assertThrows(TechnicalException.class,
					() -> photoRepo.add(photoWithNonExistentPlace));
			assertNotNull(tecex.getMessage());
		}
	}

	/**
	 * Delete photo tests
	 */
	@Nested
	@DisplayName("Delete photo tests")
	class DeleteTests {

		/**
		 * Should delete a photo
		 */
		@Test
		@DisplayName("Should delete a photo")
		void shouldDeletePhoto() throws FunctionalException, TechnicalException {
			// Given
			Integer previousTotal = testPlace.getTotalPhotos();
			// When
			Photo deletedPhoto = photoRepo.delete(testPhoto.getId(), testPlace.getId());
			// Then
			assertNotNull(deletedPhoto);
			assertEquals(testPhoto.getId(), deletedPhoto.getId());
			var session = hibernate.openSession();
			Place updatedPlace = session.find(Place.class, testPlace.getId());
			hibernate.commit(session);
			assertEquals(Math.max(0, previousTotal - 1), updatedPlace.getTotalPhotos());
		}

		/**
		 * Should throw exception when deleting photo from another place
		 */
		@Test
		@DisplayName("Should throw exception when deleting photo from another place")
		void shouldThrowExceptionWhenDeletingPhotoFromAnotherPlace() throws FunctionalException {
			// When & Then
			NotExistPhotoException nepex = assertThrows(NotExistPhotoException.class,
					() -> photoRepo.delete(testPhoto.getId(), TestConstants.NON_EXISTENT_ID));
			assertNotNull(nepex.getMessage());
		}

		/**
		 * Should throw exception when photo does not exist
		 */
		@Test
		@DisplayName("Should throw exception when photo does not exist")
		void shouldThrowExceptionWhenPhotoDoesNotExist() throws FunctionalException {
			// When & Then
			NotExistPhotoException nepex = assertThrows(NotExistPhotoException.class,
					() -> photoRepo.delete(TestConstants.NON_EXISTENT_ID, testPlace.getId()));
			assertNotNull(nepex.getMessage());
		}
	}

	/**
	 * Count photos tests
	 */
	@Nested
	@DisplayName("Count photos tests")
	class CountTests {

		/**
		 * Should return the number of photos for a place
		 */
		@Test
		@DisplayName("Should return the number of photos for a place")
		void shouldReturnPhotoCount() throws TechnicalException {
			// When
			Integer count = photoRepo.count(testPlace.getId());
			// Then
			assertNotNull(count);
			assertEquals(1, count);
		}
	}
}
