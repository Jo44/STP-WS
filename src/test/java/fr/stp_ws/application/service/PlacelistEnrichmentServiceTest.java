package fr.stp_ws.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

import java.util.List;

import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.stp_ws.application.mapper.CommentMapper;
import fr.stp_ws.application.mapper.PlaceMapper;
import fr.stp_ws.data.model.CommentPlacelist;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlacelistDTO;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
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
 * Placelist enrichment service tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class PlacelistEnrichmentServiceTest {

	@InjectMocks
	private PlacelistEnrichmentService placelistEnrichmentService;
	@Mock
	private CommentMapper mockCommentMapper;
	@Mock
	private PlaceMapper mockPlaceMapper;
	@Mock
	private Placelist mockPlacelist;

	private User testUser;
	private Placelist testHostPlacelist;
	private List<CommentPlacelist> test5Comments;
	private List<CommentPlacelist> test2Comments;
	private List<Place> testPlaces;
	private CommentDTO testCommentDTO;
	private PlaceDTO testPlaceDTO;
	private PlacelistDTO testPlacelistDTO;

	/**
	 * Constructor
	 */
	public PlacelistEnrichmentServiceTest() {
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testHostPlacelist = TestFixtures.getPlacelist(PlacelistPreset.DEFAULT, testUser);
		test5Comments = TestFixtures.getPlacelistComments(CommentPreset.PLACELIST, testUser, testHostPlacelist, 5);
		test2Comments = TestFixtures.getPlacelistComments(CommentPreset.PLACELIST, testUser, testHostPlacelist, 2);
		testPlaces = TestFixtures.getPlaces(PlacePreset.DEFAULT, testUser, 5);
		testCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT);
		testPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.FULL);
		testPlacelistDTO = TestFixtures.getPlacelistDTO(PlacelistDTOPreset.EMPTY);
	}

	/**
	 * Enrich placelist with comments tests
	 */
	@Nested
	@DisplayName("Enrich placelist with comments tests")
	class EnrichPlacelistWithCommentsTests {

		/**
		 * Should enrich with comments
		 */
		@Test
		@DisplayName("Should enrich with comments")
		void shouldEnrichWithComments() {
			// Given
			when(mockPlacelist.getComments()).thenReturn(test5Comments);
			when(mockCommentMapper.toDTO(any(CommentPlacelist.class))).thenReturn(testCommentDTO);
			// When
			placelistEnrichmentService.enrichWithComments(mockPlacelist, testPlacelistDTO, CommentMode.MAX_3);
			// Then
			assertNotNull(testPlacelistDTO.getComments());
			assertEquals(3, testPlacelistDTO.getComments().size());
			CommentDTO commentDTO = testPlacelistDTO.getComments().get(0);
			assertEquals(TestConstants.ID, commentDTO.getId());
			assertEquals(TestConstants.NAME, commentDTO.getOwner());
			assertEquals(TestConstants.RATING, commentDTO.getRating());
			assertEquals(TestConstants.MESSAGE, commentDTO.getMessage());
			assertEquals(TestConstants.DATE, commentDTO.getCreationDate());
		}

		/**
		 * Should not enrich with comments
		 */
		@Test
		@DisplayName("Should not enrich with comments")
		void shouldNotEnrichWithComments() {
			// When
			placelistEnrichmentService.enrichWithComments(mockPlacelist, testPlacelistDTO, CommentMode.NONE);
			// Then
			assertNotNull(testPlacelistDTO.getComments());
			assertTrue(testPlacelistDTO.getComments().isEmpty());
		}

		/**
		 * Should handle lazy initialization for comments
		 */
		@Test
		@DisplayName("Should handle lazy initialization for comments")
		void shouldHandleLazyInitializationForComments() {
			// Given
			when(mockPlacelist.getComments()).thenThrow(LazyInitializationException.class);
			// When
			placelistEnrichmentService.enrichWithComments(mockPlacelist, testPlacelistDTO, CommentMode.MAX_3);
			// Then
			assertNotNull(testPlacelistDTO.getComments());
			assertTrue(testPlacelistDTO.getComments().isEmpty());
		}
	}

	/**
	 * Enrich placelist with places tests
	 */
	@Nested
	@DisplayName("Enrich placelist with places tests")
	class EnrichPlacelistWithPlacesTests {

		/**
		 * Should enrich with places
		 */
		@Test
		@DisplayName("Should enrich with places")
		void shouldEnrichWithPlaces() {
			// Given
			when(mockPlacelist.getPlaces()).thenReturn(testPlaces);
			when(mockPlaceMapper.toBasicDTOs(anyList())).thenAnswer(invocation -> {
				List<Place> places = invocation.getArgument(0);
				return places.stream().map(place -> testPlaceDTO).toList();
			});
			// When
			placelistEnrichmentService.enrichWithPlaces(mockPlacelist, testPlacelistDTO, PlacelistMode.WITH_PLACES);
			// Then
			assertNotNull(testPlacelistDTO.getPlaces());
			assertEquals(testPlaces.size(), testPlacelistDTO.getPlaces().size());
			PlaceDTO placeDTO = testPlacelistDTO.getPlaces().get(0);
			assertEquals(TestConstants.ID, placeDTO.getId());
			assertEquals(TestConstants.LATITUDE, placeDTO.getLatitude());
			assertEquals(TestConstants.LONGITUDE, placeDTO.getLongitude());
			assertEquals(TestConstants.NAME, placeDTO.getOwner());
			assertEquals(TestConstants.VISIBILITY, placeDTO.getVisibility());
			assertEquals(TestConstants.CATEGORY, placeDTO.getCategory());
			assertEquals(TestConstants.TYPE, placeDTO.getType());
			assertEquals(TestConstants.TOTAL_COMMENTS, placeDTO.getTotalComments());
			assertEquals(TestConstants.RATING, placeDTO.getRating());
			assertEquals(TestConstants.TOTAL_PHOTOS, placeDTO.getTotalPhotos());
		}

		/**
		 * Should not enrich with places
		 */
		@Test
		@DisplayName("Should not enrich with places")
		void shouldNotEnrichWithPlaces() {
			// When
			placelistEnrichmentService.enrichWithPlaces(mockPlacelist, testPlacelistDTO, PlacelistMode.WITHOUT_PLACES);
			// Then
			assertNotNull(testPlacelistDTO.getPlaces());
			assertTrue(testPlacelistDTO.getPlaces().isEmpty());
		}

		/**
		 * Should handle lazy initialization for places
		 */
		@Test
		@DisplayName("Should handle lazy initialization for places")
		void shouldHandleLazyInitializationForPlaces() {
			// Given
			when(mockPlacelist.getPlaces()).thenThrow(LazyInitializationException.class);
			// When
			placelistEnrichmentService.enrichWithPlaces(mockPlacelist, testPlacelistDTO, PlacelistMode.WITH_PLACES);
			// Then
			assertNotNull(testPlacelistDTO.getPlaces());
			assertTrue(testPlacelistDTO.getPlaces().isEmpty());
		}
	}

	/**
	 * Get top comments tests
	 */
	@Nested
	@DisplayName("Get top comments tests")
	class GetTopCommentsTests {

		/**
		 * Should return the 3 most recent comments
		 */
		@Test
		@DisplayName("Should return the 3 most recent comments")
		void shouldReturnThe3MostRecentComments() {
			// Given
			when(mockCommentMapper.toDTO(any(CommentPlacelist.class)))
					.thenAnswer(invocation -> TestFixtures.toCommentDTO(invocation.getArgument(0)));
			// When
			List<CommentDTO> commentDTOs = placelistEnrichmentService.getTopComments(test5Comments, 3);
			// Then
			assertNotNull(commentDTOs);
			assertEquals(3, commentDTOs.size());
			// Verify comments are sorted by descending creation date
			for (int i = 0; i < commentDTOs.size() - 1; i++) {
				assertTrue(commentDTOs.get(i).getCreationDate().after(commentDTOs.get(i + 1).getCreationDate()));
			}
		}

		/**
		 * Should return all comments when count below the limit
		 */
		@Test
		@DisplayName("Should return all comments when count below the limit")
		void shouldReturnAllCommentsWhenCountBelowTheLimit() {
			// Given
			when(mockCommentMapper.toDTO(any(CommentPlacelist.class))).thenReturn(testCommentDTO);
			// When
			List<CommentDTO> commentDTOs = placelistEnrichmentService.getTopComments(test2Comments, 3);
			// Then
			assertNotNull(commentDTOs);
			assertEquals(2, commentDTOs.size());
		}

		/**
		 * Should return an empty list for a null list
		 */
		@Test
		@DisplayName("Should return an empty list for a null list")
		void shouldReturnAnEmptyListForANullList() {
			// When
			List<CommentDTO> commentDTOs = placelistEnrichmentService.getTopComments(null, 3);
			// Then
			assertNotNull(commentDTOs);
			assertTrue(commentDTOs.isEmpty());
		}
	}
}
