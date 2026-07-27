package fr.stp_ws.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.stp_ws.application.mapper.CommentMapper;
import fr.stp_ws.application.mapper.CountMapper;
import fr.stp_ws.application.mapper.PhotoMapper;
import fr.stp_ws.application.mapper.PlaceMapper;
import fr.stp_ws.application.repository.ICommentRepo;
import fr.stp_ws.application.repository.IPhotoRepo;
import fr.stp_ws.application.repository.IPlaceRepo;
import fr.stp_ws.application.repository.IUserRepo;
import fr.stp_ws.application.service.PlaceService;
import fr.stp_ws.application.usecase.impl.PlaceUC;
import fr.stp_ws.data.model.Comment;
import fr.stp_ws.data.model.CommentPlace;
import fr.stp_ws.data.model.Photo;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.PlaceUser;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.NotExistCommentException;
import fr.stp_ws.domain.exception.NotExistPhotoException;
import fr.stp_ws.domain.exception.RestrictedAccessException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PhotoCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlaceCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlaceUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.domain.model.dto.resource.response.CountDTO;
import fr.stp_ws.domain.model.dto.resource.response.PhotoDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PhotoMode;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.CommentDTOPreset;
import fr.stp_ws.fixtures.preset.CommentPreset;
import fr.stp_ws.fixtures.preset.PhotoDTOPreset;
import fr.stp_ws.fixtures.preset.PhotoPreset;
import fr.stp_ws.fixtures.preset.PlaceDTOPreset;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.UserPreset;

