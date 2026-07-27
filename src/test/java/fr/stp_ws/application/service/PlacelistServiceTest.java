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
import fr.stp_ws.data.model.CommentPlacelist;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.AlreadyCommentedPlacelistException;
import fr.stp_ws.domain.exception.MaxPlaceByPlacelistException;
import fr.stp_ws.domain.exception.MaxPlacelistException;
import fr.stp_ws.domain.exception.RestrictedAccessException;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.CommentPreset;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.PlacelistPreset;
import fr.stp_ws.fixtures.preset.UserPreset;

/**
 * Placelist service tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class PlacelistServiceTest {

	@InjectMocks
	private PlacelistService placelistService;
	@Spy
	private ILimitsProvider limitsProvider;

	private User testUser;
	private User testOtherUser;
	private User testTourist;
	private Placelist testUserPlacelist;
	private Placelist testTouristPlacelist;
	private Placelist testInvisiblePlacelist;
	private Place testUserPlace;
	private CommentPlacelist testUserComment;
	private CommentPlacelist testOtherUserComment;

	/**
	 * Constructor
	 */
	public PlacelistServiceTest() {
		// Initialize test limits provider
		limitsProvider = TestFixtures.getLimitsProvider();
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testOtherUser = TestFixtures.getUser(UserPreset.OTHER);
		testTourist = TestFixtures.getUser(UserPreset.TOURIST);
		testUserPlacelist = TestFixtures.getPlacelist(PlacelistPreset.DEFAULT, testUser);
		testTouristPlacelist = TestFixtures.getPlacelist(PlacelistPreset.TOURIST, testTourist);
		testInvisiblePlacelist = TestFixtures.getPlacelist(PlacelistPreset.INVISIBLE, testUser);
		testUserPlace = TestFixtures.getPlace(PlacePreset.DEFAULT, testUser);
		testUserComment = (CommentPlacelist) TestFixtures.getComment(CommentPreset.PLACELIST, testUser,
				testUserPlacelist);
		testOtherUserComment = (CommentPlacelist) TestFixtures.getComment(CommentPreset.PLACELIST, testOtherUser,
				testUserPlacelist);
	}

	/**
	 * Ownership check tests
	 */
	@Nested
	@DisplayName("Ownership check tests")
	class IsOwnerTests {

		/**
		 * Should return true when user is owner
		 */
		@Test
		@DisplayName("Should return true when user is owner")
		void shouldReturnTrueWhenUserIsOwner() {
			// When
			boolean isOwner = placelistService.isOwner(testUser, testUserPlacelist);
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
			boolean isOwner = placelistService.isOwner(testOtherUser, testUserPlacelist);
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
		 * Should return true when placelist is visible
		 */
		@Test
		@DisplayName("Should return true when placelist is visible")
		void shouldReturnTrueWhenPlacelistIsVisible() {
			// When
			boolean isVisible = placelistService.isVisible(testUserPlacelist);
			// Then
			assertTrue(isVisible);
		}

		/**
		 * Should return false when placelist is not visible
		 */
		@Test
		@DisplayName("Should return false when placelist is not visible")
		void shouldReturnFalseWhenPlacelistIsNotVisible() {
			// When
			boolean isVisible = placelistService.isVisible(testInvisiblePlacelist);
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
			assertDoesNotThrow(() -> placelistService.canGet(testUser, testUserPlacelist));
		}

		/**
		 * Should not throw when placelist is visible
		 */
		@Test
		@DisplayName("Should not throw when placelist is visible")
		void shouldNotThrowWhenPlacelistIsVisible() throws RestrictedAccessException {
			// When & Then
			assertDoesNotThrow(() -> placelistService.canGet(testOtherUser, testUserPlacelist));
		}

		/**
		 * Should throw exception when user is not owner and placelist is not visible
		 */
		@Test
		@DisplayName("Should throw exception when user is not owner and placelist is not visible")
		void shouldThrowExceptionWhenUserIsNotOwnerAndPlacelistIsNotVisible() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistService.canGet(testOtherUser, testInvisiblePlacelist));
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
		 * Should not throw when user is owner and placelist count below limit
		 */
		@Test
		@DisplayName("Should not throw when user is owner and placelist count below limit")
		void shouldNotThrowWhenUserIsOwnerAndPlacelistCountBelowLimit() {
			// When & Then
			assertDoesNotThrow(
					() -> placelistService.canAdd(testUser, testUserPlacelist, TestConstants.USER_MAX_PLACELISTS - 1));
		}

		/**
		 * Should throw exception when user is owner and count above limit
		 */
		@Test
		@DisplayName("Should throw exception when user is owner and count above limit")
		void shouldThrowExceptionWhenUserIsOwnerAndCountAboveLimit() {
			// When & Then
			MaxPlacelistException mpex = assertThrows(MaxPlacelistException.class,
					() -> placelistService.canAdd(testUser, testUserPlacelist, TestConstants.USER_MAX_PLACELISTS));
			assertNotNull(mpex.getMessage());
		}

		/**
		 * Should not throw when tourist office is owner and placelist count below limit
		 */
		@Test
		@DisplayName("Should not throw when tourist office is owner and placelist count below limit")
		void shouldNotThrowWhenTouristOfficeIsOwnerAndPlacelistCountBelowLimit() {
			// When & Then
			assertDoesNotThrow(() -> placelistService.canAdd(testTourist, testTouristPlacelist,
					TestConstants.TOURIST_MAX_PLACELISTS - 1));
		}

		/**
		 * Should throw exception when tourist office is owner and placelist count above
		 * limit
		 */
		@Test
		@DisplayName("Should throw exception when tourist office is owner and placelist count above limit")
		void shouldThrowExceptionWhenTouristOfficeIsOwnerAndPlacelistCountAboveLimit() {
			// When & Then
			MaxPlacelistException mpex = assertThrows(MaxPlacelistException.class, () -> placelistService
					.canAdd(testTourist, testTouristPlacelist, TestConstants.TOURIST_MAX_PLACELISTS));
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
					() -> placelistService.canAdd(testOtherUser, testUserPlacelist, 0));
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
			assertDoesNotThrow(() -> placelistService.canUpdate(testUser, testUserPlacelist));
		}

		/**
		 * Should throw exception when user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when user is not owner")
		void shouldThrowExceptionWhenUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistService.canUpdate(testOtherUser, testUserPlacelist));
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
			assertDoesNotThrow(() -> placelistService.canDelete(testUser, testUserPlacelist));
		}

		/**
		 * Should throw exception when user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when user is not owner")
		void shouldThrowExceptionWhenUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistService.canDelete(testOtherUser, testUserPlacelist));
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
		void shouldNotThrowWhenUserCanComment() throws AlreadyCommentedPlacelistException, RestrictedAccessException {
			// When & Then
			assertDoesNotThrow(() -> placelistService.canAddComment(testUser, testUserPlacelist, false));
		}

		/**
		 * Should throw exception when user has already commented
		 */
		@Test
		@DisplayName("Should throw exception when user has already commented")
		void shouldThrowExceptionWhenUserHasAlreadyCommented() {
			// When & Then
			AlreadyCommentedPlacelistException acpex = assertThrows(AlreadyCommentedPlacelistException.class,
					() -> placelistService.canAddComment(testUser, testUserPlacelist, true));
			assertNotNull(acpex.getMessage());
		}

		/**
		 * Should throw exception when placelist is not visible and user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when placelist is not visible and user is not owner")
		void shouldThrowExceptionWhenPlacelistIsNotVisibleAndUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistService.canAddComment(testOtherUser, testInvisiblePlacelist, false));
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
			assertDoesNotThrow(() -> placelistService.canDeleteComment(testUser, testUserPlacelist, testUserComment));
		}

		/**
		 * Should throw exception when placelist is not visible and user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when placelist is not visible and user is not owner")
		void shouldThrowExceptionWhenPlacelistIsNotVisibleAndUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistService.canDeleteComment(testOtherUser, testInvisiblePlacelist, testUserComment));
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
					() -> placelistService.canDeleteComment(testUser, testUserPlacelist, testOtherUserComment));
			assertNotNull(raex.getMessage());
		}
	}

	/**
	 * Add place to placelist permission tests
	 */
	@Nested
	@DisplayName("Add place to placelist permission tests")
	class CanAddPlaceTests {

		/**
		 * Should not throw when user is owner and place count below limit
		 */
		@Test
		@DisplayName("Should not throw when user is owner and place count below limit")
		void shouldNotThrowWhenUserIsOwnerAndPlaceCountBelowLimit() {
			// When & Then
			assertDoesNotThrow(() -> placelistService.canAddPlace(testUser, testUserPlacelist, testUserPlace,
					TestConstants.USER_MAX_PLACES_PER_PLACELIST - 1));
		}

		/**
		 * Should not throw when tourist office is owner and place count below limit
		 */
		@Test
		@DisplayName("Should not throw when tourist office is owner and place count below limit")
		void shouldNotThrowWhenTouristOfficeIsOwnerAndPlaceCountBelowLimit() {
			// When & Then
			assertDoesNotThrow(() -> placelistService.canAddPlace(testTourist, testTouristPlacelist, testUserPlace,
					TestConstants.TOURIST_MAX_PLACES_PER_PLACELIST - 1));
		}

		/**
		 * Should throw exception when user is owner and place count above limit
		 */
		@Test
		@DisplayName("Should throw exception when user is owner and place count above limit")
		void shouldThrowExceptionWhenUserIsOwnerAndPlaceCountAboveLimit() {
			// When & Then
			MaxPlaceByPlacelistException mpbpex = assertThrows(MaxPlaceByPlacelistException.class,
					() -> placelistService.canAddPlace(testUser, testUserPlacelist, testUserPlace,
							TestConstants.USER_MAX_PLACES_PER_PLACELIST));
			assertNotNull(mpbpex.getMessage());
		}

		/**
		 * Should throw exception when tourist office is owner and place count above
		 * limit
		 */
		@Test
		@DisplayName("Should throw exception when tourist office is owner and place count above limit")
		void shouldThrowExceptionWhenTouristOfficeIsOwnerAndPlaceCountAboveLimit() {
			// When & Then
			MaxPlaceByPlacelistException mpbpex = assertThrows(MaxPlaceByPlacelistException.class,
					() -> placelistService.canAddPlace(testTourist, testTouristPlacelist, testUserPlace,
							TestConstants.TOURIST_MAX_PLACES_PER_PLACELIST));
			assertNotNull(mpbpex.getMessage());
		}

		/**
		 * Should throw exception when user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when user is not owner")
		void shouldThrowExceptionWhenUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistService.canAddPlace(testOtherUser, testUserPlacelist, testUserPlace,
							TestConstants.USER_MAX_PLACES_PER_PLACELIST - 1));
			assertNotNull(raex.getMessage());
		}
	}

	/**
	 * Remove place from placelist permission tests
	 */
	@Nested
	@DisplayName("Remove place from placelist permission tests")
	class CanRemovePlaceTests {

		/**
		 * Should not throw when user is owner
		 */
		@Test
		@DisplayName("Should not throw when user is owner")
		void shouldNotThrowWhenUserIsOwner() throws RestrictedAccessException {
			// When & Then
			assertDoesNotThrow(() -> placelistService.canRemovePlace(testUser, testUserPlacelist));
		}

		/**
		 * Should throw exception when user is not owner
		 */
		@Test
		@DisplayName("Should throw exception when user is not owner")
		void shouldThrowExceptionWhenUserIsNotOwner() {
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistService.canRemovePlace(testOtherUser, testUserPlacelist));
			assertNotNull(raex.getMessage());
		}
	}
}
