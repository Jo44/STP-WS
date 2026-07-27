package fr.stp_ws.application.mapper;

import static fr.stp_ws.fixtures.TestConstants.DESCRIPTION;
import static fr.stp_ws.fixtures.TestConstants.DATE;
import static fr.stp_ws.fixtures.TestConstants.ID;
import static fr.stp_ws.fixtures.TestConstants.LATITUDE;
import static fr.stp_ws.fixtures.TestConstants.LONGITUDE;
import static fr.stp_ws.fixtures.TestConstants.OPENING_HOURS;
import static fr.stp_ws.fixtures.TestConstants.CATEGORY;
import static fr.stp_ws.fixtures.TestConstants.TYPE;
import static fr.stp_ws.fixtures.TestConstants.RATING;
import static fr.stp_ws.fixtures.TestConstants.TITLE;
import static fr.stp_ws.fixtures.TestConstants.TOTAL_COMMENTS;
import static fr.stp_ws.fixtures.TestConstants.TOTAL_PHOTOS;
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

import fr.stp_ws.application.service.PlaceEnrichmentService;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.PlaceTourist;
import fr.stp_ws.data.model.PlaceUser;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.resource.request.PlaceCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlaceUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PhotoMode;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.PlaceDTOPreset;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.UserPreset;

/**
 * Place mapper tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class PlaceMapperTest {

	@InjectMocks
	private PlaceMapper placeMapper;
	@Mock
	private User mockUser;
	@Mock
	private PlaceEnrichmentService mockPlaceEnrichmentService;
	@Mock
	private PlaceUser mockPlace;

	private User testUser;
	private PlaceUser testPlace;
	private PlaceCreateDTO testPlaceCreateDTO;
	private PlaceUpdateDTO testPlaceUpdateDTO;

	/**
	 * Constructor
	 */
	public PlaceMapperTest() {
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testPlace = (PlaceUser) TestFixtures.getPlace(PlacePreset.FULL, testUser);
		testPlaceCreateDTO = TestFixtures.getPlaceCreateDTO(PlaceDTOPreset.DEFAULT);
		testPlaceUpdateDTO = TestFixtures.getPlaceUpdateDTO(PlaceDTOPreset.DEFAULT, ID);
	}

	/**
	 * Map place entity to full DTO tests
	 */
	@Nested
	@DisplayName("Map place entity to full DTO tests")
	class ToFullDTOTests {

		/**
		 * Should map a valid place with enrichment to DTO
		 */
		@Test
		@DisplayName("Should map a valid place with enrichment to DTO")
		void shouldMapValidPlaceWithEnrichmentToDTO() {
			// Given
			doNothing().when(mockPlaceEnrichmentService).enrichWithComments(any(Place.class), any(PlaceDTO.class),
					eq(CommentMode.MAX_3));
			doNothing().when(mockPlaceEnrichmentService).enrichWithPhotos(any(Place.class), any(PlaceDTO.class),
					eq(PhotoMode.MAX_3));
			// When
			PlaceDTO placeDTO = placeMapper.toFullDTO(testPlace, CommentMode.MAX_3, PhotoMode.MAX_3);
			// Then
			assertNotNull(placeDTO);
			assertEquals(ID, placeDTO.getId());
			assertEquals(LATITUDE, placeDTO.getLatitude());
			assertEquals(LONGITUDE, placeDTO.getLongitude());
			assertEquals(NAME, placeDTO.getOwner());
			assertEquals(VISIBILITY, placeDTO.getVisibility());
			assertEquals(CATEGORY, placeDTO.getCategory());
			assertEquals(TYPE, placeDTO.getType());
			assertEquals(TOTAL_COMMENTS, placeDTO.getTotalComments());
			assertEquals(RATING, placeDTO.getRating());
			assertEquals(TOTAL_PHOTOS, placeDTO.getTotalPhotos());
			assertEquals(TITLE, placeDTO.getTitle());
			assertEquals(DESCRIPTION, placeDTO.getDescription());
			assertEquals(OPENING_HOURS, placeDTO.getOpeningHours());
			assertEquals(DATE, placeDTO.getCreationDate());
			assertEquals(DATE, placeDTO.getLastUpdate());
			verify(mockPlaceEnrichmentService).enrichWithComments(eq(testPlace), any(PlaceDTO.class),
					eq(CommentMode.MAX_3));
			verify(mockPlaceEnrichmentService).enrichWithPhotos(eq(testPlace), any(PlaceDTO.class),
					eq(PhotoMode.MAX_3));
		}

		/**
		 * Should return null for a null place
		 */
		@Test
		@DisplayName("Should return null for a null place")
		void shouldReturnNullForNullPlace() {
			// When
			PlaceDTO placeDTO = placeMapper.toFullDTO(null, CommentMode.MAX_3, PhotoMode.MAX_3);
			// Then
			assertNull(placeDTO);
		}

		/**
		 * Should handle lazy initialization for owner
		 */
		@Test
		@DisplayName("Should handle lazy initialization for owner")
		void shouldHandleLazyInitializationForOwner() {
			// Given
			when(mockPlace.getOwner()).thenThrow(LazyInitializationException.class);
			// When
			PlaceDTO placeDTO = placeMapper.toFullDTO(mockPlace, CommentMode.MAX_3, PhotoMode.MAX_3);
			// Then
			assertNotNull(placeDTO);
			assertEquals(UNKNOWN_USER, placeDTO.getOwner());
			assertEquals(CATEGORY, placeDTO.getCategory());
		}

		/**
		 * Should handle lazy initialization for comments
		 */
		@Test
		@DisplayName("Should handle lazy initialization for comments")
		void shouldHandleLazyInitializationForComments() {
			// When
			PlaceDTO placeDTO = placeMapper.toFullDTO(mockPlace, CommentMode.MAX_3, PhotoMode.MAX_3);
			// Then
			assertNotNull(placeDTO);
			assertNull(placeDTO.getComments());
		}

		/**
		 * Should handle lazy initialization for photos
		 */
		@Test
		@DisplayName("Should handle lazy initialization for photos")
		void shouldHandleLazyInitializationForPhotos() {
			// When
			PlaceDTO placeDTO = placeMapper.toFullDTO(mockPlace, CommentMode.MAX_3, PhotoMode.MAX_3);
			// Then
			assertNotNull(placeDTO);
			assertNull(placeDTO.getPhotos());
		}
	}

	/**
	 * Map place entity to basic DTO tests
	 */
	@Nested
	@DisplayName("Map place entity to basic DTO tests")
	class ToBasicDTOTests {

		/**
		 * Should map a valid place to DTO
		 */
		@Test
		@DisplayName("Should map a valid place to DTO")
		void shouldMapValidPlaceToDTO() {
			// When
			PlaceDTO placeDTO = placeMapper.toBasicDTO(testPlace);
			// Then
			assertNotNull(placeDTO);
			assertEquals(ID, placeDTO.getId());
			assertEquals(LATITUDE, placeDTO.getLatitude());
			assertEquals(LONGITUDE, placeDTO.getLongitude());
			assertEquals(NAME, placeDTO.getOwner());
			assertEquals(VISIBILITY, placeDTO.getVisibility());
			assertEquals(CATEGORY, placeDTO.getCategory());
			assertEquals(TYPE, placeDTO.getType());
			assertEquals(TOTAL_COMMENTS, placeDTO.getTotalComments());
			assertEquals(RATING, placeDTO.getRating());
			assertEquals(TOTAL_PHOTOS, placeDTO.getTotalPhotos());
			assertEquals(TITLE, placeDTO.getTitle());
			assertEquals(DESCRIPTION, placeDTO.getDescription());
			assertEquals(OPENING_HOURS, placeDTO.getOpeningHours());
			assertEquals(DATE, placeDTO.getCreationDate());
			assertEquals(DATE, placeDTO.getLastUpdate());
			assertTrue(placeDTO.getComments().isEmpty());
			assertTrue(placeDTO.getPhotos().isEmpty());
		}

		/**
		 * Should return null for a null place
		 */
		@Test
		@DisplayName("Should return null for a null place")
		void shouldReturnNullForNullPlace() {
			// When
			PlaceDTO placeDTO = placeMapper.toBasicDTO(null);
			// Then
			assertNull(placeDTO);
		}

		/**
		 * Should handle lazy initialization for owner
		 */
		@Test
		@DisplayName("Should handle lazy initialization for owner")
		void shouldHandleLazyInitializationForOwner() {
			// Given
			when(mockPlace.getOwner()).thenThrow(LazyInitializationException.class);
			// When
			PlaceDTO placeDTO = placeMapper.toBasicDTO(mockPlace);
			// Then
			assertNotNull(placeDTO);
			assertEquals(UNKNOWN_USER, placeDTO.getOwner());
			assertEquals(CATEGORY, placeDTO.getCategory());
		}

		/**
		 * Should handle lazy initialization for comments
		 */
		@Test
		@DisplayName("Should handle lazy initialization for comments")
		void shouldHandleLazyInitializationForComments() {
			// When
			PlaceDTO placeDTO = placeMapper.toBasicDTO(mockPlace);
			// Then
			assertNotNull(placeDTO);
			assertTrue(placeDTO.getComments().isEmpty());
		}

		/**
		 * Should handle lazy initialization for photos
		 */
		@Test
		@DisplayName("Should handle lazy initialization for photos")
		void shouldHandleLazyInitializationForPhotos() {
			// When
			PlaceDTO placeDTO = placeMapper.toBasicDTO(mockPlace);
			// Then
			assertNotNull(placeDTO);
			assertTrue(placeDTO.getPhotos().isEmpty());
		}
	}

	/**
	 * Map place entities to full DTOs tests
	 */
	@Nested
	@DisplayName("Map place entities to full DTOs tests")
	class ToFullDTOsTests {

		/**
		 * Should map a list of valid places with enrichment to DTOs
		 */
		@Test
		@DisplayName("Should map a list of valid places with enrichment to DTOs")
		void shouldMapListValidPlacesWithEnrichmentToDTOs() {
			// Given
			List<Place> places = List.of(testPlace);
			doNothing().when(mockPlaceEnrichmentService).enrichWithComments(any(Place.class), any(PlaceDTO.class),
					eq(CommentMode.MAX_3));
			doNothing().when(mockPlaceEnrichmentService).enrichWithPhotos(any(Place.class), any(PlaceDTO.class),
					eq(PhotoMode.MAX_3));
			// When
			List<PlaceDTO> placeDTOs = placeMapper.toFullDTOs(places, CommentMode.MAX_3, PhotoMode.MAX_3);
			// Then
			assertNotNull(placeDTOs);
			assertEquals(1, placeDTOs.size());
			PlaceDTO placeDTO = placeDTOs.get(0);
			assertEquals(ID, placeDTO.getId());
			assertEquals(LATITUDE, placeDTO.getLatitude());
			assertEquals(LONGITUDE, placeDTO.getLongitude());
			assertEquals(NAME, placeDTO.getOwner());
			assertEquals(VISIBILITY, placeDTO.getVisibility());
			assertEquals(CATEGORY, placeDTO.getCategory());
			assertEquals(TYPE, placeDTO.getType());
			assertEquals(TOTAL_COMMENTS, placeDTO.getTotalComments());
			assertEquals(RATING, placeDTO.getRating());
			assertEquals(TOTAL_PHOTOS, placeDTO.getTotalPhotos());
			assertEquals(TITLE, placeDTO.getTitle());
			assertEquals(DESCRIPTION, placeDTO.getDescription());
			assertEquals(OPENING_HOURS, placeDTO.getOpeningHours());
			assertEquals(DATE, placeDTO.getCreationDate());
			assertEquals(DATE, placeDTO.getLastUpdate());
			verify(mockPlaceEnrichmentService).enrichWithComments(eq(testPlace), any(PlaceDTO.class),
					eq(CommentMode.MAX_3));
			verify(mockPlaceEnrichmentService).enrichWithPhotos(eq(testPlace), any(PlaceDTO.class),
					eq(PhotoMode.MAX_3));
		}

		/**
		 * Should return an empty list for a null list
		 */
		@Test
		@DisplayName("Should return an empty list for a null list")
		void shouldReturnEmptyListForNullList() {
			// When
			List<PlaceDTO> placeDTOs = placeMapper.toFullDTOs(null, CommentMode.MAX_3, PhotoMode.MAX_3);
			// Then
			assertNotNull(placeDTOs);
			assertTrue(placeDTOs.isEmpty());
		}

		/**
		 * Should return an empty list for an empty list
		 */
		@Test
		@DisplayName("Should return an empty list for an empty list")
		void shouldReturnEmptyListForEmptyList() {
			// When
			List<PlaceDTO> placeDTOs = placeMapper.toFullDTOs(new ArrayList<>(), CommentMode.MAX_3, PhotoMode.MAX_3);
			// Then
			assertNotNull(placeDTOs);
			assertTrue(placeDTOs.isEmpty());
		}
	}

	/**
	 * Map place entities to basic DTOs tests
	 */
	@Nested
	@DisplayName("Map place entities to basic DTOs tests")
	class ToBasicDTOsTests {

		/**
		 * Should map a list of valid places to DTOs
		 */
		@Test
		@DisplayName("Should map a list of valid places to DTOs")
		void shouldMapListValidPlacesToDTOs() {
			// Given
			List<Place> places = List.of(testPlace);
			// When
			List<PlaceDTO> placeDTOs = placeMapper.toBasicDTOs(places);
			// Then
			assertNotNull(placeDTOs);
			assertEquals(1, placeDTOs.size());
			PlaceDTO placeDTO = placeDTOs.get(0);
			assertEquals(ID, placeDTO.getId());
			assertEquals(LATITUDE, placeDTO.getLatitude());
			assertEquals(LONGITUDE, placeDTO.getLongitude());
			assertEquals(NAME, placeDTO.getOwner());
			assertEquals(VISIBILITY, placeDTO.getVisibility());
			assertEquals(CATEGORY, placeDTO.getCategory());
			assertEquals(TYPE, placeDTO.getType());
			assertEquals(TOTAL_COMMENTS, placeDTO.getTotalComments());
			assertEquals(RATING, placeDTO.getRating());
			assertEquals(TOTAL_PHOTOS, placeDTO.getTotalPhotos());
			assertEquals(TITLE, placeDTO.getTitle());
			assertEquals(DESCRIPTION, placeDTO.getDescription());
			assertEquals(OPENING_HOURS, placeDTO.getOpeningHours());
			assertEquals(DATE, placeDTO.getCreationDate());
			assertEquals(DATE, placeDTO.getLastUpdate());
			assertTrue(placeDTO.getComments().isEmpty());
			assertTrue(placeDTO.getPhotos().isEmpty());
		}

		/**
		 * Should return an empty list for a null list
		 */
		@Test
		@DisplayName("Should return an empty list for a null list")
		void shouldReturnEmptyListForNullList() {
			// When
			List<PlaceDTO> placeDTOs = placeMapper.toBasicDTOs(null);
			// Then
			assertNotNull(placeDTOs);
			assertTrue(placeDTOs.isEmpty());
		}

		/**
		 * Should return an empty list for an empty list
		 */
		@Test
		@DisplayName("Should return an empty list for an empty list")
		void shouldReturnEmptyListForEmptyList() {
			// When
			List<PlaceDTO> placeDTOs = placeMapper.toBasicDTOs(new ArrayList<>());
			// Then
			assertNotNull(placeDTOs);
			assertTrue(placeDTOs.isEmpty());
		}
	}

	/**
	 * Map place DTO to entity tests
	 */
	@Nested
	@DisplayName("Map place DTO to entity tests")
	class ToEntityTests {

		/**
		 * Should map to PlaceUser for a standard user
		 */
		@Test
		@DisplayName("Should map to PlaceUser for a standard user")
		void shouldMapToPlaceUserForNormalUser() {
			// When
			Place place = placeMapper.toEntity(testPlaceCreateDTO, mockUser);
			// Then
			assertNotNull(place);
			assertTrue(place instanceof PlaceUser);
			assertNull(place.getId());
			assertEquals(LATITUDE, place.getLatitude());
			assertEquals(LONGITUDE, place.getLongitude());
			assertEquals(mockUser, place.getOwner());
			assertEquals(VISIBILITY, place.getVisibility());
			assertEquals(TYPE, place.getType());
			assertEquals(0, place.getTotalComments());
			assertEquals(0.0f, place.getRating());
			assertEquals(0, place.getTotalPhotos());
			assertEquals(TITLE, place.getTitle());
			assertEquals(DESCRIPTION, place.getDescription());
			assertEquals(OPENING_HOURS, place.getOpeningHours());
			assertNotNull(place.getCreationDate());
			assertNotNull(place.getLastUpdate());
			assertTrue(place.getComments().isEmpty());
			assertTrue(place.getPhotos().isEmpty());
		}

		/**
		 * Should map to PlaceTourist for a tourist office
		 */
		@Test
		@DisplayName("Should map to PlaceTourist for a tourist office")
		void shouldMapToPlaceTouristForTouristOffice() {
			// Given
			when(mockUser.getTourist()).thenReturn(true);
			// When
			Place place = placeMapper.toEntity(testPlaceCreateDTO, mockUser);
			// Then
			assertNotNull(place);
			assertTrue(place instanceof PlaceTourist);
			assertNull(place.getId());
			assertEquals(LATITUDE, place.getLatitude());
			assertEquals(LONGITUDE, place.getLongitude());
			assertEquals(mockUser, place.getOwner());
			assertEquals(VISIBILITY, place.getVisibility());
			assertEquals(TYPE, place.getType());
			assertEquals(0, place.getTotalComments());
			assertEquals(0.0f, place.getRating());
			assertEquals(0, place.getTotalPhotos());
			assertEquals(TITLE, place.getTitle());
			assertEquals(DESCRIPTION, place.getDescription());
			assertEquals(OPENING_HOURS, place.getOpeningHours());
			assertNotNull(place.getCreationDate());
			assertNotNull(place.getLastUpdate());
			assertTrue(place.getComments().isEmpty());
			assertTrue(place.getPhotos().isEmpty());
		}

		/**
		 * Should return null for a null DTO
		 */
		@Test
		@DisplayName("Should return null for a null DTO")
		void shouldReturnNullForNullDTO() {
			// When
			Place place = placeMapper.toEntity(null, mockUser);
			// Then
			assertNull(place);
		}

		/**
		 * Should create a place without an ID
		 */
		@Test
		@DisplayName("Should create a place without an ID")
		void shouldCreatePlaceWithoutID() {
			// When
			Place place = placeMapper.toEntity(testPlaceCreateDTO, mockUser);
			// Then
			assertNotNull(place);
			assertNull(place.getId());
			assertTrue(place.getCreationDate().after(DATE));
		}

		/**
		 * Should apply update fields
		 */
		@Test
		@DisplayName("Should apply update fields")
		void shouldApplyUpdateFields() {
			// When
			Place place = placeMapper.applyUpdate(testPlaceUpdateDTO, testPlace);
			// Then
			assertNotNull(place);
			assertEquals(ID, place.getId());
			assertEquals(LATITUDE, place.getLatitude());
			assertEquals(LONGITUDE, place.getLongitude());
			assertEquals(VISIBILITY, place.getVisibility());
			assertEquals(TYPE, place.getType());
			assertEquals(TITLE, place.getTitle());
			assertEquals(DESCRIPTION, place.getDescription());
			assertEquals(OPENING_HOURS, place.getOpeningHours());
		}

		/**
		 * Should update last update timestamp
		 */
		@Test
		@DisplayName("Should update last update timestamp")
		void shouldUpdateLastUpdateTimestamp() {
			// When
			Place place = placeMapper.applyUpdate(testPlaceUpdateDTO, testPlace);
			// Then
			assertNotNull(place);
			assertTrue(place.getLastUpdate().after(DATE));
		}
	}
}
