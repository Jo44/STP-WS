package fr.stp_ws.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import fr.stp_ws.application.mapper.PlaceMapper;
import fr.stp_ws.application.mapper.PlacelistMapper;
import fr.stp_ws.application.repository.ICommentRepo;
import fr.stp_ws.application.repository.IPlaceRepo;
import fr.stp_ws.application.repository.IPlacelistRepo;
import fr.stp_ws.application.repository.IUserRepo;
import fr.stp_ws.application.service.PlacelistService;
import fr.stp_ws.application.usecase.impl.PlacelistUC;
import fr.stp_ws.data.model.Comment;
import fr.stp_ws.data.model.CommentPlacelist;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.PlaceUser;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.model.PlacelistUser;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.NotExistCommentException;
import fr.stp_ws.domain.exception.NotExistPlaceException;
import fr.stp_ws.domain.exception.NotExistPlacelistException;
import fr.stp_ws.domain.exception.RestrictedAccessException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.domain.model.dto.resource.response.CountDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlacelistDTO;
import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PhotoMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PlacelistMode;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.CommentDTOPreset;
import fr.stp_ws.fixtures.preset.CommentPreset;
import fr.stp_ws.fixtures.preset.PlaceDTOPreset;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.PlacelistDTOPreset;
import fr.stp_ws.fixtures.preset.PlacelistPreset;
import fr.stp_ws.fixtures.preset.UserPreset;

