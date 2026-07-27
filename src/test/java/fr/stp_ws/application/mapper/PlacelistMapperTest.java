package fr.stp_ws.application.mapper;

import static fr.stp_ws.fixtures.TestConstants.CATEGORY;
import static fr.stp_ws.fixtures.TestConstants.DESCRIPTION;
import static fr.stp_ws.fixtures.TestConstants.DATE;
import static fr.stp_ws.fixtures.TestConstants.ID;
import static fr.stp_ws.fixtures.TestConstants.TYPE;
import static fr.stp_ws.fixtures.TestConstants.RATING;
import static fr.stp_ws.fixtures.TestConstants.TITLE;
import static fr.stp_ws.fixtures.TestConstants.TOTAL_COMMENTS;
import static fr.stp_ws.fixtures.TestConstants.TOTAL_PLACES;
import static fr.stp_ws.fixtures.TestConstants.NAME;
import static fr.stp_ws.fixtures.TestConstants.UNKNOWN_USER;
import static fr.stp_ws.fixtures.TestConstants.VISIBILITY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.stp_ws.application.service.PlacelistEnrichmentService;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.model.PlacelistTourist;
import fr.stp_ws.data.model.PlacelistUser;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlacelistDTO;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PlacelistMode;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.PlacelistDTOPreset;
import fr.stp_ws.fixtures.preset.PlacelistPreset;
import fr.stp_ws.fixtures.preset.UserPreset;