/**
 * Place use-cases tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class PlaceUCTest {

	@InjectMocks
	private PlaceUC placeUC;
	@Mock
	private IUserRepo mockUserRepo;
	@Mock
	private IPlaceRepo mockPlaceRepo;
	@Mock
	private ICommentRepo mockCommentRepo;
	@Mock
	private IPhotoRepo mockPhotoRepo;
	@Mock
	private PlaceMapper mockPlaceMapper;
	@Mock
	private CommentMapper mockCommentMapper;
	@Mock
	private PhotoMapper mockPhotoMapper;
	@Mock
	private CountMapper mockCountMapper;
	@Mock
	private PlaceService mockPlaceService;

	private User testUser;
	private User testOtherUser;
	private PlaceUser testPlace;
	private PlaceUser testPlaceOwnedByOtherUser;
	private PlaceUser testPlaceWithComments;
	private PlaceUser testPlaceWithPhotos;
	private CommentPlace testComment;
	private CommentPlace testOtherUserComment;
	private Photo testPhoto;
	private PlaceDTO testPlaceDTO;
	private PlaceCreateDTO testPlaceCreateDTO;
	private PlaceUpdateDTO testPlaceUpdateDTO;
	private CommentDTO testCommentDTO;
	private CommentCreateDTO testCommentCreateDTO;
	private PhotoDTO testPhotoDTO;
	private PhotoCreateDTO testPhotoCreateDTO;
	private CountDTO testCountDTO4;
	private CountDTO testCountDTO1;
	private CountDTO testCountDTO0;
	private CountDTO testCountDTO3;

	/**
	 * Constructor
	 */
	public PlaceUCTest() {
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testOtherUser = TestFixtures.getUser(UserPreset.OTHER);
		testPlace = (PlaceUser) TestFixtures.getPlace(PlacePreset.DEFAULT, testUser);
		testPlaceOwnedByOtherUser = (PlaceUser) TestFixtures.getPlace(PlacePreset.DEFAULT, testOtherUser);
		testPlaceWithComments = (PlaceUser) TestFixtures.getPlace(PlacePreset.FULL, testUser);
		testPlaceWithPhotos = (PlaceUser) TestFixtures.getPlace(PlacePreset.FULL, testUser);
		testComment = (CommentPlace) TestFixtures.getComment(CommentPreset.PLACE, testUser, testPlace);
		testOtherUserComment = (CommentPlace) TestFixtures.getComment(CommentPreset.PLACE, testOtherUser, testPlace);
		testPhoto = TestFixtures.getPhoto(PhotoPreset.DEFAULT, testPlace);
		testPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.EMPTY);
		testPlaceCreateDTO = TestFixtures.getPlaceCreateDTO(PlaceDTOPreset.EMPTY);
		testPlaceUpdateDTO = TestFixtures.getPlaceUpdateDTO(PlaceDTOPreset.EMPTY, TestConstants.ID);
		testCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT);
		testCommentCreateDTO = TestFixtures.getCommentCreateDTO(CommentDTOPreset.DEFAULT);
		testPhotoDTO = TestFixtures.getPhotoDTO(PhotoDTOPreset.DEFAULT);
		testPhotoCreateDTO = TestFixtures.getPhotoCreateDTO(PhotoDTOPreset.DEFAULT);
		testCountDTO4 = TestFixtures.getCountDTO(4);
		testCountDTO1 = TestFixtures.getCountDTO(1);
		testCountDTO0 = TestFixtures.getCountDTO(0);
		testCountDTO3 = TestFixtures.getCountDTO(3);
	}

	/**
	 * Get all places tests
	 */
	@Nested
	@DisplayName("Get all places tests")
	class GetAllPlacesTests {

		/**
		 * Should return all places for category ALL
		 */
		@Test
		@DisplayName("Should return all places for category ALL")
		void shouldReturnAllPlacesForCategoryAll() throws FunctionalException, TechnicalException {
			// Given
			List<Place> userPlaces = new ArrayList<>();
			userPlaces.add(testPlace);
			List<Place> touristPlaces = new ArrayList<>();
			touristPlaces.add(testPlace);
			when(mockPlaceRepo.getAll(eq(false), eq(null), eq(EntityCategory.USER), eq(EntityType.ALL), eq(null),
					eq(null), eq(null), eq(null))).thenReturn(userPlaces);
			when(mockPlaceRepo.getAll(eq(false), eq(null), eq(EntityCategory.TOURIST), eq(EntityType.ALL), eq(null),
					eq(null), eq(null), eq(null))).thenReturn(touristPlaces);
			when(mockPlaceMapper.toBasicDTOs(any())).thenReturn(List.of(testPlaceDTO));
			// When
			List<PlaceDTO> result = placeUC.getAll(false, null, EntityCategory.ALL, EntityType.ALL, null, null, null,
					null);
			// Then
			assertNotNull(result);
			assertEquals(1, result.size());
			verify(mockPlaceRepo, times(1)).getAll(eq(false), eq(null), eq(EntityCategory.USER), eq(EntityType.ALL),
					eq(null), eq(null), eq(null), eq(null));
			verify(mockPlaceRepo, times(1)).getAll(eq(false), eq(null), eq(EntityCategory.TOURIST), eq(EntityType.ALL),
					eq(null), eq(null), eq(null), eq(null));
			verify(mockPlaceMapper, times(1)).toBasicDTOs(any());
		}

		/**
		 * Should return user places only
		 */
		@Test
		@DisplayName("Should return user places only")
		void shouldReturnUserPlacesOnly() throws FunctionalException, TechnicalException {
			// Given
			List<Place> userPlaces = new ArrayList<>();
			userPlaces.add(testPlace);
			when(mockPlaceRepo.getAll(eq(false), eq(null), eq(EntityCategory.USER), eq(EntityType.ALL), eq(null),
					eq(null), eq(null), eq(null))).thenReturn(userPlaces);
			when(mockPlaceMapper.toBasicDTOs(any())).thenReturn(List.of(testPlaceDTO));
			// When
			List<PlaceDTO> result = placeUC.getAll(false, null, EntityCategory.USER, EntityType.ALL, null, null, null,
					null);
			// Then
			assertNotNull(result);
			assertEquals(1, result.size());
			verify(mockPlaceRepo, times(1)).getAll(eq(false), eq(null), eq(EntityCategory.USER), eq(EntityType.ALL),
					eq(null), eq(null), eq(null), eq(null));
			verify(mockPlaceMapper, times(1)).toBasicDTOs(any());
		}

		/**
		 * Should return tourist office places only
		 */
		@Test
		@DisplayName("Should return tourist office places only")
		void shouldReturnTouristOfficePlacesOnly() throws FunctionalException, TechnicalException {
			// Given
			List<Place> touristPlaces = new ArrayList<>();
			touristPlaces.add(testPlace);
			when(mockPlaceRepo.getAll(eq(false), eq(null), eq(EntityCategory.TOURIST), eq(EntityType.ALL), eq(null),
					eq(null), eq(null), eq(null))).thenReturn(touristPlaces);
			when(mockPlaceMapper.toBasicDTOs(any())).thenReturn(List.of(testPlaceDTO));
			// When
			List<PlaceDTO> result = placeUC.getAll(false, null, EntityCategory.TOURIST, EntityType.ALL, null, null,
					null, null);
			// Then
			assertNotNull(result);
			assertEquals(1, result.size());
			verify(mockPlaceRepo, times(1)).getAll(eq(false), eq(null), eq(EntityCategory.TOURIST), eq(EntityType.ALL),
					eq(null), eq(null), eq(null), eq(null));
			verify(mockPlaceMapper, times(1)).toBasicDTOs(any());
		}
	}

	/**
	 * Get single place tests
	 */
	@Nested
	@DisplayName("Get single place tests")
	class GetPlaceByIdTests {

		/**
		 * Should return place by ID
		 */
		@Test
		@DisplayName("Should return place by ID")
		void shouldReturnPlaceById() throws FunctionalException, TechnicalException {
			// Given
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceMapper.toFullDTO(eq(testPlace), eq(CommentMode.NONE), eq(PhotoMode.NONE)))
					.thenReturn(testPlaceDTO);
			// When
			PlaceDTO result = placeUC.get(1, 1, CommentMode.NONE, PhotoMode.NONE);
			// Then
			assertNotNull(result);
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceService, times(1)).canGet(eq(testUser), eq(testPlace));
			verify(mockPlaceMapper, times(1)).toFullDTO(eq(testPlace), eq(CommentMode.NONE), eq(PhotoMode.NONE));
		}

		/**
		 * Should throw exception for invalid ID
		 */
		@Test
		@DisplayName("Should throw exception for invalid ID")
		void shouldThrowExceptionForInvalidId() throws FunctionalException, TechnicalException {
			// Given
			when(mockPlaceRepo.get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(null);
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			doThrow(new RestrictedAccessException("Place not found")).when(mockPlaceService).canGet(eq(testUser),
					eq(null));
			// When & Then
			FunctionalException fex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.get(999, 1, CommentMode.NONE, PhotoMode.NONE));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Add place tests
	 */
	@Nested
	@DisplayName("Add place tests")
	class AddPlaceTests {

		/**
		 * Should add new place
		 */
		@Test
		@DisplayName("Should add new place")
		void shouldAddNewPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.count(eq(1))).thenReturn(0);
			when(mockPlaceRepo.add(eq(testPlace))).thenReturn(testPlace);
			when(mockPlaceMapper.toEntity(eq(testPlaceCreateDTO), eq(testUser))).thenReturn(testPlace);
			when(mockPlaceMapper.toBasicDTO(any(Place.class))).thenReturn(testPlaceDTO);
			// When
			PlaceDTO result = placeUC.add(testPlaceCreateDTO, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).count(eq(1));
			verify(mockPlaceService, times(1)).canAdd(eq(testUser), eq(testPlace), eq(0));
			verify(mockPlaceRepo, times(1)).add(eq(testPlace));
			verify(mockPlaceMapper, times(1)).toEntity(eq(testPlaceCreateDTO), eq(testUser));
			verify(mockPlaceMapper, times(1)).toBasicDTO(any(Place.class));
		}

		/**
		 * Should throw exception when user has reached place limit
		 */
		@Test
		@DisplayName("Should throw exception when user has reached place limit")
		void shouldThrowExceptionWhenUserHasReachedPlaceLimit() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceMapper.toEntity(eq(testPlaceCreateDTO), eq(testUser))).thenReturn(testPlace);
			when(mockPlaceRepo.count(eq(1))).thenReturn(20); // Maximum number of places for a regular user
			doThrow(new RestrictedAccessException("User has reached place limit")).when(mockPlaceService)
					.canAdd(eq(testUser), eq(testPlace), eq(20));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.add(testPlaceCreateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceMapper, times(1)).toEntity(eq(testPlaceCreateDTO), eq(testUser));
			verify(mockPlaceRepo, times(1)).count(eq(1));
			verify(mockPlaceService, times(1)).canAdd(eq(testUser), eq(testPlace), eq(20));
		}
	}

	/**
	 * Update place tests
	 */
	@Nested
	@DisplayName("Update place tests")
	class UpdatePlaceTests {

		/**
		 * Should update existing place
		 */
		@Test
		@DisplayName("Should update existing place")
		void shouldUpdateExistingPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPlaceMapper.applyUpdate(eq(testPlaceUpdateDTO), eq(testPlace))).thenReturn(testPlace);
			when(mockPlaceRepo.update(eq(testPlace))).thenReturn(testPlace);
			when(mockPlaceMapper.toBasicDTO(any(Place.class))).thenReturn(testPlaceDTO);
			// When
			PlaceDTO result = placeUC.update(testPlaceUpdateDTO, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canUpdate(eq(testUser), eq(testPlace));
			verify(mockPlaceMapper, times(1)).applyUpdate(eq(testPlaceUpdateDTO), eq(testPlace));
			verify(mockPlaceRepo, times(1)).update(eq(testPlace));
			verify(mockPlaceMapper, times(1)).toBasicDTO(any(Place.class));
		}

		/**
		 * Should throw exception when updating non-existent place
		 */
		@Test
		@DisplayName("Should throw exception when updating non-existent place")
		void shouldThrowExceptionWhenUpdatingNonExistentPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(null);
			doThrow(new RestrictedAccessException("Place not found")).when(mockPlaceService).canUpdate(eq(testUser),
					eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.update(testPlaceUpdateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canUpdate(eq(testUser), eq(null));
		}

		/**
		 * Should throw exception when user lacks update permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks update permission")
		void shouldThrowExceptionWhenUserLacksUpdatePermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			doThrow(new RestrictedAccessException("User cannot update this place")).when(mockPlaceService)
					.canUpdate(eq(testUser), eq(testPlace));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.update(testPlaceUpdateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canUpdate(eq(testUser), eq(testPlace));
		}

		/**
		 * Should reject update when user A tries to update user B place
		 */
		@Test
		@DisplayName("Should reject update when user A tries to update user B place")
		void shouldRejectUpdateWhenUserATriesToUpdateUserBPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(TestConstants.ID))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(TestConstants.ID), eq(CommentMode.NONE), eq(PhotoMode.NONE)))
					.thenReturn(testPlaceOwnedByOtherUser);
			doThrow(new RestrictedAccessException("User A cannot update place owned by user B")).when(mockPlaceService)
					.canUpdate(eq(testUser), eq(testPlaceOwnedByOtherUser));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.update(testPlaceUpdateDTO, TestConstants.ID));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(TestConstants.ID));
			verify(mockPlaceRepo, times(1)).get(eq(TestConstants.ID), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canUpdate(eq(testUser), eq(testPlaceOwnedByOtherUser));
		}
	}

	/**
	 * Delete place tests
	 */
	@Nested
	@DisplayName("Delete place tests")
	class DeletePlaceTests {

		/**
		 * Should delete existing place
		 */
		@Test
		@DisplayName("Should delete existing place")
		void shouldDeleteExistingPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPlaceRepo.delete(eq(1))).thenReturn(testPlace);
			when(mockPlaceMapper.toBasicDTO(any(Place.class))).thenReturn(testPlaceDTO);
			// When
			PlaceDTO result = placeUC.delete(1, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canDelete(eq(testUser), eq(testPlace));
			verify(mockPlaceRepo, times(1)).delete(eq(1));
			verify(mockPlaceMapper, times(1)).toBasicDTO(any(Place.class));
		}

		/**
		 * Should throw exception when deleting non-existent place
		 */
		@Test
		@DisplayName("Should throw exception when deleting non-existent place")
		void shouldThrowExceptionWhenDeletingNonExistentPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(null);
			doThrow(new RestrictedAccessException("Place not found")).when(mockPlaceService).canDelete(eq(testUser),
					eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.delete(999, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canDelete(eq(testUser), eq(null));
		}

		/**
		 * Should throw exception when user lacks delete permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks delete permission")
		void shouldThrowExceptionWhenUserLacksDeletePermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			doThrow(new RestrictedAccessException("User cannot delete this place")).when(mockPlaceService)
					.canDelete(eq(testUser), eq(testPlace));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class, () -> placeUC.delete(1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canDelete(eq(testUser), eq(testPlace));
		}
	}

	/**
	 * Get place comments tests
	 */
	@Nested
	@DisplayName("Get place comments tests")
	class GetPlaceCommentsTests {

		/**
		 * Should return comments for a valid place
		 */
		@Test
		@DisplayName("Should return comments for a valid place")
		void shouldReturnCommentsForValidPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			List<Comment> comments = List.of(testComment);
			when(mockCommentRepo.getAll(eq(1), eq(1), eq(Place.class))).thenReturn(comments);
			when(mockCommentMapper.toDTOs(eq(comments))).thenReturn(List.of(testCommentDTO));
			// When
			List<CommentDTO> result = placeUC.getComments(1, 1);
			// Then
			assertNotNull(result);
			assertEquals(1, result.size());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canGet(eq(testUser), eq(testPlace));
			verify(mockCommentRepo, times(1)).getAll(eq(1), eq(1), eq(Place.class));
			verify(mockCommentMapper, times(1)).toDTOs(eq(comments));
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(null);
			doThrow(new RestrictedAccessException("Place not found")).when(mockPlaceService).canGet(eq(testUser),
					eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.getComments(999, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canGet(eq(testUser), eq(null));
		}

		/**
		 * Should throw exception when user lacks permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks permission")
		void shouldThrowExceptionWhenUserLacksPermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			doThrow(new RestrictedAccessException("User cannot access this place")).when(mockPlaceService)
					.canGet(eq(testUser), eq(testPlace));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.getComments(1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canGet(eq(testUser), eq(testPlace));
		}

		/**
		 * Should return empty list when place has no comments
		 */
		@Test
		@DisplayName("Should return empty list when place has no comments")
		void shouldReturnEmptyListWhenPlaceHasNoComments() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockCommentRepo.getAll(eq(1), eq(1), eq(Place.class))).thenReturn(new ArrayList<>());
			when(mockCommentMapper.toDTOs(any())).thenReturn(new ArrayList<>());
			// When
			List<CommentDTO> result = placeUC.getComments(1, 1);
			// Then
			assertNotNull(result);
			assertTrue(result.isEmpty());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canGet(eq(testUser), eq(testPlace));
			verify(mockCommentRepo, times(1)).getAll(eq(1), eq(1), eq(Place.class));
			verify(mockCommentMapper, times(1)).toDTOs(any());
		}
	}

	/**
	 * Add place comment tests
	 */
	@Nested
	@DisplayName("Add place comment tests")
	class AddPlaceCommentTests {

		/**
		 * Should add comment to a valid place
		 */
		@Test
		@DisplayName("Should add comment to a valid place")
		void shouldAddCommentToValidPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockCommentMapper.toEntity(eq(testCommentCreateDTO), eq(testUser), eq(testPlace), eq(Place.class)))
					.thenReturn(testComment);
			when(mockCommentRepo.add(eq(1), eq(testComment), eq(Place.class))).thenReturn(testComment);
			when(mockCommentMapper.toDTO(eq(testComment))).thenReturn(testCommentDTO);
			// When
			CommentDTO result = placeUC.addComment(1, testCommentCreateDTO, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canAddComment(eq(testUser), eq(testPlace), eq(false));
			verify(mockCommentMapper, times(1)).toEntity(eq(testCommentCreateDTO), eq(testUser), eq(testPlace),
					eq(Place.class));
			verify(mockCommentRepo, times(1)).add(eq(1), eq(testComment), eq(Place.class));
			verify(mockCommentMapper, times(1)).toDTO(eq(testComment));
		}

		/**
		 * Should increment place total comments when adding a comment
		 */
		@Test
		@DisplayName("Should increment place total comments when adding a comment")
		void shouldIncrementPlaceTotalCommentsWhenAddingComment() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockCommentMapper.toEntity(eq(testCommentCreateDTO), eq(testUser), eq(testPlace), eq(Place.class)))
					.thenReturn(testComment);
			when(mockCommentRepo.add(eq(1), eq(testComment), eq(Place.class))).thenAnswer(invocation -> {
				TestFixtures.addComment(testPlace);
				return testComment;
			});
			when(mockCommentMapper.toDTO(eq(testComment))).thenReturn(testCommentDTO);
			// When
			placeUC.addComment(1, testCommentCreateDTO, 1);
			// Then
			assertEquals(1, testPlace.getTotalComments());
			verify(mockCommentRepo, times(1)).add(eq(1), eq(testComment), eq(Place.class));
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(null);
			doThrow(new RestrictedAccessException("Place not found")).when(mockPlaceService).canAddComment(eq(testUser),
					eq(null), eq(false));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.addComment(999, testCommentCreateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canAddComment(eq(testUser), eq(null), eq(false));
		}

		/**
		 * Should throw exception when user lacks permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks permission")
		void shouldThrowExceptionWhenUserLacksPermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			doThrow(new RestrictedAccessException("User cannot comment this place")).when(mockPlaceService)
					.canAddComment(eq(testUser), eq(testPlace), eq(false));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.addComment(1, testCommentCreateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canAddComment(eq(testUser), eq(testPlace), eq(false));
		}
	}

	/**
	 * Delete place comment tests
	 */
	@Nested
	@DisplayName("Delete place comment tests")
	class DeletePlaceCommentTests {

		/**
		 * Should delete comment from a valid place
		 */
		@Test
		@DisplayName("Should delete comment from a valid place")
		void shouldDeleteCommentFromValidPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockCommentRepo.get(eq(1), eq(1), eq(Place.class))).thenReturn(testComment);
			when(mockCommentRepo.delete(eq(1), eq(1), eq(Place.class))).thenReturn(testComment);
			when(mockCommentMapper.toDTO(eq(testComment))).thenReturn(testCommentDTO);
			// When
			CommentDTO result = placeUC.deleteComment(1, 1, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockCommentRepo, times(1)).get(eq(1), eq(1), eq(Place.class));
			verify(mockPlaceService, times(1)).canDeleteComment(eq(testUser), eq(testPlace), eq(testComment));
			verify(mockCommentRepo, times(1)).delete(eq(1), eq(1), eq(Place.class));
			verify(mockCommentMapper, times(1)).toDTO(eq(testComment));
		}

		/**
		 * Should decrement place total comments when deleting a comment
		 */
		@Test
		@DisplayName("Should decrement place total comments when deleting a comment")
		void shouldDecrementPlaceTotalCommentsWhenDeletingComment() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlaceWithComments);
			when(mockCommentRepo.get(eq(1), eq(1), eq(Place.class))).thenReturn(testComment);
			when(mockCommentRepo.delete(eq(1), eq(1), eq(Place.class))).thenAnswer(invocation -> {
				TestFixtures.removeComment(testPlaceWithComments);
				return testComment;
			});
			when(mockCommentMapper.toDTO(eq(testComment))).thenReturn(testCommentDTO);
			// When
			placeUC.deleteComment(1, 1, 1);
			// Then
			assertEquals(TestConstants.TOTAL_COMMENTS - 1, testPlaceWithComments.getTotalComments());
			verify(mockCommentRepo, times(1)).delete(eq(1), eq(1), eq(Place.class));
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(null);
			when(mockCommentRepo.get(eq(1), eq(999), eq(Place.class))).thenReturn(null);
			doThrow(new RestrictedAccessException("Place not found")).when(mockPlaceService)
					.canDeleteComment(eq(testUser), eq(null), eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.deleteComment(999, 1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockCommentRepo, times(1)).get(eq(1), eq(999), eq(Place.class));
			verify(mockPlaceService, times(1)).canDeleteComment(eq(testUser), eq(null), eq(null));
		}

		/**
		 * Should throw exception when comment does not exist
		 */
		@Test
		@DisplayName("Should throw exception when comment does not exist")
		void shouldThrowExceptionWhenCommentDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockCommentRepo.get(eq(999), eq(1), eq(Place.class)))
					.thenThrow(new NotExistCommentException("Comment does not exist"));
			// When & Then
			NotExistCommentException necex = assertThrows(NotExistCommentException.class,
					() -> placeUC.deleteComment(1, 999, 1));
			assertNotNull(necex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockCommentRepo, times(1)).get(eq(999), eq(1), eq(Place.class));
			verify(mockPlaceService, never()).canDeleteComment(eq(testUser), eq(testPlace), eq(null));
		}

		/**
		 * Should throw exception when user lacks delete permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks delete permission")
		void shouldThrowExceptionWhenUserLacksDeletePermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockCommentRepo.get(eq(1), eq(1), eq(Place.class))).thenReturn(testComment);
			doThrow(new RestrictedAccessException("User cannot delete this comment")).when(mockPlaceService)
					.canDeleteComment(eq(testUser), eq(testPlace), eq(testComment));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.deleteComment(1, 1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockCommentRepo, times(1)).get(eq(1), eq(1), eq(Place.class));
			verify(mockPlaceService, times(1)).canDeleteComment(eq(testUser), eq(testPlace), eq(testComment));
		}

		/**
		 * Should throw exception when comment is not associated with the place
		 */
		@Test
		@DisplayName("Should throw exception when comment is not associated with the place")
		void shouldThrowExceptionWhenCommentIsNotAssociatedWithThePlace()
				throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockCommentRepo.get(eq(1), eq(1), eq(Place.class)))
					.thenThrow(new NotExistCommentException("Comment does not exist"));
			// When & Then
			NotExistCommentException necex = assertThrows(NotExistCommentException.class,
					() -> placeUC.deleteComment(1, 1, 1));
			assertNotNull(necex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockCommentRepo, times(1)).get(eq(1), eq(1), eq(Place.class));
			verify(mockPlaceService, never()).canDeleteComment(eq(testUser), eq(testPlace), any());
		}
	}

	/**
	 * Get place photos tests
	 */
	@Nested
	@DisplayName("Get place photos tests")
	class GetPlacePhotosTests {

		/**
		 * Should return photos for a valid place
		 */
		@Test
		@DisplayName("Should return photos for a valid place")
		void shouldReturnPhotosForValidPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			List<Photo> photos = List.of(testPhoto);
			when(mockPhotoRepo.getAll(eq(1), eq(1))).thenReturn(photos);
			when(mockPhotoMapper.toDTOs(eq(photos))).thenReturn(List.of(testPhotoDTO));
			// When
			List<PhotoDTO> result = placeUC.getPhotos(1, 1);
			// Then
			assertNotNull(result);
			assertEquals(1, result.size());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canGet(eq(testUser), eq(testPlace));
			verify(mockPhotoRepo, times(1)).getAll(eq(1), eq(1));
			verify(mockPhotoMapper, times(1)).toDTOs(eq(photos));
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(null);
			doThrow(new RestrictedAccessException("Place not found")).when(mockPlaceService).canGet(eq(testUser),
					eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.getPhotos(999, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canGet(eq(testUser), eq(null));
		}

		/**
		 * Should throw exception when user lacks permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks permission")
		void shouldThrowExceptionWhenUserLacksPermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			doThrow(new RestrictedAccessException("User cannot access this place")).when(mockPlaceService)
					.canGet(eq(testUser), eq(testPlace));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.getPhotos(1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canGet(eq(testUser), eq(testPlace));
		}

		/**
		 * Should return empty list when place has no photos
		 */
		@Test
		@DisplayName("Should return empty list when place has no photos")
		void shouldReturnEmptyListWhenPlaceHasNoPhotos() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPhotoRepo.getAll(eq(1), eq(1))).thenReturn(new ArrayList<>());
			when(mockPhotoMapper.toDTOs(any())).thenReturn(new ArrayList<>());
			// When
			List<PhotoDTO> result = placeUC.getPhotos(1, 1);
			// Then
			assertNotNull(result);
			assertTrue(result.isEmpty());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canGet(eq(testUser), eq(testPlace));
			verify(mockPhotoRepo, times(1)).getAll(eq(1), eq(1));
			verify(mockPhotoMapper, times(1)).toDTOs(any());
		}
	}

	/**
	 * Add place photo tests
	 */
	@Nested
	@DisplayName("Add place photo tests")
	class AddPlacePhotoTests {

		/**
		 * Should add photo to a valid place
		 */
		@Test
		@DisplayName("Should add photo to a valid place")
		void shouldAddPhotoToValidPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPhotoMapper.toEntity(eq(testPhotoCreateDTO), eq(testPlace))).thenReturn(testPhoto);
			when(mockPhotoRepo.count(eq(1))).thenReturn(0);
			when(mockPhotoRepo.add(eq(testPhoto))).thenReturn(testPhoto);
			when(mockPhotoMapper.toDTO(eq(testPhoto))).thenReturn(testPhotoDTO);
			// When
			PhotoDTO result = placeUC.addPhoto(1, testPhotoCreateDTO, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPhotoRepo, times(1)).count(eq(1));
			verify(mockPlaceService, times(1)).canAddPhoto(eq(testUser), eq(testPlace), eq(0));
			verify(mockPhotoMapper, times(1)).toEntity(eq(testPhotoCreateDTO), eq(testPlace));
			verify(mockPhotoRepo, times(1)).add(eq(testPhoto));
			verify(mockPhotoMapper, times(1)).toDTO(eq(testPhoto));
		}

		/**
		 * Should delegate atomic photo count update to repository
		 */
		@Test
		@DisplayName("Should delegate atomic photo count update to repository")
		void shouldDelegateAtomicPhotoCountUpdateWhenAddingPhoto() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPhotoMapper.toEntity(eq(testPhotoCreateDTO), eq(testPlace))).thenReturn(testPhoto);
			when(mockPhotoRepo.count(eq(1))).thenReturn(0);
			when(mockPhotoRepo.add(eq(testPhoto))).thenReturn(testPhoto);
			when(mockPhotoMapper.toDTO(eq(testPhoto))).thenReturn(testPhotoDTO);
			// When
			placeUC.addPhoto(1, testPhotoCreateDTO, 1);
			// Then
			verify(mockPhotoRepo, times(1)).add(eq(testPhoto));
			verify(mockPlaceRepo, never()).update(any(Place.class));
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(null);
			doThrow(new RestrictedAccessException("Place not found")).when(mockPlaceService).canAddPhoto(eq(testUser),
					eq(null), eq(0));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.addPhoto(999, testPhotoCreateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canAddPhoto(eq(testUser), eq(null), eq(0));
		}

		/**
		 * Should throw exception when user lacks permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks permission")
		void shouldThrowExceptionWhenUserLacksPermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPhotoRepo.count(eq(1))).thenReturn(0);
			doThrow(new RestrictedAccessException("User cannot add photo to this place")).when(mockPlaceService)
					.canAddPhoto(eq(testUser), eq(testPlace), eq(0));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.addPhoto(1, testPhotoCreateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPhotoRepo, times(1)).count(eq(1));
			verify(mockPlaceService, times(1)).canAddPhoto(eq(testUser), eq(testPlace), eq(0));
		}
	}

	/**
	 * Delete place photo tests
	 */
	@Nested
	@DisplayName("Delete place photo tests")
	class DeletePlacePhotoTests {

		/**
		 * Should delete photo from a valid place
		 */
		@Test
		@DisplayName("Should delete photo from a valid place")
		void shouldDeletePhotoFromValidPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPhotoRepo.delete(eq(1), eq(1))).thenReturn(testPhoto);
			when(mockPhotoMapper.toDTO(eq(testPhoto))).thenReturn(testPhotoDTO);
			// When
			PhotoDTO result = placeUC.deletePhoto(1, 1, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canDeletePhoto(eq(testUser), eq(testPlace));
			verify(mockPhotoRepo, times(1)).delete(eq(1), eq(1));
			verify(mockPhotoMapper, times(1)).toDTO(eq(testPhoto));
		}

		/**
		 * Should delegate atomic photo count update when deleting a photo
		 */
		@Test
		@DisplayName("Should delegate atomic photo count update when deleting a photo")
		void shouldDelegateAtomicPhotoCountUpdateWhenDeletingPhoto() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlaceWithPhotos);
			when(mockPhotoRepo.delete(eq(1), eq(1))).thenReturn(testPhoto);
			when(mockPhotoMapper.toDTO(eq(testPhoto))).thenReturn(testPhotoDTO);
			// When
			placeUC.deletePhoto(1, 1, 1);
			// Then
			verify(mockPhotoRepo, times(1)).delete(eq(1), eq(1));
			verify(mockPlaceRepo, never()).update(any(Place.class));
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(null);
			doThrow(new RestrictedAccessException("Place not found")).when(mockPlaceService)
					.canDeletePhoto(eq(testUser), eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.deletePhoto(999, 1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canDeletePhoto(eq(testUser), eq(null));
		}

		/**
		 * Should throw exception when photo does not exist
		 */
		@Test
		@DisplayName("Should throw exception when photo does not exist")
		void shouldThrowExceptionWhenPhotoDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPhotoRepo.delete(eq(999), eq(1))).thenThrow(new NotExistPhotoException("Photo does not exist"));
			// When & Then
			NotExistPhotoException nepex = assertThrows(NotExistPhotoException.class,
					() -> placeUC.deletePhoto(1, 999, 1));
			assertNotNull(nepex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPhotoRepo, times(1)).delete(eq(999), eq(1));
		}

		/**
		 * Should throw exception when user lacks delete permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks delete permission")
		void shouldThrowExceptionWhenUserLacksDeletePermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			doThrow(new RestrictedAccessException("User cannot delete this photo")).when(mockPlaceService)
					.canDeletePhoto(eq(testUser), eq(testPlace));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placeUC.deletePhoto(1, 1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlaceService, times(1)).canDeletePhoto(eq(testUser), eq(testPlace));
		}

		/**
		 * Should throw exception when photo is not associated with the place
		 */
		@Test
		@DisplayName("Should throw exception when photo is not associated with the place")
		void shouldThrowExceptionWhenPhotoIsNotAssociatedWithThePlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPhotoRepo.delete(eq(1), eq(1))).thenThrow(new NotExistPhotoException("Photo does not exist"));
			// When & Then
			NotExistPhotoException nepex = assertThrows(NotExistPhotoException.class,
					() -> placeUC.deletePhoto(1, 1, 1));
			assertNotNull(nepex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPhotoRepo, times(1)).delete(eq(1), eq(1));
		}
	}

	/**
	 * Count owner places tests
	 */
	@Nested
	@DisplayName("Count owner places tests")
	class CountOwnerPlacesTests {

		/**
		 * Should return count DTO for owner places
		 */
		@Test
		@DisplayName("Should return count DTO for owner places")
		void shouldReturnCountDtoForOwnerPlaces() throws FunctionalException, TechnicalException {
			// Given
			when(mockPlaceRepo.count(eq(1))).thenReturn(4);
			when(mockCountMapper.toDTO(eq(4))).thenReturn(testCountDTO4);
			// When
			CountDTO result = placeUC.countOwnerPlaces(1);
			// Then
			assertNotNull(result);
			assertEquals(4, result.getCount());
			verify(mockPlaceRepo, times(1)).count(eq(1));
			verify(mockCountMapper, times(1)).toDTO(eq(4));
		}
	}

	/**
	 * Count owner comment tests
	 */
	@Nested
	@DisplayName("Count owner comment tests")
	class CountOwnerCommentTests {

		/**
		 * Should return count of comments authored by requesting user
		 */
		@Test
		@DisplayName("Should return count of comments authored by requesting user")
		void shouldReturnCountOfCommentsAuthoredByRequestingUser() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockCommentRepo.getAll(eq(1), eq(1), eq(Place.class))).thenReturn(List.of(testComment));
			when(mockCountMapper.toDTO(eq(1))).thenReturn(testCountDTO1);
			// When
			CountDTO result = placeUC.countOwnerComment(1, 1);
			// Then
			assertNotNull(result);
			assertEquals(1, result.getCount());
			verify(mockPlaceService, times(1)).canGet(eq(testUser), eq(testPlace));
			verify(mockCountMapper, times(1)).toDTO(eq(1));
		}

		/**
		 * Should return zero when only other users commented
		 */
		@Test
		@DisplayName("Should return zero when only other users commented")
		void shouldReturnZeroWhenOnlyOtherUsersCommented() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockCommentRepo.getAll(eq(1), eq(1), eq(Place.class))).thenReturn(List.of(testOtherUserComment));
			when(mockCountMapper.toDTO(eq(0))).thenReturn(testCountDTO0);
			// When
			CountDTO result = placeUC.countOwnerComment(1, 1);
			// Then
			assertNotNull(result);
			assertEquals(0, result.getCount());
			verify(mockCountMapper, times(1)).toDTO(eq(0));
		}

		/**
		 * Should throw exception when user cannot access place for comment count
		 */
		@Test
		@DisplayName("Should throw exception when user cannot access place for comment count")
		void shouldThrowExceptionWhenUserCannotAccessPlaceForCommentCount()
				throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			doThrow(new RestrictedAccessException("denied")).when(mockPlaceService).canGet(eq(testUser), eq(testPlace));
			// When & Then
			assertThrows(RestrictedAccessException.class, () -> placeUC.countOwnerComment(1, 1));
			verify(mockCommentRepo, never()).getAll(any(), any(), any());
		}
	}

	/**
	 * Count photos tests
	 */
	@Nested
	@DisplayName("Count photos tests")
	class CountPhotosTests {

		/**
		 * Should return photo count for accessible place
		 */
		@Test
		@DisplayName("Should return photo count for accessible place")
		void shouldReturnPhotoCountForAccessiblePlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPhotoRepo.count(eq(1))).thenReturn(3);
			when(mockCountMapper.toDTO(eq(3))).thenReturn(testCountDTO3);
			// When
			CountDTO result = placeUC.countPhotos(1, 1);
			// Then
			assertNotNull(result);
			assertEquals(3, result.getCount());
			verify(mockPhotoRepo, times(1)).count(eq(1));
			verify(mockCountMapper, times(1)).toDTO(eq(3));
		}

		/**
		 * Should throw exception when user cannot access place for photo count
		 */
		@Test
		@DisplayName("Should throw exception when user cannot access place for photo count")
		void shouldThrowExceptionWhenUserCannotAccessPlaceForPhotoCount()
				throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			doThrow(new RestrictedAccessException("denied")).when(mockPlaceService).canGet(eq(testUser), eq(testPlace));
			// When & Then
			assertThrows(RestrictedAccessException.class, () -> placeUC.countPhotos(1, 1));
			verify(mockPhotoRepo, never()).count(any());
		}
	}
}
