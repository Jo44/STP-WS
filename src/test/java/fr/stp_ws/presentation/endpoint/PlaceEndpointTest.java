package fr.stp_ws.presentation.endpoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.security.Principal;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import fr.stp_ws.application.usecase.inter.IPlaceUC;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.MaxPhotoException;
import fr.stp_ws.domain.exception.MaxPlaceException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.CommentDeleteDTO;
import fr.stp_ws.domain.model.dto.resource.request.PhotoCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PhotoDeleteDTO;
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
import fr.stp_ws.fixtures.preset.PhotoDTOPreset;
import fr.stp_ws.fixtures.preset.PlaceDTOPreset;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.exception.InvalidRequestException;
import fr.stp_ws.presentation.exception.UnauthorizedException;
import fr.stp_ws.presentation.validation.validator.CommentValidator;
import fr.stp_ws.presentation.validation.validator.ParameterValidator;
import fr.stp_ws.presentation.validation.validator.PhotoValidator;
import fr.stp_ws.presentation.validation.validator.PlaceValidator;
import jakarta.ws.rs.core.SecurityContext;

/**
 * Place endpoint tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class PlaceEndpointTest {

	private PlaceEndpoint placeEndpoint;
	private IPlaceUC placeUC;
	private ParameterValidator paramValidator;
	private PlaceValidator placeValidator;
	private CommentValidator commentValidator;
	private PhotoValidator photoValidator;
	private SecurityContext securityContext;
	private final PlaceCreateDTO defaultPlaceCreateDTO;
	private final PlaceCreateDTO emptyPlaceCreateDTO;
	private final PlaceUpdateDTO updatedPlaceUpdateDTO;
	private final PlaceUpdateDTO emptyPlaceUpdateDTO;
	private final CommentDTO defaultCommentDTO;
	private final CommentCreateDTO defaultCommentCreateDTO;
	private final CommentCreateDTO emptyCommentCreateDTO;
	private final CommentDeleteDTO commentToDeleteDTO;
	private final CommentDeleteDTO emptyCommentDeleteDTO;
	private final PhotoDTO defaultPhotoDTO;
	private final PhotoCreateDTO defaultPhotoCreateDTO;
	private final PhotoCreateDTO emptyPhotoCreateDTO;
	private final PhotoDeleteDTO photoToDeleteDTO;
	private final PhotoDeleteDTO emptyPhotoDeleteDTO;
	private final CountDTO ownerPlaceCountDTO;
	private final CountDTO ownerCommentCountDTO;
	private final CountDTO photoCountDTO;
	private final PlaceDTO firstUserPlaceDTO;
	private final PlaceDTO secondUserPlaceDTO;
	private final PlaceDTO firstTouristPlaceDTO;
	private final PlaceDTO secondTouristPlaceDTO;
	private final PlaceDTO retrievedPlaceDTO;
	private final PlaceDTO addedPlaceDTO;
	private final PlaceDTO updatedPlaceDTO;
	private final PlaceDTO deletedPlaceDTO;
	private final CommentDTO secondListedCommentDTO;
	private final CommentDTO addedCommentDTO;
	private final CommentDTO deletedCommentDTO;
	private final PhotoDTO deletedPhotoDTO;

	/**
	 * Constructor
	 */
	public PlaceEndpointTest() {
		// Initialize test fixtures
		defaultPlaceCreateDTO = TestFixtures.getPlaceCreateDTO(PlaceDTOPreset.DEFAULT);
		emptyPlaceCreateDTO = TestFixtures.getPlaceCreateDTO(PlaceDTOPreset.EMPTY);
		updatedPlaceUpdateDTO = TestFixtures.getPlaceUpdateDTO(PlaceDTOPreset.DEFAULT, TestConstants.ID);
		emptyPlaceUpdateDTO = TestFixtures.getPlaceUpdateDTO(PlaceDTOPreset.EMPTY, null);
		defaultCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT);
		defaultCommentCreateDTO = TestFixtures.getCommentCreateDTO(CommentDTOPreset.DEFAULT);
		emptyCommentCreateDTO = TestFixtures.getCommentCreateDTO(CommentDTOPreset.EMPTY);
		commentToDeleteDTO = TestFixtures.getCommentDeleteDTO(CommentDTOPreset.DEFAULT);
		emptyCommentDeleteDTO = TestFixtures.getCommentDeleteDTO(CommentDTOPreset.EMPTY);
		defaultPhotoDTO = TestFixtures.getPhotoDTO(PhotoDTOPreset.DEFAULT);
		defaultPhotoCreateDTO = TestFixtures.getPhotoCreateDTO(PhotoDTOPreset.DEFAULT);
		emptyPhotoCreateDTO = TestFixtures.getPhotoCreateDTO(PhotoDTOPreset.EMPTY);
		photoToDeleteDTO = TestFixtures.getPhotoDeleteDTO(PhotoDTOPreset.DEFAULT);
		emptyPhotoDeleteDTO = TestFixtures.getPhotoDeleteDTO(PhotoDTOPreset.EMPTY);
		ownerPlaceCountDTO = TestFixtures.getCountDTO(8);
		ownerCommentCountDTO = TestFixtures.getCountDTO(1);
		photoCountDTO = TestFixtures.getCountDTO(4);
		firstUserPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.DEFAULT);
		secondUserPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.DEFAULT);
		firstTouristPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.DEFAULT);
		secondTouristPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.DEFAULT);
		retrievedPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.DEFAULT, TestConstants.ID);
		addedPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.DEFAULT, TestConstants.ID);
		updatedPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.DEFAULT, TestConstants.ID);
		deletedPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.DEFAULT, TestConstants.ID);
		secondListedCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT);
		addedCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT, TestConstants.ID);
		deletedCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT, TestConstants.ID);
		deletedPhotoDTO = TestFixtures.getPhotoDTO(PhotoDTOPreset.DEFAULT, TestConstants.ID);
	}

	/**
	 * Set up system under test and mocks
	 *
	 * @throws Exception
	 */
	@BeforeEach
	void setUp() throws Exception {
		// Wire mocks into endpoint
		placeUC = mock(IPlaceUC.class);
		paramValidator = mock(ParameterValidator.class);
		placeValidator = mock(PlaceValidator.class);
		commentValidator = mock(CommentValidator.class);
		photoValidator = mock(PhotoValidator.class);
		securityContext = mock(SecurityContext.class);
		Principal principal = () -> String.valueOf(TestConstants.ID);
		when(securityContext.getUserPrincipal()).thenReturn(principal);
		// Default: all validators return an empty collector (=> request valid)
		when(paramValidator.validateID(anyInt())).thenReturn(new FieldErrorCollector());
		when(paramValidator.validateEntityFilters(anyString(), anyString())).thenReturn(new FieldErrorCollector());
		when(paramValidator.validateAreaSearch(anyDouble(), anyDouble(), anyDouble(), anyDouble()))
				.thenReturn(new FieldErrorCollector());
		when(placeValidator.validateCreate(any(PlaceCreateDTO.class))).thenReturn(new FieldErrorCollector());
		when(placeValidator.validateUpdate(any(PlaceUpdateDTO.class))).thenReturn(new FieldErrorCollector());
		when(commentValidator.validateCreate(any(CommentCreateDTO.class))).thenReturn(new FieldErrorCollector());
		when(commentValidator.validateDelete(any(CommentDeleteDTO.class))).thenReturn(new FieldErrorCollector());
		when(photoValidator.validateCreate(any(PhotoCreateDTO.class))).thenReturn(new FieldErrorCollector());
		when(photoValidator.validateDelete(any(PhotoDeleteDTO.class))).thenReturn(new FieldErrorCollector());
		placeEndpoint = new PlaceEndpoint(paramValidator, placeValidator, commentValidator, photoValidator, placeUC);
		// Inject the mocked SecurityContext
		Field securityContextField = PlaceEndpoint.class.getDeclaredField("securityContext");
		securityContextField.setAccessible(true);
		securityContextField.set(placeEndpoint, securityContext);
	}

	/**
	 * Creates a FieldErrorCollector with an invalid request error for testing
	 * purposes
	 *
	 * @return FieldErrorCollector
	 */
	private FieldErrorCollector invalidCollector() {
		FieldErrorCollector errors = new FieldErrorCollector();
		errors.addError("request", ErrorCode.INVALID_VALUE, "Invalid request");
		return errors;
	}

	/**
	 * Authentication context tests
	 */
	@Nested
	@DisplayName("Authentication context tests")
	class AuthenticationContextTests {

		/**
		 * Should throw exception when principal is invalid
		 */
		@Test
		@DisplayName("Should throw exception when principal is invalid")
		void shouldThrowExceptionWhenPrincipalIsInvalid() throws Exception {
			// Given
			when(securityContext.getUserPrincipal()).thenReturn(null);
			// When & Then
			UnauthorizedException naex = assertThrows(UnauthorizedException.class, () -> placeEndpoint.getPlace(1));
			assertNotNull(naex.getMessage());
		}
	}

	/**
	 * List places with area filter tests
	 */
	@Nested
	@DisplayName("List places with area filter tests")
	class GetPlacesTests {

		/**
		 * Should return merged user and tourist places for all category
		 */
		@Test
		@DisplayName("Should return merged user and tourist places for all category")
		void shouldReturnMergedUserAndTouristPlacesForAllCategory() throws FunctionalException, TechnicalException {
			// Given
			List<PlaceDTO> userPlaces = Arrays.asList(firstUserPlaceDTO, secondUserPlaceDTO);
			List<PlaceDTO> touristPlaces = Arrays.asList(firstTouristPlaceDTO, secondTouristPlaceDTO);
			when(placeUC.getAll(false, TestConstants.ID, EntityCategory.USER, EntityType.EAT, TestConstants.LATITUDE,
					TestConstants.NEW_LATITUDE, TestConstants.LONGITUDE, TestConstants.NEW_LONGITUDE))
					.thenReturn(userPlaces);
			when(placeUC.getAll(false, TestConstants.ID, EntityCategory.TOURIST, EntityType.EAT, TestConstants.LATITUDE,
					TestConstants.NEW_LATITUDE, TestConstants.LONGITUDE, TestConstants.NEW_LONGITUDE))
					.thenReturn(touristPlaces);
			// When
			List<PlaceDTO> response = placeEndpoint.getPlaces(false, "all", "eat", TestConstants.LATITUDE,
					TestConstants.NEW_LATITUDE, TestConstants.LONGITUDE, TestConstants.NEW_LONGITUDE);
			// Then
			assertNotNull(response);
			assertEquals(4, response.size());
			verify(placeUC).getAll(false, TestConstants.ID, EntityCategory.USER, EntityType.EAT, TestConstants.LATITUDE,
					TestConstants.NEW_LATITUDE, TestConstants.LONGITUDE, TestConstants.NEW_LONGITUDE);
			verify(placeUC).getAll(false, TestConstants.ID, EntityCategory.TOURIST, EntityType.EAT,
					TestConstants.LATITUDE, TestConstants.NEW_LATITUDE, TestConstants.LONGITUDE,
					TestConstants.NEW_LONGITUDE);
		}

		/**
		 * Should throw exception when area search parameters are invalid
		 */
		@Test
		@DisplayName("Should throw exception when area search parameters are invalid")
		void shouldThrowExceptionWhenAreaSearchParametersAreInvalid() {
			// Given
			when(paramValidator.validateAreaSearch(TestConstants.LATITUDE, TestConstants.INVALID_LATITUDE,
					TestConstants.LONGITUDE, TestConstants.INVALID_LONGITUDE)).thenReturn(invalidCollector());
			// When & Then
			InvalidRequestException ex = assertThrows(InvalidRequestException.class,
					() -> placeEndpoint.getPlaces(false, "all", "eat", TestConstants.LATITUDE,
							TestConstants.INVALID_LATITUDE, TestConstants.LONGITUDE, TestConstants.INVALID_LONGITUDE));
			assertNotNull(ex.getMessage());
		}
	}

	/**
	 * Get single place tests
	 */
	@Nested
	@DisplayName("Get single place tests")
	class GetPlaceTests {

		/**
		 * Should get place successfully
		 */
		@Test
		@DisplayName("Should get place successfully")
		void shouldGetPlaceSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.get(TestConstants.ID, TestConstants.ID, CommentMode.MAX_3, PhotoMode.MAX_3))
					.thenReturn(retrievedPlaceDTO);
			// When
			PlaceDTO response = placeEndpoint.getPlace(TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(TestConstants.ID, response.getId());
			verify(placeUC).get(TestConstants.ID, TestConstants.ID, CommentMode.MAX_3, PhotoMode.MAX_3);
		}

		/**
		 * Should throw exception when id is invalid
		 */
		@Test
		@DisplayName("Should throw exception when id is invalid")
		void shouldThrowExceptionWhenIdIsInvalid() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.getPlace(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Count owner places endpoint tests
	 */
	@Nested
	@DisplayName("Count owner places endpoint tests")
	class CountOwnerPlacesEndpointTests {

		/**
		 * Should return count DTO from use case
		 */
		@Test
		@DisplayName("Should return count DTO from use case")
		void shouldReturnCountDtoFromUseCase() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.countOwnerPlaces(TestConstants.ID)).thenReturn(ownerPlaceCountDTO);
			// When
			CountDTO response = placeEndpoint.countOwnerPlaces();
			// Then
			assertNotNull(response);
			assertEquals(8, response.getCount());
			verify(placeUC).countOwnerPlaces(TestConstants.ID);
		}
	}

	/**
	 * Add place tests
	 */
	@Nested
	@DisplayName("Add place tests")
	class AddPlaceTests {

		/**
		 * Should add place successfully
		 */
		@Test
		@DisplayName("Should add place successfully")
		void shouldAddPlaceSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.add(defaultPlaceCreateDTO, TestConstants.ID)).thenReturn(addedPlaceDTO);
			// When
			PlaceDTO response = placeEndpoint.addPlace(defaultPlaceCreateDTO);
			// Then
			assertNotNull(response);
			assertEquals(addedPlaceDTO.getId(), response.getId());
			assertEquals(addedPlaceDTO.getTitle(), response.getTitle());
			verify(placeUC).add(defaultPlaceCreateDTO, TestConstants.ID);
		}

		/**
		 * Should throw exception when place payload is invalid
		 */
		@Test
		@DisplayName("Should throw exception when place payload is invalid")
		void shouldThrowExceptionWhenPlacePayloadIsInvalid() {
			// Given
			when(placeValidator.validateCreate(emptyPlaceCreateDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.addPlace(emptyPlaceCreateDTO));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should propagate max place limit exception
		 */
		@Test
		@DisplayName("Should propagate max place limit exception")
		void shouldPropagateMaxPlaceLimitException() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.add(defaultPlaceCreateDTO, TestConstants.ID))
					.thenThrow(new MaxPlaceException("Max place limit reached"));
			// When & Then
			MaxPlaceException mpex = assertThrows(MaxPlaceException.class,
					() -> placeEndpoint.addPlace(defaultPlaceCreateDTO));
			assertNotNull(mpex.getMessage());
		}
	}

	/**
	 * Update place tests
	 */
	@Nested
	@DisplayName("Update place tests")
	class UpdatePlaceTests {

		/**
		 * Should update place successfully
		 */
		@Test
		@DisplayName("Should update place successfully")
		void shouldUpdatePlaceSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.update(updatedPlaceUpdateDTO, TestConstants.ID)).thenReturn(updatedPlaceDTO);
			// When
			PlaceDTO response = placeEndpoint.updatePlace(updatedPlaceUpdateDTO);
			// Then
			assertNotNull(response);
			assertEquals(updatedPlaceDTO.getId(), response.getId());
			assertEquals(updatedPlaceDTO.getTitle(), response.getTitle());
			verify(placeUC).update(updatedPlaceUpdateDTO, TestConstants.ID);
		}

		/**
		 * Should throw exception when place payload is invalid
		 */
		@Test
		@DisplayName("Should throw exception when place payload is invalid")
		void shouldThrowExceptionWhenPlacePayloadIsInvalidOnUpdate() {
			// Given
			when(placeValidator.validateUpdate(emptyPlaceUpdateDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.updatePlace(emptyPlaceUpdateDTO));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Delete place tests
	 */
	@Nested
	@DisplayName("Delete place tests")
	class DeletePlaceTests {

		/**
		 * Should delete place successfully
		 */
		@Test
		@DisplayName("Should delete place successfully")
		void shouldDeletePlaceSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.delete(TestConstants.ID, TestConstants.ID)).thenReturn(deletedPlaceDTO);
			// When
			PlaceDTO response = placeEndpoint.deletePlace(TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(TestConstants.ID, response.getId());
			verify(placeUC).delete(TestConstants.ID, TestConstants.ID);
		}

		/**
		 * Should throw exception when id is invalid
		 */
		@Test
		@DisplayName("Should throw exception when id is invalid")
		void shouldThrowExceptionWhenIdIsInvalidOnDelete() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.deletePlace(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Place comments endpoint tests
	 */
	@Nested
	@DisplayName("Place comments endpoint tests")
	class PlaceCommentEndpointTests {

		/**
		 * Should get all comments for place
		 */
		@Test
		@DisplayName("Should get all comments for place")
		void shouldGetAllCommentsForPlace() throws FunctionalException, TechnicalException {
			// Given
			List<CommentDTO> expectedComments = Arrays.asList(defaultCommentDTO, secondListedCommentDTO);
			when(placeUC.getComments(TestConstants.ID, TestConstants.ID)).thenReturn(expectedComments);
			// When
			List<CommentDTO> response = placeEndpoint.getComments(TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(expectedComments.size(), response.size());
			verify(placeUC).getComments(TestConstants.ID, TestConstants.ID);
		}

		/**
		 * Should throw exception when fetching comments with invalid place id
		 */
		@Test
		@DisplayName("Should throw exception when fetching comments with invalid place id")
		void shouldThrowExceptionWhenFetchingCommentsWithInvalidPlaceId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.getComments(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should add comment to place
		 */
		@Test
		@DisplayName("Should add comment to place")
		void shouldAddCommentToPlace() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.addComment(TestConstants.ID, defaultCommentCreateDTO, TestConstants.ID))
					.thenReturn(addedCommentDTO);
			// When
			CommentDTO response = placeEndpoint.addComment(TestConstants.ID, defaultCommentCreateDTO);
			// Then
			assertNotNull(response);
			assertEquals(addedCommentDTO.getId(), response.getId());
			assertEquals(addedCommentDTO.getRating(), response.getRating());
			assertEquals(addedCommentDTO.getMessage(), response.getMessage());
			verify(placeUC).addComment(TestConstants.ID, defaultCommentCreateDTO, TestConstants.ID);
		}

		/**
		 * Should throw exception when adding comment with invalid place id
		 */
		@Test
		@DisplayName("Should throw exception when adding comment with invalid place id")
		void shouldThrowExceptionWhenAddingCommentWithInvalidPlaceId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.addComment(TestConstants.INVALID_ID, defaultCommentCreateDTO));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should throw exception when comment payload is invalid
		 */
		@Test
		@DisplayName("Should throw exception when comment payload is invalid")
		void shouldThrowExceptionWhenCommentPayloadIsInvalid() {
			// Given
			when(commentValidator.validateCreate(emptyCommentCreateDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.addComment(TestConstants.ID, emptyCommentCreateDTO));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should delete place comment successfully
		 */
		@Test
		@DisplayName("Should delete place comment successfully")
		void shouldDeletePlaceCommentSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.deleteComment(TestConstants.ID, commentToDeleteDTO.getId(), TestConstants.ID))
					.thenReturn(deletedCommentDTO);
			// When
			CommentDTO response = placeEndpoint.deleteComment(TestConstants.ID, commentToDeleteDTO);
			// Then
			assertNotNull(response);
			assertEquals(deletedCommentDTO.getId(), response.getId());
			verify(placeUC).deleteComment(TestConstants.ID, commentToDeleteDTO.getId(), TestConstants.ID);
		}

		/**
		 * Should throw exception when deleting comment with invalid place id
		 */
		@Test
		@DisplayName("Should throw exception when deleting comment with invalid place id")
		void shouldThrowExceptionWhenDeletingCommentWithInvalidPlaceId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.deleteComment(TestConstants.INVALID_ID, commentToDeleteDTO));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should throw exception when comment payload is invalid for delete
		 */
		@Test
		@DisplayName("Should throw exception when comment payload is invalid for delete")
		void shouldThrowExceptionWhenCommentPayloadIsInvalidForDelete() {
			// Given
			when(commentValidator.validateDelete(emptyCommentDeleteDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.deleteComment(TestConstants.ID, emptyCommentDeleteDTO));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Count owner comment endpoint tests
	 */
	@Nested
	@DisplayName("Count owner comment endpoint tests")
	class CountOwnerCommentEndpointTests {

		/**
		 * Should return comment count for place
		 */
		@Test
		@DisplayName("Should return comment count for place")
		void shouldReturnCommentCountForPlace() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.countOwnerComment(TestConstants.ID, TestConstants.ID)).thenReturn(ownerCommentCountDTO);
			// When
			CountDTO response = placeEndpoint.countOwnerComment(TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(1, response.getCount());
			verify(placeUC).countOwnerComment(TestConstants.ID, TestConstants.ID);
		}

		/**
		 * Should throw exception when place id invalid for comment count
		 */
		@Test
		@DisplayName("Should throw exception when place id invalid for comment count")
		void shouldThrowExceptionWhenPlaceIdInvalidForCommentCount() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.countOwnerComment(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Place photos endpoint tests
	 */
	@Nested
	@DisplayName("Place photos endpoint tests")
	class PlacePhotoEndpointTests {

		/**
		 * Should get all photos for place successfully
		 */
		@Test
		@DisplayName("Should get all photos for place successfully")
		void shouldGetAllPhotosForPlaceSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			List<PhotoDTO> expectedPhotos = List.of(defaultPhotoDTO);
			when(placeUC.getPhotos(TestConstants.ID, TestConstants.ID)).thenReturn(expectedPhotos);
			// When
			List<PhotoDTO> response = placeEndpoint.getPhotos(TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(1, response.size());
			assertEquals(defaultPhotoDTO.getId(), response.get(0).getId());
			assertEquals(defaultPhotoDTO.getUrl(), response.get(0).getUrl());
			assertEquals(defaultPhotoDTO.getDescription(), response.get(0).getDescription());
			assertEquals(defaultPhotoDTO.getUploadDate(), response.get(0).getUploadDate());
		}

		/**
		 * Should throw exception when fetching photos with invalid place id
		 */
		@Test
		@DisplayName("Should throw exception when fetching photos with invalid place id")
		void shouldThrowExceptionWhenFetchingPhotosWithInvalidPlaceId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.getPhotos(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should add photo successfully
		 */
		@Test
		@DisplayName("Should add photo successfully")
		void shouldAddPhotoSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.addPhoto(TestConstants.ID, defaultPhotoCreateDTO, TestConstants.ID))
					.thenReturn(defaultPhotoDTO);
			// When
			PhotoDTO response = placeEndpoint.addPhoto(TestConstants.ID, defaultPhotoCreateDTO);
			// Then
			assertNotNull(response);
			assertEquals(defaultPhotoDTO.getId(), response.getId());
			assertEquals(defaultPhotoDTO.getUrl(), response.getUrl());
			assertEquals(defaultPhotoDTO.getDescription(), response.getDescription());
			assertEquals(defaultPhotoDTO.getUploadDate(), response.getUploadDate());
		}

		/**
		 * Should throw exception when adding photo with invalid place id
		 */
		@Test
		@DisplayName("Should throw exception when adding photo with invalid place id")
		void shouldThrowExceptionWhenAddingPhotoWithInvalidPlaceId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.addPhoto(TestConstants.INVALID_ID, defaultPhotoCreateDTO));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should throw exception when photo payload is invalid
		 */
		@Test
		@DisplayName("Should throw exception when photo payload is invalid")
		void shouldThrowExceptionWhenPhotoPayloadIsInvalid() {
			// Given
			when(photoValidator.validateCreate(emptyPhotoCreateDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.addPhoto(TestConstants.ID, emptyPhotoCreateDTO));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should propagate max photo limit exception
		 */
		@Test
		@DisplayName("Should propagate max photo limit exception")
		void shouldPropagateMaxPhotoLimitException() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.addPhoto(TestConstants.ID, defaultPhotoCreateDTO, TestConstants.ID))
					.thenThrow(new MaxPhotoException("Max photo limit reached"));
			// When & Then
			MaxPhotoException mphex = assertThrows(MaxPhotoException.class,
					() -> placeEndpoint.addPhoto(TestConstants.ID, defaultPhotoCreateDTO));
			assertNotNull(mphex.getMessage());
		}

		/**
		 * Should delete photo successfully
		 */
		@Test
		@DisplayName("Should delete photo successfully")
		void shouldDeletePhotoSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.deletePhoto(TestConstants.ID, photoToDeleteDTO.getId(), TestConstants.ID))
					.thenReturn(deletedPhotoDTO);
			// When
			PhotoDTO response = placeEndpoint.deletePhoto(TestConstants.ID, photoToDeleteDTO);
			// Then
			assertNotNull(response);
			assertEquals(deletedPhotoDTO.getId(), response.getId());
			assertEquals(deletedPhotoDTO.getUrl(), response.getUrl());
			assertEquals(deletedPhotoDTO.getDescription(), response.getDescription());
			assertEquals(deletedPhotoDTO.getUploadDate(), response.getUploadDate());
		}

		/**
		 * Should throw exception when deleting photo with invalid place id
		 */
		@Test
		@DisplayName("Should throw exception when deleting photo with invalid place id")
		void shouldThrowExceptionWhenDeletingPhotoWithInvalidPlaceId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.deletePhoto(TestConstants.INVALID_ID, photoToDeleteDTO));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should throw exception when photo payload is invalid for delete
		 */
		@Test
		@DisplayName("Should throw exception when photo payload is invalid for delete")
		void shouldThrowExceptionWhenPhotoPayloadIsInvalidForDelete() {
			// Given
			when(photoValidator.validateDelete(emptyPhotoDeleteDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.deletePhoto(TestConstants.ID, emptyPhotoDeleteDTO));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Count photos endpoint tests
	 */
	@Nested
	@DisplayName("Count photos endpoint tests")
	class CountPhotosEndpointTests {

		/**
		 * Should return photo count for place
		 */
		@Test
		@DisplayName("Should return photo count for place")
		void shouldReturnPhotoCountForPlace() throws FunctionalException, TechnicalException {
			// Given
			when(placeUC.countPhotos(TestConstants.ID, TestConstants.ID)).thenReturn(photoCountDTO);
			// When
			CountDTO response = placeEndpoint.countPhotos(TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(4, response.getCount());
			verify(placeUC).countPhotos(TestConstants.ID, TestConstants.ID);
		}

		/**
		 * Should throw exception when place id invalid for photo count
		 */
		@Test
		@DisplayName("Should throw exception when place id invalid for photo count")
		void shouldThrowExceptionWhenPlaceIdInvalidForPhotoCount() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placeEndpoint.countPhotos(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}
	}
}