/**
 * Placelist mapper tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class PlacelistMapperTest {

	@InjectMocks
	private PlacelistMapper placelistMapper;
	@Mock
	private User mockUser;
	@Mock
	private PlacelistEnrichmentService mockPlacelistEnrichmentService;
	@Mock
	private Placelist mockPlacelist;

	private User testUser;
	private PlacelistUser testPlacelist;
	private PlacelistCreateDTO testPlacelistCreateDTO;
	private PlacelistUpdateDTO testPlacelistUpdateDTO;

	/**
	 * Constructor
	 */
	public PlacelistMapperTest() {
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testPlacelist = (PlacelistUser) TestFixtures.getPlacelist(PlacelistPreset.FULL, testUser);
		testPlacelistCreateDTO = TestFixtures.getPlacelistCreateDTO(PlacelistDTOPreset.DEFAULT);
		testPlacelistUpdateDTO = TestFixtures.getPlacelistUpdateDTO(PlacelistDTOPreset.DEFAULT, ID);
	}

	/**
	 * Map placelist entity to full DTO tests
	 */
	@Nested
	@DisplayName("Map placelist entity to full DTO tests")
	class ToFullDTOTests {

		/**
		 * Should map a valid placelist with enrichment to DTO
		 */
		@Test
		@DisplayName("Should map a valid placelist with enrichment to DTO")
		void shouldMapValidPlacelistsWithEnrichmentToDTO() {
			// Given
			doNothing().when(mockPlacelistEnrichmentService).enrichWithComments(any(Placelist.class),
					any(PlacelistDTO.class), eq(CommentMode.MAX_3));
			doNothing().when(mockPlacelistEnrichmentService).enrichWithPlaces(any(Placelist.class),
					any(PlacelistDTO.class), eq(PlacelistMode.WITH_PLACES));
			// When
			PlacelistDTO placelistDTO = placelistMapper.toFullDTO(testPlacelist, PlacelistMode.WITH_PLACES,
					CommentMode.MAX_3);
			// Then
			assertNotNull(placelistDTO);
			assertEquals(ID, placelistDTO.getId());
			assertEquals(NAME, placelistDTO.getOwner());
			assertEquals(VISIBILITY, placelistDTO.getVisibility());
			assertEquals(CATEGORY, placelistDTO.getCategory());
			assertEquals(TYPE, placelistDTO.getType());
			assertEquals(TOTAL_COMMENTS, placelistDTO.getTotalComments());
			assertEquals(RATING, placelistDTO.getRating());
			assertEquals(TOTAL_PLACES, placelistDTO.getTotalPlaces());
			assertEquals(TITLE, placelistDTO.getTitle());
			assertEquals(DESCRIPTION, placelistDTO.getDescription());
			assertEquals(DATE, placelistDTO.getCreationDate());
			assertEquals(DATE, placelistDTO.getLastUpdate());
			verify(mockPlacelistEnrichmentService).enrichWithComments(eq(testPlacelist), any(PlacelistDTO.class),
					eq(CommentMode.MAX_3));
			verify(mockPlacelistEnrichmentService).enrichWithPlaces(eq(testPlacelist), any(PlacelistDTO.class),
					eq(PlacelistMode.WITH_PLACES));
		}

		/**
		 * Should return null for a null placelist
		 */
		@Test
		@DisplayName("Should return null for a null placelist")
		void shouldReturnNullForNullPlacelist() {
			// When
			PlacelistDTO placelistDTO = placelistMapper.toFullDTO(null, PlacelistMode.WITH_PLACES, CommentMode.MAX_3);
			// Then
			assertNull(placelistDTO);
		}

		/**
		 * Should handle lazy initialization for owner
		 */
		@Test
		@DisplayName("Should handle lazy initialization for owner")
		void shouldHandleLazyInitializationForOwner() {
			// Given
			when(mockPlacelist.getOwner()).thenThrow(LazyInitializationException.class);
			// When
			PlacelistDTO placelistDTO = placelistMapper.toFullDTO(mockPlacelist, PlacelistMode.WITH_PLACES,
					CommentMode.MAX_3);
			// Then
			assertNotNull(placelistDTO);
			assertEquals(UNKNOWN_USER, placelistDTO.getOwner());
			assertEquals(CATEGORY, placelistDTO.getCategory());
		}

		/**
		 * Should handle lazy initialization for comments
		 */
		@Test
		@DisplayName("Should handle lazy initialization for comments")
		void shouldHandleLazyInitializationForComments() {
			// When
			PlacelistDTO placelistDTO = placelistMapper.toFullDTO(mockPlacelist, PlacelistMode.WITH_PLACES,
					CommentMode.MAX_3);
			// Then
			assertNotNull(placelistDTO);
			assertNull(placelistDTO.getComments());
		}

		/**
		 * Should handle lazy initialization for places
		 */
		@Test
		@DisplayName("Should handle lazy initialization for places")
		void shouldHandleLazyInitializationForPlaces() {
			// When
			PlacelistDTO placelistDTO = placelistMapper.toFullDTO(mockPlacelist, PlacelistMode.WITH_PLACES,
					CommentMode.MAX_3);
			// Then
			assertNotNull(placelistDTO);
			assertNull(placelistDTO.getPlaces());
		}
	}

	/**
	 * Map placelist entity to basic DTO tests
	 */
	@Nested
	@DisplayName("Map placelist entity to basic DTO tests")
	class ToBasicDTOTests {

		/**
		 * Should map a valid placelist to DTO
		 */
		@Test
		@DisplayName("Should map a valid placelist to DTO")
		void shouldMapValidPlacelistToDTO() {
			// When
			PlacelistDTO placelistDTO = placelistMapper.toBasicDTO(testPlacelist);
			// Then
			assertNotNull(placelistDTO);
			assertEquals(ID, placelistDTO.getId());
			assertEquals(NAME, placelistDTO.getOwner());
			assertEquals(VISIBILITY, placelistDTO.getVisibility());
			assertEquals(CATEGORY, placelistDTO.getCategory());
			assertEquals(TYPE, placelistDTO.getType());
			assertEquals(TOTAL_COMMENTS, placelistDTO.getTotalComments());
			assertEquals(RATING, placelistDTO.getRating());
			assertEquals(TOTAL_PLACES, placelistDTO.getTotalPlaces());
			assertEquals(TITLE, placelistDTO.getTitle());
			assertEquals(DESCRIPTION, placelistDTO.getDescription());
			assertEquals(DATE, placelistDTO.getCreationDate());
			assertEquals(DATE, placelistDTO.getLastUpdate());
			assertTrue(placelistDTO.getComments().isEmpty());
			assertTrue(placelistDTO.getPlaces().isEmpty());
		}

		/**
		 * Should return null for a null placelist
		 */
		@Test
		@DisplayName("Should return null for a null placelist")
		void shouldReturnNullForNullPlacelist() {
			// When
			PlacelistDTO placelistDTO = placelistMapper.toBasicDTO(null);
			// Then
			assertNull(placelistDTO);
		}

		/**
		 * Should handle lazy initialization for owner
		 */
		@Test
		@DisplayName("Should handle lazy initialization for owner")
		void shouldHandleLazyInitializationForOwner() {
			// Given
			when(mockPlacelist.getOwner()).thenThrow(LazyInitializationException.class);
			// When
			PlacelistDTO placelistDTO = placelistMapper.toBasicDTO(mockPlacelist);
			// Then
			assertNotNull(placelistDTO);
			assertEquals(UNKNOWN_USER, placelistDTO.getOwner());
			assertEquals(CATEGORY, placelistDTO.getCategory());
		}

		/**
		 * Should handle lazy initialization for comments
		 */
		@Test
		@DisplayName("Should handle lazy initialization for comments")
		void shouldHandleLazyInitializationForComments() {
			// When
			PlacelistDTO placelistDTO = placelistMapper.toBasicDTO(mockPlacelist);
			// Then
			assertNotNull(placelistDTO);
			assertTrue(placelistDTO.getComments().isEmpty());
		}

		/**
		 * Should handle lazy initialization for places
		 */
		@Test
		@DisplayName("Should handle lazy initialization for places")
		void shouldHandleLazyInitializationForPlaces() {
			// When
			PlacelistDTO placelistDTO = placelistMapper.toBasicDTO(mockPlacelist);
			// Then
			assertNotNull(placelistDTO);
			assertTrue(placelistDTO.getPlaces().isEmpty());
		}
	}

	/**
	 * Map placelist entities to full DTOs tests
	 */
	@Nested
	@DisplayName("Map placelist entities to full DTOs tests")
	class ToFullDTOsTests {

		/**
		 * Should map a list of valid placelists with enrichment to DTOs
		 */
		@Test
		@DisplayName("Should map a list of valid placelists with enrichment to DTOs")
		void shouldMapListValidPlacelistsWithEnrichmentToDTOs() {
			// Given
			List<Placelist> placelists = List.of(testPlacelist);
			doNothing().when(mockPlacelistEnrichmentService).enrichWithComments(any(Placelist.class),
					any(PlacelistDTO.class), eq(CommentMode.MAX_3));
			doNothing().when(mockPlacelistEnrichmentService).enrichWithPlaces(any(Placelist.class),
					any(PlacelistDTO.class), eq(PlacelistMode.WITH_PLACES));
			// When
			List<PlacelistDTO> placelistDTOs = placelistMapper.toFullDTOs(placelists, PlacelistMode.WITH_PLACES,
					CommentMode.MAX_3);
			// Then
			assertNotNull(placelistDTOs);
			assertEquals(1, placelistDTOs.size());
			PlacelistDTO placelistDTO = placelistDTOs.get(0);
			assertEquals(ID, placelistDTO.getId());
			assertEquals(NAME, placelistDTO.getOwner());
			assertEquals(VISIBILITY, placelistDTO.getVisibility());
			assertEquals(CATEGORY, placelistDTO.getCategory());
			assertEquals(TYPE, placelistDTO.getType());
			assertEquals(TOTAL_COMMENTS, placelistDTO.getTotalComments());
			assertEquals(RATING, placelistDTO.getRating());
			assertEquals(TOTAL_PLACES, placelistDTO.getTotalPlaces());
			assertEquals(TITLE, placelistDTO.getTitle());
			assertEquals(DESCRIPTION, placelistDTO.getDescription());
			assertEquals(DATE, placelistDTO.getCreationDate());
			assertEquals(DATE, placelistDTO.getLastUpdate());
			verify(mockPlacelistEnrichmentService).enrichWithComments(eq(testPlacelist), any(PlacelistDTO.class),
					eq(CommentMode.MAX_3));
			verify(mockPlacelistEnrichmentService).enrichWithPlaces(eq(testPlacelist), any(PlacelistDTO.class),
					eq(PlacelistMode.WITH_PLACES));
		}

		/**
		 * Should return an empty list for a null list
		 */
		@Test
		@DisplayName("Should return an empty list for a null list")
		void shouldReturnEmptyListForNullList() {
			// When
			List<PlacelistDTO> placelistDTOs = placelistMapper.toFullDTOs(null, PlacelistMode.WITH_PLACES,
					CommentMode.MAX_3);
			// Then
			assertNotNull(placelistDTOs);
			assertTrue(placelistDTOs.isEmpty());
		}

		/**
		 * Should return an empty list for an empty list
		 */
		@Test
		@DisplayName("Should return an empty list for an empty list")
		void shouldReturnEmptyListForEmptyList() {
			// When
			List<PlacelistDTO> placelistDTOs = placelistMapper.toFullDTOs(new ArrayList<>(), PlacelistMode.WITH_PLACES,
					CommentMode.MAX_3);
			// Then
			assertNotNull(placelistDTOs);
			assertTrue(placelistDTOs.isEmpty());
		}
	}

	/**
	 * Map placelist entities to basic DTOs tests
	 */
	@Nested
	@DisplayName("Map placelist entities to basic DTOs tests")
	class ToBasicDTOsTests {

		/**
		 * Should map a list of valid placelists to DTOs
		 */
		@Test
		@DisplayName("Should map a list of valid placelists to DTOs")
		void shouldMapListValidPlacelistsToDTOs() {
			// Given
			List<Placelist> placelists = List.of(testPlacelist);
			// When
			List<PlacelistDTO> placelistDTOs = placelistMapper.toBasicDTOs(placelists);
			// Then
			assertNotNull(placelistDTOs);
			assertEquals(1, placelistDTOs.size());
			PlacelistDTO placelistDTO = placelistDTOs.get(0);
			assertEquals(ID, placelistDTO.getId());
			assertEquals(NAME, placelistDTO.getOwner());
			assertEquals(VISIBILITY, placelistDTO.getVisibility());
			assertEquals(CATEGORY, placelistDTO.getCategory());
			assertEquals(TYPE, placelistDTO.getType());
			assertEquals(TOTAL_COMMENTS, placelistDTO.getTotalComments());
			assertEquals(RATING, placelistDTO.getRating());
			assertEquals(TOTAL_PLACES, placelistDTO.getTotalPlaces());
			assertEquals(TITLE, placelistDTO.getTitle());
			assertEquals(DESCRIPTION, placelistDTO.getDescription());
			assertEquals(DATE, placelistDTO.getCreationDate());
			assertEquals(DATE, placelistDTO.getLastUpdate());
			assertTrue(placelistDTO.getPlaces().isEmpty());
			assertTrue(placelistDTO.getComments().isEmpty());
		}

		/**
		 * Should return an empty list for a null list
		 */
		@Test
		@DisplayName("Should return an empty list for a null list")
		void shouldReturnEmptyListForNullList() {
			// When
			List<PlacelistDTO> placelistDTOs = placelistMapper.toBasicDTOs(null);
			// Then
			assertNotNull(placelistDTOs);
			assertTrue(placelistDTOs.isEmpty());
		}

		/**
		 * Should return an empty list for an empty list
		 */
		@Test
		@DisplayName("Should return an empty list for an empty list")
		void shouldReturnEmptyListForEmptyList() {
			// When
			List<PlacelistDTO> placelistDTOs = placelistMapper.toBasicDTOs(new ArrayList<>());
			// Then
			assertNotNull(placelistDTOs);
			assertTrue(placelistDTOs.isEmpty());
		}
	}

	/**
	 * Map placelist DTO to entity tests
	 */
	@Nested
	@DisplayName("Map placelist DTO to entity tests")
	class ToEntityTests {

		/**
		 * Should map to PlacelistUser for a standard user
		 */
		@Test
		@DisplayName("Should map to PlacelistUser for a standard user")
		void shouldMapToPlacelistUserForNormalUser() {
			// Given
			when(mockUser.getTourist()).thenReturn(false);
			// When
			Placelist placelist = placelistMapper.toEntity(testPlacelistCreateDTO, mockUser);
			// Then
			assertNotNull(placelist);
			assertTrue(placelist instanceof PlacelistUser);
			assertNull(placelist.getId());
			assertEquals(mockUser, placelist.getOwner());
			assertEquals(VISIBILITY, placelist.getVisibility());
			assertEquals(TYPE, placelist.getType());
			assertEquals(0, placelist.getTotalComments());
			assertEquals(0.0f, placelist.getRating());
			assertEquals(0, placelist.getTotalPlaces());
			assertEquals(TITLE, placelist.getTitle());
			assertEquals(DESCRIPTION, placelist.getDescription());
			assertNotNull(placelist.getCreationDate());
			assertNotNull(placelist.getLastUpdate());
			assertTrue(placelist.getComments().isEmpty());
			assertTrue(placelist.getPlaces().isEmpty());
		}

		/**
		 * Should map to PlacelistTourist for a tourist office
		 */
		@Test
		@DisplayName("Should map to PlacelistTourist for a tourist office")
		void shouldMapToPlacelistTouristForTouristOffice() {
			// Given
			when(mockUser.getTourist()).thenReturn(true);
			// When
			Placelist placelist = placelistMapper.toEntity(testPlacelistCreateDTO, mockUser);
			// Then
			assertNotNull(placelist);
			assertTrue(placelist instanceof PlacelistTourist);
			assertNull(placelist.getId());
			assertEquals(mockUser, placelist.getOwner());
			assertEquals(VISIBILITY, placelist.getVisibility());
			assertEquals(TYPE, placelist.getType());
			assertEquals(0, placelist.getTotalComments());
			assertEquals(0.0f, placelist.getRating());
			assertEquals(0, placelist.getTotalPlaces());
			assertEquals(TITLE, placelist.getTitle());
			assertEquals(DESCRIPTION, placelist.getDescription());
			assertNotNull(placelist.getCreationDate());
			assertNotNull(placelist.getLastUpdate());
			assertTrue(placelist.getComments().isEmpty());
			assertTrue(placelist.getPlaces().isEmpty());
		}

		/**
		 * Should return null for a null DTO
		 */
		@Test
		@DisplayName("Should return null for a null DTO")
		void shouldReturnNullForNullDTO() {
			// When
			Placelist placelist = placelistMapper.toEntity(null, mockUser);
			// Then
			assertNull(placelist);
		}

		/**
		 * Should create a placelist without an ID
		 */
		@Test
		@DisplayName("Should create a placelist without an ID")
		void shouldCreatePlacelistWithoutID() {
			// When
			Placelist placelist = placelistMapper.toEntity(testPlacelistCreateDTO, mockUser);
			// Then
			assertNotNull(placelist);
			assertNull(placelist.getId());
			assertTrue(placelist.getCreationDate().after(DATE));
		}

		/**
		 * Should apply update fields
		 */
		@Test
		@DisplayName("Should apply update fields")
		void shouldApplyUpdateFields() {
			// When
			Placelist placelist = placelistMapper.applyUpdate(testPlacelistUpdateDTO, testPlacelist);
			// Then
			assertNotNull(placelist);
			assertEquals(ID, placelist.getId());
			assertEquals(VISIBILITY, placelist.getVisibility());
			assertEquals(TYPE, placelist.getType());
			assertEquals(TITLE, placelist.getTitle());
			assertEquals(DESCRIPTION, placelist.getDescription());
		}

		/**
		 * Should update last update timestamp
		 */
		@Test
		@DisplayName("Should update last update timestamp")
		void shouldUpdateLastUpdateTimestamp() {
			// When
			Placelist placelist = placelistMapper.applyUpdate(testPlacelistUpdateDTO, testPlacelist);
			// Then
			assertNotNull(placelist);
			assertTrue(placelist.getLastUpdate().after(DATE));
		}
	}
}
