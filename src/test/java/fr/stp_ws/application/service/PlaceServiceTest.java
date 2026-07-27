package fr.stp_ws.application.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.stp_ws.application.config.ILimitsProvider;
import fr.stp_ws.data.model.CommentPlace;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.AlreadyCommentedPlaceException;
import fr.stp_ws.domain.exception.MaxPhotoException;
import fr.stp_ws.domain.exception.MaxPlaceException;
import fr.stp_ws.domain.exception.RestrictedAccessException;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.CommentPreset;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.UserPreset;

/**
 * Place service tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class PlaceServiceTest {

	@InjectMocks
	private PlaceService placeService;
	@Spy
	private ILimitsProvider limitsProvider;

	private User testUser;
	private User testOtherUser;
	private User testTourist;
	private Place testUserPlace;
	private Place testTouristPlace;
	private Place testInvisiblePlace;
	private CommentPlace testUserComment;
	private CommentPlace testOtherUserComment;

	/**
	 * Constructor
	 */
	public PlaceServiceTest() {
		// Initialize test limits provider
		limitsProvider = TestFixtures.getLimitsProvider();
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testOtherUser = TestFixtures.getUser(UserPreset.OTHER);
		testTourist = TestFixtures.getUser(UserPreset.TOURIST);
		testUserPlace = TestFixtures.getPlace(PlacePreset.DEFAULT, testUser);
		testTouristPlace = TestFixtures.getPlace(PlacePreset.TOURIST, testTourist);
		testInvisiblePlace = TestFixtures.getPlace(PlacePreset.INVISIBLE, testUser);
		testUserComment = (CommentPlace) TestFixtures.getComment(CommentPreset.PLACE, testUser, testUserPlace);
		testOtherUserComment = (CommentPlace) TestFixtures.getComment(CommentPreset.PLACE, testOtherUser,
				testUserPlace);
	}

	/**
	 * Ownership checks tests
	 */
	@Nested
	@DisplayName("Ownership checks tests")
	class IsOwnerTests {

		/**
		 * Should return true when user is owner
		 */
		@Test
		@DisplayName("Should return true when user is owner")
		void shouldReturnTrueWhenUserIsOwner() {
			// When
			boolean isOwner = placeService.isOwner(testUser, testUserPlace);
			// Then
			assertTrue(isOwner);
		}

		/**
		 * Should return false when user is not owner
		 */
		@Test
		@DisplayName("Should return false when user is not owner")
		void shouldReturnFalseWhenUserIsNotOwner() {
			// When
			boolean isOwner = placeService.isOwner(testOtherUser, testUserPlace);
			// Then
			assertFalse(isOwner);
		}
	}

	/**
	 * Visibility checks tests
	 */
	@Nested
	@DisplayName("Visibility checks tests")
	class IsVisibleTests {

		/**
		 * Should return true when place is visible
		 */
		@Test
		@DisplayName("Should return true when place is visible")
		void shouldReturnTrueWhenPlaceIsVisible() {
			// When
			boolean isVisible = placeService.isVisible(testUserPlace);
			// Then
			assertTrue(isVisible);
		}

		/**
		 * Should return false when place is not visible
		 */
		@Test
		@DisplayName("Should return false when place is not visible")
		void shouldReturnFalseWhenPlaceIsNotVisible() {
			// When
			boolean isVisible = placeService.isVisible(testInvisiblePlace);
			// Then
			assertFalse(isVisible);
		}
	}

	/**
	 * Get permission tests
	 */
	@Nested
	@DisplayName("Get permission tests")
	class CanGetTests {

		/**
		 * Should not throw when user is owner
		 */
		@Test
		@DisplayName("Should not throw when user is owner")
		void shouldNotThrowWhenUserIsOwner() throws RestrictedAccessException {
			// When & Then
			assertDoesNotThrow(() -> placeService.canGet(testUser, testUserPlace));
		}

		/**
		 * Should not throw when place is visible
		 */
		@Test
		@DisplayName("Should not throw when place is visible")
		void shouldNotThrowWhenPlaceIsVisible() throws RestrictedAccessException {
			// When & Then
			assertDoesNotThrow(() -> placeService.canGet(testOtherUser, testUserPlace));
		}

		/**
		 * Should throw exception when user is not owner and place is not visible
		 */
		@Test
		@DisplayName("Should throw exception when user is not owner and place is not visible")
		void shouldThrowExceptionWhenUserIsNotOwnerAndPlaceIsNotVisible() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeService.canGet(testOtherUser, testInvisiblePlace));
			assertNotNull(raex.getMessage());
		}
	}

	/**
	 * Add permission tests
	 */
	@Nested
	@DisplayName("Add permission tests")
	class CanAddTests {

		/**
		 * Should not throw when user is owner and place count below limit
		 */
		@Test
		@DisplayName("Should not throw when user is owner and place count below limit")
		void shouldNotThrowWhenUserIsOwnerAndPlaceCountBelowLimit() {
			// When & Then
			assertDoesNotThrow(() -> placeService.canAdd(testUser, testUserPlace, TestConstants.USER_MAX_PLACES - 1));
		}

		/**
		 * Should throw exception when user is owner and place count above limit
		 */
		@Test
		@DisplayName("Should throw exception when user is owner and place count above limit")
		void shouldThrowExceptionWhenUserIsOwnerAndPlaceCountAboveLimit() {
			// When & Then
			MaxPlaceException mpex = assertThrows(MaxPlaceException.class,
					() -> placeService.canAdd(testUser, testUserPlace, TestConstants.USER_MAX_PLACES));
			assertNotNull(mpex.getMessage());
		}

		/**
		 * Should not throw when tourist office is owner and place count below limit
		 */
		@Test
		@DisplayName("Should not throw when tourist office is owner and place count below limit")
		void shouldNotThrowWhenTouristOfficeIsOwnerAndPlaceCountBelowLimit() {
			// When & Then
			assertDoesNotThrow(
					() -> placeService.canAdd(testTourist, testTouristPlace, TestConstants.TOURIST_MAX_PLACES - 1));
		}

		/**
		 * Should throw exception when tourist office is owner and place count above
		 * limit
		 */
		@Test
		@DisplayName("Should throw exception when tourist office is owner and place count above limit")
		void shouldThrowExceptionWhenTouristOfficeIsOwnerAndPlaceCountAboveLimit() {
			// When & Then
			MaxPlaceException mpex = assertThrows(MaxPlaceException.class,
					() -> placeService.canAdd(testTourist, testTouristPlace, TestConstants.TOURIST_MAX_PLACES));
			assertNotNull(mpex.getMessage());
		}

		/**
		 * Should throw exception when user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when user is not owner")
		void shouldThrowExceptionWhenUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeService.canAdd(testOtherUser, testUserPlace, 0));
			assertNotNull(raex.getMessage());
		}
	}

	/**
	 * Update permission tests
	 */
	@Nested
	@DisplayName("Update permission tests")
	class CanUpdateTests {

		/**
		 * Should not throw when user is owner
		 */
		@Test
		@DisplayName("Should not throw when user is owner")
		void shouldNotThrowWhenUserIsOwner() throws RestrictedAccessException {
			// When & Then
			assertDoesNotThrow(() -> placeService.canUpdate(testUser, testUserPlace));
		}

		/**
		 * Should throw exception when user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when user is not owner")
		void shouldThrowExceptionWhenUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeService.canUpdate(testOtherUser, testUserPlace));
			assertNotNull(raex.getMessage());
		}
	}

	/**
	 * Delete permission tests
	 */
	@Nested
	@DisplayName("Delete permission tests")
	class CanDeleteTests {

		/**
		 * Should not throw when user is owner
		 */
		@Test
		@DisplayName("Should not throw when user is owner")
		void shouldNotThrowWhenUserIsOwner() throws RestrictedAccessException {
			// When & Then
			assertDoesNotThrow(() -> placeService.canDelete(testUser, testUserPlace));
		}

		/**
		 * Should throw exception when user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when user is not owner")
		void shouldThrowExceptionWhenUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeService.canDelete(testOtherUser, testUserPlace));
			assertNotNull(raex.getMessage());
		}
	}

	/**
	 * Add comment permission tests
	 */
	@Nested
	@DisplayName("Add comment permission tests")
	class CanAddCommentTests {

		/**
		 * Should not throw when user can comment
		 */
		@Test
		@DisplayName("Should not throw when user can comment")
		void shouldNotThrowWhenUserCanComment() throws AlreadyCommentedPlaceException, RestrictedAccessException {
			// When & Then
			assertDoesNotThrow(() -> placeService.canAddComment(testUser, testUserPlace, false));
		}

		/**
		 * Should throw exception when user has already commented
		 */
		@Test
		@DisplayName("Should throw exception when user has already commented")
		void shouldThrowExceptionWhenUserHasAlreadyCommented() {
			// When & Then
			AlreadyCommentedPlaceException acpex = assertThrows(AlreadyCommentedPlaceException.class,
					() -> placeService.canAddComment(testUser, testUserPlace, true));
			assertNotNull(acpex.getMessage());
		}

		/**
		 * Should throw exception when place is not visible and user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when place is not visible and user is not owner")
		void shouldThrowExceptionWhenPlaceIsNotVisibleAndUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeService.canAddComment(testOtherUser, testInvisiblePlace, false));
			assertNotNull(raex.getMessage());
		}
	}

	/**
	 * Delete comment permission tests
	 */
	@Nested
	@DisplayName("Delete comment permission tests")
	class CanDeleteCommentTests {

		/**
		 * Should not throw when user is comment owner
		 */
		@Test
		@DisplayName("Should not throw when user is comment owner")
		void shouldNotThrowWhenUserIsCommentOwner() throws RestrictedAccessException {
			// When & Then
			assertDoesNotThrow(() -> placeService.canDeleteComment(testUser, testUserPlace, testUserComment));
		}

		/**
		 * Should throw exception when place is not visible and user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when place is not visible and user is not owner")
		void shouldThrowExceptionWhenPlaceIsNotVisibleAndUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeService.canDeleteComment(testOtherUser, testInvisiblePlace, testUserComment));
			assertNotNull(raex.getMessage());
		}

		/**
		 * Should throw exception when user is not comment owner
		 */
		@Test
		@DisplayName("Should throw exception when user is not comment owner")
		void shouldThrowExceptionWhenUserIsNotCommentOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeService.canDeleteComment(testUser, testUserPlace, testOtherUserComment));
			assertNotNull(raex.getMessage());
		}
	}

	/**
	 * Add photo permission tests
	 */
	@Nested
	@DisplayName("Add photo permission tests")
	class CanAddPhotoTests {

		/**
		 * Should not throw when user is owner and photo count below limit
		 */
		@Test
		@DisplayName("Should not throw when user is owner and photo count below limit")
		void shouldNotThrowWhenUserIsOwnerAndPhotoCountBelowLimit() {
			// When & Then
			assertDoesNotThrow(() -> placeService.canAddPhoto(testUser, testUserPlace,
					TestConstants.USER_MAX_PHOTOS_PER_PLACE - 1));
		}

		/**
		 * Should not throw when tourist office is owner and photo count below limit
		 */
		@Test
		@DisplayName("Should not throw when tourist office is owner and photo count below limit")
		void shouldNotThrowWhenTouristOfficeIsOwnerAndPhotoCountBelowLimit() {
			// When & Then
			assertDoesNotThrow(() -> placeService.canAddPhoto(testTourist, testTouristPlace,
					TestConstants.TOURSIT_MAX_PHOTOS_PER_PLACE - 1));
		}

		/**
		 * Should throw exception when user is owner and photo count above limit
		 */
		@Test
		@DisplayName("Should throw exception when user is owner and photo count above limit")
		void shouldThrowExceptionWhenUserIsOwnerAndPhotoCountAboveLimit() {
			// When & Then
			MaxPhotoException mpex = assertThrows(MaxPhotoException.class,
					() -> placeService.canAddPhoto(testUser, testUserPlace, TestConstants.USER_MAX_PHOTOS_PER_PLACE));
			assertNotNull(mpex.getMessage());
		}

		/**
		 * Should throw exception when tourist office is owner and photo count above
		 * limit
		 */
		@Test
		@DisplayName("Should throw exception when tourist office is owner and photo count above limit")
		void shouldThrowExceptionWhenTouristOfficeIsOwnerAndPhotoCountAboveLimit() {
			// When & Then
			MaxPhotoException mpex = assertThrows(MaxPhotoException.class, () -> placeService.canAddPhoto(testTourist,
					testTouristPlace, TestConstants.TOURSIT_MAX_PHOTOS_PER_PLACE));
			assertNotNull(mpex.getMessage());
		}

		/**
		 * Should throw exception when user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when user is not owner")
		void shouldThrowExceptionWhenUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class, () -> placeService
					.canAddPhoto(testOtherUser, testUserPlace, TestConstants.USER_MAX_PHOTOS_PER_PLACE - 1));
			assertNotNull(raex.getMessage());
		}
	}

	/**
	 * Delete photo permission tests
	 */
	@Nested
	@DisplayName("Delete photo permission tests")
	class CanDeletePhotoTests {

		/**
		 * Should not throw when user is owner
		 */
		@Test
		@DisplayName("Should not throw when user is owner")
		void shouldNotThrowWhenUserIsOwner() throws RestrictedAccessException {
			// When & Then
			assertDoesNotThrow(() -> placeService.canDeletePhoto(testUser, testUserPlace));
		}

		/**
		 * Should throw exception when user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when user is not owner")
		void shouldThrowExceptionWhenUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeService.canDeletePhoto(testOtherUser, testUserPlace));
			assertNotNull(raex.getMessage());
		}
	}
}