/**
 * Placelist use-cases tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class PlacelistUCTest {

	@InjectMocks
	private PlacelistUC placelistUC;
	@Mock
	private IUserRepo mockUserRepo;
	@Mock
	private IPlacelistRepo mockPlacelistRepo;
	@Mock
	private IPlaceRepo mockPlaceRepo;
	@Mock
	private ICommentRepo mockCommentRepo;
	@Mock
	private PlacelistMapper mockPlacelistMapper;
	@Mock
	private PlaceMapper mockPlaceMapper;
	@Mock
	private CommentMapper mockCommentMapper;
	@Mock
	private CountMapper mockCountMapper;
	@Mock
	private PlacelistService mockPlacelistService;

	private User testUser;
	private User testOtherUser;
	private PlacelistUser testPlacelist;
	private PlacelistUser testPlacelistOwnedByOtherUser;
	private PlacelistUser testPlacelistWithComments;
	private PlacelistUser testPlacelistWithPlaces;
	private PlaceUser testPlace;
	private CommentPlacelist testComment;
	private List<Placelist> testUserPlacelists;
	private List<Placelist> testTouristPlacelists;
	private List<Comment> testComments;
	private PlacelistDTO testPlacelistDTO;
	private PlacelistCreateDTO testPlacelistCreateDTO;
	private PlacelistUpdateDTO testPlacelistUpdateDTO;
	private PlaceDTO testPlaceDTO;
	private CommentDTO testCommentDTO;
	private CommentCreateDTO testCommentCreateDTO;
	private List<PlacelistDTO> testPlacelistDTOs;
	private List<CommentDTO> testCommentDTOs;
	private CountDTO testCountDTO2;
	private CountDTO testCountDTO1;
	private CountDTO testCountDTO5;

	/**
	 * Constructor
	 */
	public PlacelistUCTest() {
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testOtherUser = TestFixtures.getUser(UserPreset.OTHER);
		testPlacelist = (PlacelistUser) TestFixtures.getPlacelist(PlacelistPreset.DEFAULT, testUser);
		testPlacelistOwnedByOtherUser = (PlacelistUser) TestFixtures.getPlacelist(PlacelistPreset.DEFAULT,
				testOtherUser);
		testPlacelistWithComments = (PlacelistUser) TestFixtures.getPlacelist(PlacelistPreset.FULL, testUser);
		testPlacelistWithPlaces = (PlacelistUser) TestFixtures.getPlacelist(PlacelistPreset.FULL, testUser);
		testComment = (CommentPlacelist) TestFixtures.getComment(CommentPreset.PLACELIST, testUser, testPlacelist);
		testComments = new ArrayList<>();
		testComments.add(testComment);
		testPlace = (PlaceUser) TestFixtures.getPlace(PlacePreset.DEFAULT, testUser);
		testUserPlacelists = new ArrayList<>();
		testUserPlacelists.add(testPlacelist);
		testTouristPlacelists = new ArrayList<>();
		testTouristPlacelists.add(testPlacelist);
		testPlacelistDTO = TestFixtures.getPlacelistDTO(PlacelistDTOPreset.DEFAULT);
		testPlacelistCreateDTO = TestFixtures.getPlacelistCreateDTO(PlacelistDTOPreset.DEFAULT);
		testPlacelistUpdateDTO = TestFixtures.getPlacelistUpdateDTO(PlacelistDTOPreset.DEFAULT, TestConstants.ID);
		testPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.DEFAULT);
		testCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT);
		testCommentCreateDTO = TestFixtures.getCommentCreateDTO(CommentDTOPreset.DEFAULT);
		testPlacelistDTOs = new ArrayList<>();
		testPlacelistDTOs.add(testPlacelistDTO);
		testCommentDTOs = new ArrayList<>();
		testCommentDTOs.add(testCommentDTO);
		testCountDTO2 = TestFixtures.getCountDTO(2);
		testCountDTO1 = TestFixtures.getCountDTO(1);
		testCountDTO5 = TestFixtures.getCountDTO(5);
	}

	/**
	 * Get all placelists tests
	 */
	@Nested
	@DisplayName("Get all placelists tests")
	class GetAllPlacelistsTests {

		/**
		 * Should return all placelists for category ALL
		 */
		@Test
		@DisplayName("Should return all placelists for category ALL")
		void shouldReturnAllPlacelistsForCategoryAll() throws FunctionalException, TechnicalException {
			// Given
			when(mockPlacelistRepo.getAll(eq(false), eq(null), eq(EntityCategory.USER), eq(EntityType.ALL)))
					.thenReturn(testUserPlacelists);
			when(mockPlacelistRepo.getAll(eq(false), eq(null), eq(EntityCategory.TOURIST), eq(EntityType.ALL)))
					.thenReturn(testTouristPlacelists);
			when(mockPlacelistMapper.toBasicDTOs(any())).thenReturn(testPlacelistDTOs);
			// When
			List<PlacelistDTO> result = placelistUC.getAll(false, null, EntityCategory.ALL, EntityType.ALL);
			// Then
			assertNotNull(result);
			assertEquals(1, result.size());
			verify(mockPlacelistRepo, times(1)).getAll(eq(false), eq(null), eq(EntityCategory.USER),
					eq(EntityType.ALL));
			verify(mockPlacelistRepo, times(1)).getAll(eq(false), eq(null), eq(EntityCategory.TOURIST),
					eq(EntityType.ALL));
		}

		/**
		 * Should return user placelists only
		 */
		@Test
		@DisplayName("Should return user placelists only")
		void shouldReturnUserPlacelistsOnly() throws FunctionalException, TechnicalException {
			// Given
			when(mockPlacelistRepo.getAll(eq(false), eq(null), eq(EntityCategory.USER), eq(EntityType.ALL)))
					.thenReturn(testUserPlacelists);
			when(mockPlacelistMapper.toBasicDTOs(any())).thenReturn(testPlacelistDTOs);
			// When
			List<PlacelistDTO> result = placelistUC.getAll(false, null, EntityCategory.USER, EntityType.ALL);
			// Then
			assertNotNull(result);
			assertEquals(1, result.size());
			verify(mockPlacelistRepo, times(1)).getAll(eq(false), eq(null), eq(EntityCategory.USER),
					eq(EntityType.ALL));
		}

		/**
		 * Should return tourist office placelists only
		 */
		@Test
		@DisplayName("Should return tourist office placelists only")
		void shouldReturnTouristOfficePlacelistsOnly() throws FunctionalException, TechnicalException {
			// Given
			when(mockPlacelistRepo.getAll(eq(false), eq(null), eq(EntityCategory.TOURIST), eq(EntityType.ALL)))
					.thenReturn(testTouristPlacelists);
			when(mockPlacelistMapper.toBasicDTOs(any())).thenReturn(testPlacelistDTOs);
			// When
			List<PlacelistDTO> result = placelistUC.getAll(false, null, EntityCategory.TOURIST, EntityType.ALL);
			// Then
			assertNotNull(result);
			assertEquals(1, result.size());
			verify(mockPlacelistRepo, times(1)).getAll(eq(false), eq(null), eq(EntityCategory.TOURIST),
					eq(EntityType.ALL));
		}
	}

	/**
	 * Get single placelist tests
	 */
	@Nested
	@DisplayName("Get single placelist tests")
	class GetPlacelistByIdTests {

		/**
		 * Should return placelist by ID
		 */
		@Test
		@DisplayName("Should return placelist by ID")
		void shouldReturnPlacelistById() throws FunctionalException, TechnicalException {
			// Given
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistMapper.toFullDTO(eq(testPlacelist), eq(PlacelistMode.WITHOUT_PLACES),
					eq(CommentMode.NONE))).thenReturn(testPlacelistDTO);
			// When
			PlacelistDTO result = placelistUC.get(1, 1, PlacelistMode.WITHOUT_PLACES, CommentMode.NONE);
			// Then
			assertNotNull(result);
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistService, times(1)).canGet(eq(testUser), eq(testPlacelist));
			verify(mockPlacelistMapper, times(1)).toFullDTO(eq(testPlacelist), eq(PlacelistMode.WITHOUT_PLACES),
					eq(CommentMode.NONE));
		}

		/**
		 * Should throw exception for invalid ID
		 */
		@Test
		@DisplayName("Should throw exception for invalid ID")
		void shouldThrowExceptionForInvalidId() throws FunctionalException, TechnicalException {
			// Given
			when(mockPlacelistRepo.get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(null);
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			doThrow(new RestrictedAccessException("Placelist not found")).when(mockPlacelistService)
					.canGet(eq(testUser), eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.get(999, 1, PlacelistMode.WITHOUT_PLACES, CommentMode.NONE));
			assertNotNull(raex.getMessage());
			verify(mockPlacelistRepo, times(1)).get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistService, times(1)).canGet(eq(testUser), eq(null));
		}
	}

	/**
	 * Add placelist tests
	 */
	@Nested
	@DisplayName("Add placelist tests")
	class AddPlacelistTests {

		/**
		 * Should add new placelist
		 */
		@Test
		@DisplayName("Should add new placelist")
		void shouldAddNewPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.count(eq(1))).thenReturn(0);
			when(mockPlacelistRepo.add(eq(testPlacelist))).thenReturn(testPlacelist);
			when(mockPlacelistMapper.toEntity(eq(testPlacelistCreateDTO), eq(testUser))).thenReturn(testPlacelist);
			when(mockPlacelistMapper.toBasicDTO(any(Placelist.class))).thenReturn(testPlacelistDTO);
			// When
			PlacelistDTO result = placelistUC.add(testPlacelistCreateDTO, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).count(eq(1));
			verify(mockPlacelistService, times(1)).canAdd(eq(testUser), eq(testPlacelist), eq(0));
			verify(mockPlacelistRepo, times(1)).add(eq(testPlacelist));
			verify(mockPlacelistMapper, times(1)).toEntity(eq(testPlacelistCreateDTO), eq(testUser));
			verify(mockPlacelistMapper, times(1)).toBasicDTO(any(Placelist.class));
		}

		/**
		 * Should throw exception when user has reached placelist limit
		 */
		@Test
		@DisplayName("Should throw exception when user has reached placelist limit")
		void shouldThrowExceptionWhenUserHasReachedPlacelistLimit() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistMapper.toEntity(eq(testPlacelistCreateDTO), eq(testUser))).thenReturn(testPlacelist);
			when(mockPlacelistRepo.count(eq(1))).thenReturn(20);
			doThrow(new RestrictedAccessException("User has reached placelist limit")).when(mockPlacelistService)
					.canAdd(eq(testUser), eq(testPlacelist), eq(20));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.add(testPlacelistCreateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistMapper, times(1)).toEntity(eq(testPlacelistCreateDTO), eq(testUser));
			verify(mockPlacelistRepo, times(1)).count(eq(1));
			verify(mockPlacelistService, times(1)).canAdd(eq(testUser), eq(testPlacelist), eq(20));
		}
	}

	/**
	 * Update placelist tests
	 */
	@Nested
	@DisplayName("Update placelist tests")
	class UpdatePlacelistTests {

		/**
		 * Should update existing placelist
		 */
		@Test
		@DisplayName("Should update existing placelist")
		void shouldUpdateExistingPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockPlacelistMapper.applyUpdate(eq(testPlacelistUpdateDTO), eq(testPlacelist)))
					.thenReturn(testPlacelist);
			when(mockPlacelistRepo.update(eq(testPlacelist))).thenReturn(testPlacelist);
			when(mockPlacelistMapper.toBasicDTO(any(Placelist.class))).thenReturn(testPlacelistDTO);
			// When
			PlacelistDTO result = placelistUC.update(testPlacelistUpdateDTO, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canUpdate(eq(testUser), eq(testPlacelist));
			verify(mockPlacelistMapper, times(1)).applyUpdate(eq(testPlacelistUpdateDTO), eq(testPlacelist));
			verify(mockPlacelistRepo, times(1)).update(eq(testPlacelist));
			verify(mockPlacelistMapper, times(1)).toBasicDTO(any(Placelist.class));
		}

		/**
		 * Should throw exception when updating non-existent placelist
		 */
		@Test
		@DisplayName("Should throw exception when updating non-existent placelist")
		void shouldThrowExceptionWhenUpdatingNonExistentPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE))).thenReturn(null);
			doThrow(new RestrictedAccessException("Placelist not found")).when(mockPlacelistService)
					.canUpdate(eq(testUser), eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.update(testPlacelistUpdateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canUpdate(eq(testUser), eq(null));
		}

		/**
		 * Should throw exception when user lacks update permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks update permission")
		void shouldThrowExceptionWhenUserLacksUpdatePermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			doThrow(new RestrictedAccessException("User cannot update this placelist")).when(mockPlacelistService)
					.canUpdate(eq(testUser), eq(testPlacelist));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.update(testPlacelistUpdateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canUpdate(eq(testUser), eq(testPlacelist));
		}
	}

	/**
	 * Delete placelist tests
	 */
	@Nested
	@DisplayName("Delete placelist tests")
	class DeletePlacelistTests {

		/**
		 * Should delete existing placelist
		 */
		@Test
		@DisplayName("Should delete existing placelist")
		void shouldDeleteExistingPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockPlacelistRepo.delete(eq(1))).thenReturn(testPlacelist);
			when(mockPlacelistMapper.toBasicDTO(any(Placelist.class))).thenReturn(testPlacelistDTO);
			// When
			PlacelistDTO result = placelistUC.delete(1, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canDelete(eq(testUser), eq(testPlacelist));
			verify(mockPlacelistRepo, times(1)).delete(eq(1));
			verify(mockPlacelistMapper, times(1)).toBasicDTO(any(Placelist.class));
		}

		/**
		 * Should throw exception when deleting non-existent placelist
		 */
		@Test
		@DisplayName("Should throw exception when deleting non-existent placelist")
		void shouldThrowExceptionWhenDeletingNonExistentPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(null);
			doThrow(new RestrictedAccessException("Placelist not found")).when(mockPlacelistService)
					.canDelete(eq(testUser), eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.delete(999, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canDelete(eq(testUser), eq(null));
		}

		/**
		 * Should throw exception when user lacks delete permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks delete permission")
		void shouldThrowExceptionWhenUserLacksDeletePermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			doThrow(new RestrictedAccessException("User cannot delete this placelist")).when(mockPlacelistService)
					.canDelete(eq(testUser), eq(testPlacelist));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.delete(1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canDelete(eq(testUser), eq(testPlacelist));
		}

		/**
		 * Should reject delete when user A tries to delete user B placelist
		 */
		@Test
		@DisplayName("Should reject delete when user A tries to delete user B placelist")
		void shouldRejectDeleteWhenUserATriesToDeleteUserBPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(TestConstants.ID))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(TestConstants.ID), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelistOwnedByOtherUser);
			doThrow(new RestrictedAccessException("User A cannot delete placelist owned by user B"))
					.when(mockPlacelistService).canDelete(eq(testUser), eq(testPlacelistOwnedByOtherUser));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.delete(TestConstants.ID, TestConstants.ID));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(TestConstants.ID));
			verify(mockPlacelistRepo, times(1)).get(eq(TestConstants.ID), eq(PlacelistMode.WITHOUT_PLACES),
					eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canDelete(eq(testUser), eq(testPlacelistOwnedByOtherUser));
		}
	}

	/**
	 * Get placelist comments tests
	 */
	@Nested
	@DisplayName("Get placelist comments tests")
	class GetPlacelistCommentsTests {

		/**
		 * Should return comments for existing placelist
		 */
		@Test
		@DisplayName("Should return comments for existing placelist")
		void shouldReturnCommentsForExistingPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockCommentRepo.getAll(eq(1), eq(1), eq(Placelist.class))).thenReturn(testComments);
			when(mockCommentMapper.toDTOs(any())).thenReturn(testCommentDTOs);
			// When
			var result = placelistUC.getComments(1, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canGet(eq(testUser), eq(testPlacelist));
			verify(mockCommentRepo, times(1)).getAll(eq(1), eq(1), eq(Placelist.class));
			verify(mockCommentMapper, times(1)).toDTOs(any());
		}

		/**
		 * Should throw exception when placelist does not exist
		 */
		@Test
		@DisplayName("Should throw exception when placelist does not exist")
		void shouldThrowExceptionWhenPlacelistDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(null);
			doThrow(new RestrictedAccessException("Placelist not found")).when(mockPlacelistService)
					.canGet(eq(testUser), eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.getComments(999, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canGet(eq(testUser), eq(null));
		}

		/**
		 * Should throw exception when user lacks permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks permission")
		void shouldThrowExceptionWhenUserLacksPermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			doThrow(new RestrictedAccessException("User cannot access this placelist")).when(mockPlacelistService)
					.canGet(eq(testUser), eq(testPlacelist));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.getComments(1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canGet(eq(testUser), eq(testPlacelist));
		}
	}

	/**
	 * Add placelist comment tests
	 */
	@Nested
	@DisplayName("Add placelist comment tests")
	class AddPlacelistCommentTests {

		/**
		 * Should add comment to existing placelist
		 */
		@Test
		@DisplayName("Should add comment to existing placelist")
		void shouldAddCommentToExistingPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockCommentRepo.add(any(), any(), eq(Placelist.class))).thenReturn(null);
			when(mockCommentMapper.toDTO(any())).thenReturn(testCommentDTO);
			// When
			var result = placelistUC.addComment(1, testCommentCreateDTO, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canAddComment(eq(testUser), eq(testPlacelist), eq(false));
			verify(mockCommentRepo, times(1)).add(any(), any(), eq(Placelist.class));
			verify(mockCommentMapper, times(1)).toDTO(any());
		}

		/**
		 * Should increment placelist total comments when adding a comment
		 */
		@Test
		@DisplayName("Should increment placelist total comments when adding a comment")
		void shouldIncrementPlacelistTotalCommentsWhenAddingComment() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockCommentMapper.toEntity(eq(testCommentCreateDTO), eq(testUser), eq(testPlacelist),
					eq(Placelist.class))).thenReturn(testComment);
			when(mockCommentRepo.add(eq(1), eq(testComment), eq(Placelist.class))).thenAnswer(invocation -> {
				TestFixtures.addComment(testPlacelist);
				return testComment;
			});
			when(mockCommentMapper.toDTO(eq(testComment))).thenReturn(testCommentDTO);
			// When
			placelistUC.addComment(1, testCommentCreateDTO, 1);
			// Then
			assertEquals(1, testPlacelist.getTotalComments());
			verify(mockCommentRepo, times(1)).add(eq(1), eq(testComment), eq(Placelist.class));
		}

		/**
		 * Should throw exception when placelist does not exist
		 */
		@Test
		@DisplayName("Should throw exception when placelist does not exist")
		void shouldThrowExceptionWhenPlacelistDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(null);
			doThrow(new RestrictedAccessException("Placelist not found")).when(mockPlacelistService)
					.canAddComment(eq(testUser), eq(null), eq(false));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.addComment(999, testCommentCreateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canAddComment(eq(testUser), eq(null), eq(false));
		}

		/**
		 * Should throw exception when user lacks permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks permission")
		void shouldThrowExceptionWhenUserLacksPermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			doThrow(new RestrictedAccessException("User cannot comment on this placelist")).when(mockPlacelistService)
					.canAddComment(eq(testUser), eq(testPlacelist), eq(false));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.addComment(1, testCommentCreateDTO, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canAddComment(eq(testUser), eq(testPlacelist), eq(false));
		}
	}

	/**
	 * Delete placelist comment tests
	 */
	@Nested
	@DisplayName("Delete placelist comment tests")
	class DeletePlacelistCommentTests {

		/**
		 * Should delete comment from existing placelist
		 */
		@Test
		@DisplayName("Should delete comment from existing placelist")
		void shouldDeleteCommentFromExistingPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockCommentRepo.get(eq(1), eq(1), eq(Placelist.class))).thenReturn(testComment);
			when(mockCommentRepo.delete(eq(1), eq(1), eq(Placelist.class))).thenReturn(testComment);
			when(mockCommentMapper.toDTO(any())).thenReturn(testCommentDTO);
			// When
			var result = placelistUC.deleteComment(1, 1, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockCommentRepo, times(1)).get(eq(1), eq(1), eq(Placelist.class));
			verify(mockPlacelistService, times(1)).canDeleteComment(eq(testUser), eq(testPlacelist), eq(testComment));
			verify(mockCommentRepo, times(1)).delete(eq(1), eq(1), eq(Placelist.class));
			verify(mockCommentMapper, times(1)).toDTO(any());
		}

		/**
		 * Should decrement placelist total comments when deleting a comment
		 */
		@Test
		@DisplayName("Should decrement placelist total comments when deleting a comment")
		void shouldDecrementPlacelistTotalCommentsWhenDeletingComment() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelistWithComments);
			when(mockCommentRepo.get(eq(1), eq(1), eq(Placelist.class))).thenReturn(testComment);
			when(mockCommentRepo.delete(eq(1), eq(1), eq(Placelist.class))).thenAnswer(invocation -> {
				TestFixtures.removeComment(testPlacelistWithComments);
				return testComment;
			});
			when(mockCommentMapper.toDTO(eq(testComment))).thenReturn(testCommentDTO);
			// When
			placelistUC.deleteComment(1, 1, 1);
			// Then
			assertEquals(TestConstants.TOTAL_COMMENTS - 1, testPlacelistWithComments.getTotalComments());
			verify(mockCommentRepo, times(1)).delete(eq(1), eq(1), eq(Placelist.class));
		}

		/**
		 * Should throw exception when placelist does not exist
		 */
		@Test
		@DisplayName("Should throw exception when placelist does not exist")
		void shouldThrowExceptionWhenPlacelistDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(null);
			doThrow(new RestrictedAccessException("Placelist not found")).when(mockPlacelistService)
					.canDeleteComment(eq(testUser), eq(null), eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.deleteComment(999, 1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canDeleteComment(eq(testUser), eq(null), eq(null));
		}

		/**
		 * Should throw exception when comment does not exist
		 */
		@Test
		@DisplayName("Should throw exception when comment does not exist")
		void shouldThrowExceptionWhenCommentDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockCommentRepo.get(eq(999), eq(1), eq(Placelist.class)))
					.thenThrow(new NotExistCommentException("Comment does not exist"));
			// When & Then
			NotExistCommentException necex = assertThrows(NotExistCommentException.class,
					() -> placelistUC.deleteComment(1, 999, 1));
			assertNotNull(necex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockCommentRepo, times(1)).get(eq(999), eq(1), eq(Placelist.class));
			verify(mockPlacelistService, never()).canDeleteComment(eq(testUser), eq(testPlacelist), eq(null));
		}

		/**
		 * Should throw exception when user lacks permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks permission")
		void shouldThrowExceptionWhenUserLacksPermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockCommentRepo.get(eq(1), eq(1), eq(Placelist.class))).thenReturn(null);
			doThrow(new RestrictedAccessException("User cannot delete this comment")).when(mockPlacelistService)
					.canDeleteComment(eq(testUser), eq(testPlacelist), eq(null));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.deleteComment(1, 1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockCommentRepo, times(1)).get(eq(1), eq(1), eq(Placelist.class));
			verify(mockPlacelistService, times(1)).canDeleteComment(eq(testUser), eq(testPlacelist), eq(null));
		}

		/**
		 * Should throw exception when comment is not associated with the placelist
		 */
		@Test
		@DisplayName("Should throw exception when comment is not associated with the placelist")
		void shouldThrowExceptionWhenCommentIsNotAssociatedWithThePlacelist()
				throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockCommentRepo.get(eq(1), eq(1), eq(Placelist.class)))
					.thenThrow(new NotExistCommentException("Comment does not exist"));
			// When & Then
			NotExistCommentException necex = assertThrows(NotExistCommentException.class,
					() -> placelistUC.deleteComment(1, 1, 1));
			assertNotNull(necex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockCommentRepo, times(1)).get(eq(1), eq(1), eq(Placelist.class));
			verify(mockPlacelistService, never()).canDeleteComment(eq(testUser), eq(testPlacelist), any());
		}
	}

	/**
	 * Add place to placelist tests
	 */
	@Nested
	@DisplayName("Add place to placelist tests")
	class AddPlaceToPlacelistTests {

		/**
		 * Should add place to existing placelist
		 */
		@Test
		@DisplayName("Should add place to existing placelist")
		void shouldAddPlaceToExistingPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPlacelistRepo.countPlacesIn(eq(1))).thenReturn(0);
			when(mockPlacelistRepo.addPlace(eq(1), eq(1))).thenReturn(testPlace);
			when(mockPlaceMapper.toBasicDTO(any(Place.class))).thenReturn(testPlaceDTO);
			// When
			var result = placelistUC.addPlace(1, 1, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlacelistRepo, times(1)).countPlacesIn(eq(1));
			verify(mockPlacelistService, times(1)).canAddPlace(eq(testUser), eq(testPlacelist), eq(testPlace), eq(0));
			verify(mockPlacelistRepo, times(1)).addPlace(eq(1), eq(1));
			verify(mockPlaceMapper, times(1)).toBasicDTO(any(Place.class));
		}

		/**
		 * Should increment placelist total places when adding a place
		 */
		@Test
		@DisplayName("Should increment placelist total places when adding a place")
		void shouldIncrementPlacelistTotalPlacesWhenAddingPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPlacelistRepo.countPlacesIn(eq(1))).thenReturn(0);
			when(mockPlacelistRepo.addPlace(eq(1), eq(1))).thenAnswer(invocation -> {
				TestFixtures.addPlace(testPlacelist);
				return testPlace;
			});
			when(mockPlaceMapper.toBasicDTO(any(Place.class))).thenReturn(testPlaceDTO);
			// When
			placelistUC.addPlace(1, 1, 1);
			// Then
			assertEquals(1, testPlacelist.getTotalPlaces());
			verify(mockPlacelistRepo, times(1)).addPlace(eq(1), eq(1));
		}

		/**
		 * Should throw exception when placelist does not exist
		 */
		@Test
		@DisplayName("Should throw exception when placelist does not exist")
		void shouldThrowExceptionWhenPlacelistDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(null);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			doThrow(new RestrictedAccessException("Placelist not found")).when(mockPlacelistService)
					.canAddPlace(eq(testUser), eq(null), eq(testPlace), eq(0));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.addPlace(999, 1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlacelistService, times(1)).canAddPlace(eq(testUser), eq(null), eq(testPlace), eq(0));
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockPlaceRepo.get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(null);
			doThrow(new RestrictedAccessException("Place not found")).when(mockPlacelistService)
					.canAddPlace(eq(testUser), eq(testPlacelist), eq(null), eq(0));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.addPlace(1, 999, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlaceRepo, times(1)).get(eq(999), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlacelistService, times(1)).canAddPlace(eq(testUser), eq(testPlacelist), eq(null), eq(0));
		}

		/**
		 * Should throw exception when placelist has reached place limit
		 */
		@Test
		@DisplayName("Should throw exception when placelist has reached place limit")
		void shouldThrowExceptionWhenPlacelistHasReachedPlaceLimit() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPlacelistRepo.countPlacesIn(eq(1))).thenReturn(10);
			doThrow(new RestrictedAccessException("Placelist has reached place limit")).when(mockPlacelistService)
					.canAddPlace(eq(testUser), eq(testPlacelist), eq(testPlace), eq(10));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.addPlace(1, 1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlacelistRepo, times(1)).countPlacesIn(eq(1));
			verify(mockPlacelistService, times(1)).canAddPlace(eq(testUser), eq(testPlacelist), eq(testPlace), eq(10));
		}

		/**
		 * Should throw exception when user lacks permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks permission")
		void shouldThrowExceptionWhenUserLacksPermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockPlaceRepo.get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE))).thenReturn(testPlace);
			when(mockPlacelistRepo.countPlacesIn(eq(1))).thenReturn(0);
			doThrow(new RestrictedAccessException("User cannot add place to this placelist")).when(mockPlacelistService)
					.canAddPlace(eq(testUser), eq(testPlacelist), eq(testPlace), eq(0));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.addPlace(1, 1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlaceRepo, times(1)).get(eq(1), eq(CommentMode.NONE), eq(PhotoMode.NONE));
			verify(mockPlacelistRepo, times(1)).countPlacesIn(eq(1));
			verify(mockPlacelistService, times(1)).canAddPlace(eq(testUser), eq(testPlacelist), eq(testPlace), eq(0));
		}
	}

	/**
	 * Remove place from placelist tests
	 */
	@Nested
	@DisplayName("Remove place from placelist tests")
	class RemovePlaceFromPlacelistTests {

		/**
		 * Should remove place from existing placelist
		 */
		@Test
		@DisplayName("Should remove place from existing placelist")
		void shouldRemovePlaceFromExistingPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockPlacelistRepo.removePlace(eq(1), eq(1))).thenReturn(testPlace);
			when(mockPlaceMapper.toBasicDTO(any(Place.class))).thenReturn(testPlaceDTO);
			// When
			var result = placelistUC.removePlace(1, 1, 1);
			// Then
			assertNotNull(result);
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canRemovePlace(eq(testUser), eq(testPlacelist));
			verify(mockPlacelistRepo, times(1)).removePlace(eq(1), eq(1));
			verify(mockPlaceMapper, times(1)).toBasicDTO(any(Place.class));
		}

		/**
		 * Should decrement placelist total places when removing a place
		 */
		@Test
		@DisplayName("Should decrement placelist total places when removing a place")
		void shouldDecrementPlacelistTotalPlacesWhenRemovingPlace() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelistWithPlaces);
			when(mockPlacelistRepo.removePlace(eq(1), eq(1))).thenAnswer(invocation -> {
				TestFixtures.removePlace(testPlacelistWithPlaces);
				return testPlace;
			});
			when(mockPlaceMapper.toBasicDTO(any(Place.class))).thenReturn(testPlaceDTO);
			// When
			placelistUC.removePlace(1, 1, 1);
			// Then
			assertEquals(TestConstants.TOTAL_PLACES - 1, testPlacelistWithPlaces.getTotalPlaces());
			verify(mockPlacelistRepo, times(1)).removePlace(eq(1), eq(1));
		}

		/**
		 * Should throw exception when placelist does not exist
		 */
		@Test
		@DisplayName("Should throw exception when placelist does not exist")
		void shouldThrowExceptionWhenPlacelistDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenThrow(new NotExistPlacelistException("Placelist does not exist"));
			// When & Then
			NotExistPlacelistException nepex = assertThrows(NotExistPlacelistException.class,
					() -> placelistUC.removePlace(999, 1, 1));
			assertNotNull(nepex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(999), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, never()).canRemovePlace(any(), any());
			verify(mockPlacelistRepo, never()).removePlace(any(), any());
		}

		/**
		 * Should throw exception when user lacks permission
		 */
		@Test
		@DisplayName("Should throw exception when user lacks permission")
		void shouldThrowExceptionWhenUserLacksPermission() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			doThrow(new RestrictedAccessException("User lacks permission")).when(mockPlacelistService)
					.canRemovePlace(eq(testUser), eq(testPlacelist));
			// When & Then
			RestrictedAccessException raex = assertThrows(RestrictedAccessException.class,
					() -> placelistUC.removePlace(1, 1, 1));
			assertNotNull(raex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canRemovePlace(eq(testUser), eq(testPlacelist));
			verify(mockPlacelistRepo, never()).removePlace(any(), any());
		}

		/**
		 * Should throw exception when place does not exist
		 */
		@Test
		@DisplayName("Should throw exception when place does not exist")
		void shouldThrowExceptionWhenPlaceDoesNotExist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockPlacelistRepo.removePlace(eq(1), eq(999)))
					.thenThrow(new NotExistPlaceException("Place does not exist"));
			// When & Then
			NotExistPlaceException nepex = assertThrows(NotExistPlaceException.class,
					() -> placelistUC.removePlace(1, 999, 1));
			assertNotNull(nepex.getMessage());
			verify(mockUserRepo, times(1)).getById(eq(1));
			verify(mockPlacelistRepo, times(1)).get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE));
			verify(mockPlacelistService, times(1)).canRemovePlace(eq(testUser), eq(testPlacelist));
			verify(mockPlacelistRepo, times(1)).removePlace(eq(1), eq(999));
		}
	}

	/**
	 * Count owner placelists tests
	 */
	@Nested
	@DisplayName("Count owner placelists tests")
	class CountOwnerPlacelistsTests {

		/**
		 * Should return count DTO for owner placelists
		 */
		@Test
		@DisplayName("Should return count DTO for owner placelists")
		void shouldReturnCountDtoForOwnerPlacelists() throws FunctionalException, TechnicalException {
			// Given
			when(mockPlacelistRepo.count(eq(1))).thenReturn(2);
			when(mockCountMapper.toDTO(eq(2))).thenReturn(testCountDTO2);
			// When
			CountDTO result = placelistUC.countOwnerPlacelists(1);
			// Then
			assertNotNull(result);
			assertEquals(2, result.getCount());
			verify(mockPlacelistRepo, times(1)).count(eq(1));
			verify(mockCountMapper, times(1)).toDTO(eq(2));
		}
	}

	/**
	 * Count owner comment on placelist tests
	 */
	@Nested
	@DisplayName("Count owner comment on placelist tests")
	class CountOwnerCommentOnPlacelistTests {

		/**
		 * Should return count of placelist comments by requesting user
		 */
		@Test
		@DisplayName("Should return count of placelist comments by requesting user")
		void shouldReturnCountOfPlacelistCommentsByRequestingUser() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockCommentRepo.hasCommented(eq(1), eq(1), eq(Placelist.class))).thenReturn(true);
			when(mockCountMapper.toDTO(eq(1))).thenReturn(testCountDTO1);
			// When
			CountDTO result = placelistUC.countOwnerComment(1, 1);
			// Then
			assertNotNull(result);
			assertEquals(1, result.getCount());
			verify(mockPlacelistService, times(1)).canGet(eq(testUser), eq(testPlacelist));
			verify(mockCommentRepo, times(1)).hasCommented(eq(1), eq(1), eq(Placelist.class));
			verify(mockCountMapper, times(1)).toDTO(eq(1));
		}

		/**
		 * Should throw exception when user cannot access placelist for comment count
		 */
		@Test
		@DisplayName("Should throw exception when user cannot access placelist for comment count")
		void shouldThrowExceptionWhenUserCannotAccessPlacelistForCommentCount()
				throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			doThrow(new RestrictedAccessException("denied")).when(mockPlacelistService).canGet(eq(testUser),
					eq(testPlacelist));
			// When & Then
			assertThrows(RestrictedAccessException.class, () -> placelistUC.countOwnerComment(1, 1));
			verify(mockCommentRepo, never()).getAll(any(), any(), any());
		}
	}

	/**
	 * Count places in placelist tests
	 */
	@Nested
	@DisplayName("Count places in placelist tests")
	class CountPlacesInPlacelistTests {

		/**
		 * Should return number of places in placelist
		 */
		@Test
		@DisplayName("Should return number of places in placelist")
		void shouldReturnNumberOfPlacesInPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			when(mockPlacelistRepo.countPlacesIn(eq(1))).thenReturn(5);
			when(mockCountMapper.toDTO(eq(5))).thenReturn(testCountDTO5);
			// When
			CountDTO result = placelistUC.countPlacesInPlacelist(1, 1);
			// Then
			assertNotNull(result);
			assertEquals(5, result.getCount());
			verify(mockPlacelistRepo, times(1)).countPlacesIn(eq(1));
			verify(mockCountMapper, times(1)).toDTO(eq(5));
		}

		/**
		 * Should throw exception when user cannot read placelist for place count
		 */
		@Test
		@DisplayName("Should throw exception when user cannot read placelist for place count")
		void shouldThrowExceptionWhenUserCannotReadPlacelistForPlaceCount()
				throws FunctionalException, TechnicalException {
			// Given
			when(mockUserRepo.getById(eq(1))).thenReturn(testUser);
			when(mockPlacelistRepo.get(eq(1), eq(PlacelistMode.WITHOUT_PLACES), eq(CommentMode.NONE)))
					.thenReturn(testPlacelist);
			// When & Then
			doThrow(new RestrictedAccessException("denied")).when(mockPlacelistService).canGet(eq(testUser),
					eq(testPlacelist));
			assertThrows(RestrictedAccessException.class, () -> placelistUC.countPlacesInPlacelist(1, 1));
			verify(mockPlacelistRepo, never()).countPlacesIn(any());
		}
	}
}
