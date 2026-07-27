package fr.stp_ws.presentation.endpoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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

import fr.stp_ws.application.usecase.inter.IPlacelistUC;
import fr.stp_ws.domain.exception.AlreadyAssociatedException;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.MaxPlaceByPlacelistException;
import fr.stp_ws.domain.exception.MaxPlacelistException;
import fr.stp_ws.domain.exception.NotAssociatedException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.CommentDeleteDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.domain.model.dto.resource.response.CountDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlacelistDTO;
import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PlacelistMode;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.CommentDTOPreset;
import fr.stp_ws.fixtures.preset.PlaceDTOPreset;
import fr.stp_ws.fixtures.preset.PlacelistDTOPreset;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.exception.UnauthorizedException;
import fr.stp_ws.presentation.validation.validator.CommentValidator;
import fr.stp_ws.presentation.validation.validator.ParameterValidator;
import fr.stp_ws.presentation.validation.validator.PlacelistValidator;
import jakarta.ws.rs.core.SecurityContext;

/**
 * Placelist endpoint tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class PlacelistEndpointTest {

	private PlacelistEndpoint placelistEndpoint;
	private IPlacelistUC placelistUC;
	private ParameterValidator paramValidator;
	private PlacelistValidator placelistValidator;
	private CommentValidator commentValidator;
	private SecurityContext securityContext;
	private final PlacelistCreateDTO defaultPlacelistCreateDTO;
	private final PlacelistCreateDTO emptyPlacelistCreateDTO;
	private final PlacelistUpdateDTO updatedPlacelistUpdateDTO;
	private final PlacelistUpdateDTO emptyPlacelistUpdateDTO;
	private final CommentDTO defaultCommentDTO;
	private final CommentCreateDTO defaultCommentCreateDTO;
	private final CommentCreateDTO emptyCommentCreateDTO;
	private final CommentDeleteDTO commentToDeleteDTO;
	private final CommentDeleteDTO emptyCommentDeleteDTO;
	private final CountDTO ownerPlacelistCountDTO;
	private final CountDTO ownerCommentCountDTO;
	private final CountDTO placeCountDTO;
	private final PlacelistDTO firstUserPlacelistDTO;
	private final PlacelistDTO secondUserPlacelistDTO;
	private final PlacelistDTO firstTouristPlacelistDTO;
	private final PlacelistDTO secondTouristPlacelistDTO;
	private final PlacelistDTO retrievedPlacelistDTO;
	private final PlacelistDTO addedPlacelistDTO;
	private final PlacelistDTO updatedPlacelistDTO;
	private final PlacelistDTO deletedPlacelistDTO;
	private final CommentDTO secondListedCommentDTO;
	private final CommentDTO addedCommentDTO;
	private final CommentDTO deletedCommentDTO;
	private final PlaceDTO addedPlaceDTO;
	private final PlaceDTO removedPlaceDTO;

	/**
	 * Constructor
	 */
	public PlacelistEndpointTest() {
		// Initialize test fixtures
		defaultPlacelistCreateDTO = TestFixtures.getPlacelistCreateDTO(PlacelistDTOPreset.DEFAULT);
		emptyPlacelistCreateDTO = TestFixtures.getPlacelistCreateDTO(PlacelistDTOPreset.EMPTY);
		updatedPlacelistUpdateDTO = TestFixtures.getPlacelistUpdateDTO(PlacelistDTOPreset.DEFAULT, TestConstants.ID);
		emptyPlacelistUpdateDTO = TestFixtures.getPlacelistUpdateDTO(PlacelistDTOPreset.EMPTY, null);
		defaultCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT);
		defaultCommentCreateDTO = TestFixtures.getCommentCreateDTO(CommentDTOPreset.DEFAULT);
		emptyCommentCreateDTO = TestFixtures.getCommentCreateDTO(CommentDTOPreset.EMPTY);
		commentToDeleteDTO = TestFixtures.getCommentDeleteDTO(CommentDTOPreset.DEFAULT);
		emptyCommentDeleteDTO = TestFixtures.getCommentDeleteDTO(CommentDTOPreset.EMPTY);
		ownerPlacelistCountDTO = TestFixtures.getCountDTO(3);
		ownerCommentCountDTO = TestFixtures.getCountDTO(1);
		placeCountDTO = TestFixtures.getCountDTO(6);
		firstUserPlacelistDTO = TestFixtures.getPlacelistDTO(PlacelistDTOPreset.DEFAULT);
		secondUserPlacelistDTO = TestFixtures.getPlacelistDTO(PlacelistDTOPreset.DEFAULT);
		firstTouristPlacelistDTO = TestFixtures.getPlacelistDTO(PlacelistDTOPreset.DEFAULT);
		secondTouristPlacelistDTO = TestFixtures.getPlacelistDTO(PlacelistDTOPreset.DEFAULT);
		retrievedPlacelistDTO = TestFixtures.getPlacelistDTO(PlacelistDTOPreset.DEFAULT, TestConstants.ID);
		addedPlacelistDTO = TestFixtures.getPlacelistDTO(PlacelistDTOPreset.DEFAULT, TestConstants.ID);
		updatedPlacelistDTO = TestFixtures.getPlacelistDTO(PlacelistDTOPreset.DEFAULT, TestConstants.ID);
		deletedPlacelistDTO = TestFixtures.getPlacelistDTO(PlacelistDTOPreset.DEFAULT, TestConstants.ID);
		secondListedCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT);
		addedCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT, TestConstants.ID);
		deletedCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT, TestConstants.ID);
		addedPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.DEFAULT, TestConstants.ID);
		removedPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.DEFAULT, TestConstants.ID);
	}

	/**
	 * Set up system under test and mocks
	 *
	 * @throws Exception
	 */
	@BeforeEach
	void setUp() throws Exception {
		// Wire mocks into endpoint
		placelistUC = mock(IPlacelistUC.class);
		paramValidator = mock(ParameterValidator.class);
		placelistValidator = mock(PlacelistValidator.class);
		commentValidator = mock(CommentValidator.class);
		securityContext = mock(SecurityContext.class);
		Principal principal = () -> String.valueOf(TestConstants.ID);
		when(securityContext.getUserPrincipal()).thenReturn(principal);
		// Default: validators return an empty collector => request valid
		when(paramValidator.validateID(anyInt())).thenReturn(new FieldErrorCollector());
		when(paramValidator.validateEntityFilters(anyString(), anyString())).thenReturn(new FieldErrorCollector());
		when(placelistValidator.validateCreate(any(PlacelistCreateDTO.class))).thenReturn(new FieldErrorCollector());
		when(placelistValidator.validateUpdate(any(PlacelistUpdateDTO.class))).thenReturn(new FieldErrorCollector());
		when(commentValidator.validateCreate(any(CommentCreateDTO.class))).thenReturn(new FieldErrorCollector());
		when(commentValidator.validateDelete(any(CommentDeleteDTO.class))).thenReturn(new FieldErrorCollector());
		placelistEndpoint = new PlacelistEndpoint(paramValidator, placelistValidator, commentValidator, placelistUC);
		// Inject the mocked SecurityContext
		Field securityContextField = PlacelistEndpoint.class.getDeclaredField("securityContext");
		securityContextField.setAccessible(true);
		securityContextField.set(placelistEndpoint, securityContext);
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
		void shouldThrowExceptionWhenPrincipalIsInvalid() {
			// Given
			when(securityContext.getUserPrincipal()).thenReturn(null);
			// When & Then
			UnauthorizedException naex = assertThrows(UnauthorizedException.class,
					() -> placelistEndpoint.getPlacelist(1));
			assertNotNull(naex.getMessage());
		}
	}

	/**
	 * List placelists tests
	 */
	@Nested
	@DisplayName("List placelists tests")
	class GetPlacelistsTests {

		/**
		 * Should return merged user and tourist placelists for all category
		 */
		@Test
		@DisplayName("Should return merged user and tourist placelists for all category")
		void shouldReturnMergedUserAndTouristPlacelistsForAllCategory() throws FunctionalException, TechnicalException {
			// Given
			List<PlacelistDTO> userPlacelists = Arrays.asList(firstUserPlacelistDTO, secondUserPlacelistDTO);
			List<PlacelistDTO> touristPlacelists = Arrays.asList(firstTouristPlacelistDTO, secondTouristPlacelistDTO);
			when(placelistUC.getAll(false, TestConstants.ID, EntityCategory.USER, EntityType.EAT))
					.thenReturn(userPlacelists);
			when(placelistUC.getAll(false, TestConstants.ID, EntityCategory.TOURIST, EntityType.EAT))
					.thenReturn(touristPlacelists);
			// When
			List<PlacelistDTO> response = placelistEndpoint.getPlacelists(false, "all", "eat");
			// Then
			assertNotNull(response);
			assertEquals(4, response.size());
			verify(placelistUC).getAll(false, TestConstants.ID, EntityCategory.USER, EntityType.EAT);
			verify(placelistUC).getAll(false, TestConstants.ID, EntityCategory.TOURIST, EntityType.EAT);
		}
	}

	/**
	 * Get single placelist tests
	 */
	@Nested
	@DisplayName("Get single placelist tests")
	class GetPlacelistTests {

		/**
		 * Should get placelist successfully
		 */
		@Test
		@DisplayName("Should get placelist successfully")
		void shouldGetPlacelistSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.get(TestConstants.ID, TestConstants.ID, PlacelistMode.WITH_PLACES, CommentMode.MAX_3))
					.thenReturn(retrievedPlacelistDTO);
			// When
			PlacelistDTO response = placelistEndpoint.getPlacelist(TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(TestConstants.ID, response.getId());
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
					() -> placelistEndpoint.getPlacelist(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Count owner placelists endpoint tests
	 */
	@Nested
	@DisplayName("Count owner placelists endpoint tests")
	class CountOwnerPlacelistsEndpointTests {

		/**
		 * Should return count DTO from use case
		 */
		@Test
		@DisplayName("Should return count DTO from use case")
		void shouldReturnCountDtoFromUseCase() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.countOwnerPlacelists(TestConstants.ID)).thenReturn(ownerPlacelistCountDTO);
			// When
			CountDTO response = placelistEndpoint.countOwnerPlacelists();
			// Then
			assertNotNull(response);
			assertEquals(3, response.getCount());
			verify(placelistUC).countOwnerPlacelists(TestConstants.ID);
		}
	}

	/**
	 * Add placelist tests
	 */
	@Nested
	@DisplayName("Add placelist tests")
	class AddPlacelistTests {

		/**
		 * Should add placelist successfully
		 */
		@Test
		@DisplayName("Should add placelist successfully")
		void shouldAddPlacelistSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.add(defaultPlacelistCreateDTO, TestConstants.ID)).thenReturn(addedPlacelistDTO);
			// When
			PlacelistDTO response = placelistEndpoint.addPlacelist(defaultPlacelistCreateDTO);
			// Then
			assertNotNull(response);
			assertEquals(addedPlacelistDTO.getId(), response.getId());
			assertEquals(addedPlacelistDTO.getTitle(), response.getTitle());
		}

		/**
		 * Should throw exception when placelist payload is invalid
		 */
		@Test
		@DisplayName("Should throw exception when placelist payload is invalid")
		void shouldThrowExceptionWhenPlacelistPayloadIsInvalid() {
			// Given
			when(placelistValidator.validateCreate(emptyPlacelistCreateDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.addPlacelist(emptyPlacelistCreateDTO));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should propagate max placelist limit exception
		 */
		@Test
		@DisplayName("Should propagate max placelist limit exception")
		void shouldPropagateMaxPlacelistLimitException() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.add(defaultPlacelistCreateDTO, TestConstants.ID))
					.thenThrow(new MaxPlacelistException("Max placelist limit reached"));
			// When & Then
			MaxPlacelistException mplx = assertThrows(MaxPlacelistException.class,
					() -> placelistEndpoint.addPlacelist(defaultPlacelistCreateDTO));
			assertNotNull(mplx.getMessage());
		}
	}

	/**
	 * Update placelist tests
	 */
	@Nested
	@DisplayName("Update placelist tests")
	class UpdatePlacelistTests {

		/**
		 * Should update placelist successfully
		 */
		@Test
		@DisplayName("Should update placelist successfully")
		void shouldUpdatePlacelistSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.update(updatedPlacelistUpdateDTO, TestConstants.ID)).thenReturn(updatedPlacelistDTO);
			// When
			PlacelistDTO response = placelistEndpoint.updatePlacelist(updatedPlacelistUpdateDTO);
			// Then
			assertNotNull(response);
			assertEquals(updatedPlacelistDTO.getId(), response.getId());
			assertEquals(updatedPlacelistDTO.getTitle(), response.getTitle());
		}

		/**
		 * Should throw exception when placelist payload is invalid
		 */
		@Test
		@DisplayName("Should throw exception when placelist payload is invalid")
		void shouldThrowExceptionWhenPlacelistPayloadIsInvalidOnUpdate() {
			// Given
			when(placelistValidator.validateUpdate(emptyPlacelistUpdateDTO)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.updatePlacelist(emptyPlacelistUpdateDTO));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Delete placelist tests
	 */
	@Nested
	@DisplayName("Delete placelist tests")
	class DeletePlacelistTests {

		/**
		 * Should delete placelist successfully
		 */
		@Test
		@DisplayName("Should delete placelist successfully")
		void shouldDeletePlacelistSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.delete(TestConstants.ID, TestConstants.ID)).thenReturn(deletedPlacelistDTO);
			// When
			PlacelistDTO response = placelistEndpoint.deletePlacelist(TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(TestConstants.ID, response.getId());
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
					() -> placelistEndpoint.deletePlacelist(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Placelist comments endpoint tests
	 */
	@Nested
	@DisplayName("Placelist comments endpoint tests")
	class PlacelistCommentEndpointTests {

		/**
		 * Should get all comments for placelist
		 */
		@Test
		@DisplayName("Should get all comments for placelist")
		void shouldGetAllCommentsForPlacelist() throws FunctionalException, TechnicalException {
			// Given
			List<CommentDTO> expectedComments = Arrays.asList(defaultCommentDTO, secondListedCommentDTO);
			when(placelistUC.getComments(TestConstants.ID, TestConstants.ID)).thenReturn(expectedComments);
			// When
			List<CommentDTO> response = placelistEndpoint.getComments(TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(expectedComments.size(), response.size());
		}

		/**
		 * Should throw exception when fetching comments with invalid placelist id
		 */
		@Test
		@DisplayName("Should throw exception when fetching comments with invalid placelist id")
		void shouldThrowExceptionWhenFetchingCommentsWithInvalidPlacelistId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.getComments(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should add comment to placelist
		 */
		@Test
		@DisplayName("Should add comment to placelist")
		void shouldAddCommentToPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.addComment(TestConstants.ID, defaultCommentCreateDTO, TestConstants.ID))
					.thenReturn(addedCommentDTO);
			// When
			CommentDTO response = placelistEndpoint.addComment(TestConstants.ID, defaultCommentCreateDTO);
			// Then
			assertNotNull(response);
			assertEquals(addedCommentDTO.getId(), response.getId());
			assertEquals(addedCommentDTO.getRating(), response.getRating());
			assertEquals(addedCommentDTO.getMessage(), response.getMessage());
		}

		/**
		 * Should throw exception when adding comment with invalid placelist id
		 */
		@Test
		@DisplayName("Should throw exception when adding comment with invalid placelist id")
		void shouldThrowExceptionWhenAddingCommentWithInvalidPlacelistId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.addComment(TestConstants.INVALID_ID, defaultCommentCreateDTO));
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
					() -> placelistEndpoint.addComment(TestConstants.ID, emptyCommentCreateDTO));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should delete placelist comment successfully
		 */
		@Test
		@DisplayName("Should delete placelist comment successfully")
		void shouldDeletePlacelistCommentSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.deleteComment(TestConstants.ID, commentToDeleteDTO.getId(), TestConstants.ID))
					.thenReturn(deletedCommentDTO);
			// When
			CommentDTO response = placelistEndpoint.deleteComment(TestConstants.ID, commentToDeleteDTO);
			// Then
			assertNotNull(response);
			assertEquals(deletedCommentDTO.getId(), response.getId());
		}

		/**
		 * Should throw exception when deleting comment with invalid placelist id
		 */
		@Test
		@DisplayName("Should throw exception when deleting comment with invalid placelist id")
		void shouldThrowExceptionWhenDeletingCommentWithInvalidPlacelistId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.deleteComment(TestConstants.INVALID_ID, commentToDeleteDTO));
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
					() -> placelistEndpoint.deleteComment(TestConstants.ID, emptyCommentDeleteDTO));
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
		 * Should return comment count for placelist
		 */
		@Test
		@DisplayName("Should return comment count for placelist")
		void shouldReturnCommentCountForPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.countOwnerComment(TestConstants.ID, TestConstants.ID)).thenReturn(ownerCommentCountDTO);
			// When
			CountDTO response = placelistEndpoint.countOwnerComment(TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(1, response.getCount());
			verify(placelistUC).countOwnerComment(TestConstants.ID, TestConstants.ID);
		}

		/**
		 * Should throw exception when placelist id invalid for comment count
		 */
		@Test
		@DisplayName("Should throw exception when placelist id invalid for comment count")
		void shouldThrowExceptionWhenPlacelistIdInvalidForCommentCount() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.countOwnerComment(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Placelist places endpoint tests
	 */
	@Nested
	@DisplayName("Placelist places endpoint tests")
	class PlacelistPlaceManagementEndpointTests {

		/**
		 * Should return place count for placelist
		 */
		@Test
		@DisplayName("Should return place count for placelist")
		void shouldReturnPlaceCountForPlacelist() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.countPlacesInPlacelist(TestConstants.ID, TestConstants.ID)).thenReturn(placeCountDTO);
			// When
			CountDTO response = placelistEndpoint.countPlacesInPlacelist(TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(6, response.getCount());
			verify(placelistUC).countPlacesInPlacelist(TestConstants.ID, TestConstants.ID);
		}

		/**
		 * Should throw exception when placelist id invalid for place count
		 */
		@Test
		@DisplayName("Should throw exception when placelist id invalid for place count")
		void shouldThrowExceptionWhenPlacelistIdInvalidForPlaceCount() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.countPlacesInPlacelist(TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should add place to placelist successfully
		 */
		@Test
		@DisplayName("Should add place to placelist successfully")
		void shouldAddPlaceToPlacelistSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.addPlace(TestConstants.ID, TestConstants.ID, TestConstants.ID)).thenReturn(addedPlaceDTO);
			// When
			PlaceDTO response = placelistEndpoint.addPlaceToPlacelist(TestConstants.ID, TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(TestConstants.ID, response.getId());
		}

		/**
		 * Should throw exception when place is already associated with placelist
		 */
		@Test
		@DisplayName("Should throw exception when place is already associated with placelist")
		void shouldThrowExceptionWhenPlaceIsAlreadyAssociatedWithPlacelist()
				throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.addPlace(TestConstants.ID, TestConstants.ID, TestConstants.ID))
					.thenThrow(new AlreadyAssociatedException("Place is already in the placelist"));
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.addPlaceToPlacelist(TestConstants.ID, TestConstants.ID));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should propagate max places by placelist exception
		 */
		@Test
		@DisplayName("Should propagate max places by placelist exception")
		void shouldPropagateMaxPlacesByPlacelistException() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.addPlace(TestConstants.ID, TestConstants.ID, TestConstants.ID))
					.thenThrow(new MaxPlaceByPlacelistException("Placelist reached max places"));
			// When & Then
			MaxPlaceByPlacelistException mpbpex = assertThrows(MaxPlaceByPlacelistException.class,
					() -> placelistEndpoint.addPlaceToPlacelist(TestConstants.ID, TestConstants.ID));
			assertNotNull(mpbpex.getMessage());
		}

		/**
		 * Should throw exception when adding place with invalid placelist id
		 */
		@Test
		@DisplayName("Should throw exception when adding place with invalid placelist id")
		void shouldThrowExceptionWhenAddingPlaceWithInvalidPlacelistId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.addPlaceToPlacelist(TestConstants.INVALID_ID, TestConstants.ID));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should throw exception when adding place with invalid place id
		 */
		@Test
		@DisplayName("Should throw exception when adding place with invalid place id")
		void shouldThrowExceptionWhenAddingPlaceWithInvalidPlaceId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.addPlaceToPlacelist(TestConstants.ID, TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should remove place from placelist successfully
		 */
		@Test
		@DisplayName("Should remove place from placelist successfully")
		void shouldRemovePlaceFromPlacelistSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.removePlace(TestConstants.ID, TestConstants.ID, TestConstants.ID))
					.thenReturn(removedPlaceDTO);
			// When
			PlaceDTO response = placelistEndpoint.removePlaceFromPlacelist(TestConstants.ID, TestConstants.ID);
			// Then
			assertNotNull(response);
			assertEquals(TestConstants.ID, response.getId());
		}

		/**
		 * Should throw exception when removing place not associated with placelist
		 */
		@Test
		@DisplayName("Should throw exception when removing place not associated with placelist")
		void shouldThrowExceptionWhenRemovingPlaceNotAssociatedWithPlacelist()
				throws FunctionalException, TechnicalException {
			// Given
			when(placelistUC.removePlace(TestConstants.ID, TestConstants.ID, TestConstants.ID))
					.thenThrow(new NotAssociatedException("Place is not in the placelist"));
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.removePlaceFromPlacelist(TestConstants.ID, TestConstants.ID));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should throw exception when removing place with invalid placelist id
		 */
		@Test
		@DisplayName("Should throw exception when removing place with invalid placelist id")
		void shouldThrowExceptionWhenRemovingPlaceWithInvalidPlacelistId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.removePlaceFromPlacelist(TestConstants.INVALID_ID, TestConstants.ID));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should throw exception when removing place with invalid place id
		 */
		@Test
		@DisplayName("Should throw exception when removing place with invalid place id")
		void shouldThrowExceptionWhenRemovingPlaceWithInvalidPlaceId() {
			// Given
			when(paramValidator.validateID(TestConstants.INVALID_ID)).thenReturn(invalidCollector());
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> placelistEndpoint.removePlaceFromPlacelist(TestConstants.ID, TestConstants.INVALID_ID));
			assertNotNull(fex.getMessage());
		}
	}
}
