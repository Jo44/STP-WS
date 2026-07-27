package fr.stp_ws.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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
import fr.stp_ws.application.mapper.PhotoMapper;
import fr.stp_ws.data.model.CommentPlace;
import fr.stp_ws.data.model.Photo;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.domain.model.dto.resource.response.PhotoDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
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
 * Place enrichment service tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class PlaceEnrichmentServiceTest {

	@InjectMocks
	private PlaceEnrichmentService placeEnrichmentService;
	@Mock
	private CommentMapper mockCommentMapper;
	@Mock
	private PhotoMapper mockPhotoMapper;
	@Mock
	private Place mockPlace;

	private User testUser;
	private Place testHostPlace;
	private List<CommentPlace> test5Comments;
	private List<CommentPlace> test2Comments;
	private List<Photo> test5Photos;
	private List<Photo> test2Photos;
	private CommentDTO testCommentDTO;
	private PhotoDTO testPhotoDTO;
	private PlaceDTO testPlaceDTO;

	/**
	 * Constructor
	 */
	public PlaceEnrichmentServiceTest() {
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testHostPlace = TestFixtures.getPlace(PlacePreset.DEFAULT, testUser);
		test5Comments = TestFixtures.getPlaceComments(CommentPreset.PLACE, testUser, testHostPlace, 5);
		test2Comments = TestFixtures.getPlaceComments(CommentPreset.PLACE, testUser, testHostPlace, 2);
		test5Photos = TestFixtures.getPhotos(PhotoPreset.DEFAULT, testHostPlace, 5);
		test2Photos = TestFixtures.getPhotos(PhotoPreset.DEFAULT, testHostPlace, 2);
		testCommentDTO = TestFixtures.getCommentDTO(CommentDTOPreset.DEFAULT);
		testPhotoDTO = TestFixtures.getPhotoDTO(PhotoDTOPreset.DEFAULT);
		testPlaceDTO = TestFixtures.getPlaceDTO(PlaceDTOPreset.EMPTY);
	}

	/**
	 * Enrich place with comments tests
	 */
	@Nested
	@DisplayName("Enrich place with comments tests")
	class EnrichPlaceWithCommentsTests {

		/**
		 * Should enrich with comments
		 */
		@Test
		@DisplayName("Should enrich with comments")
		void shouldEnrichWithComments() {
			// Given
			when(mockPlace.getComments()).thenReturn(test5Comments);
			when(mockCommentMapper.toDTO(any(CommentPlace.class))).thenReturn(testCommentDTO);
			// When
			placeEnrichmentService.enrichWithComments(mockPlace, testPlaceDTO, CommentMode.MAX_3);
			// Then
			assertNotNull(testPlaceDTO.getComments());
			assertEquals(3, testPlaceDTO.getComments().size());
			CommentDTO commentDTO = testPlaceDTO.getComments().get(0);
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
			placeEnrichmentService.enrichWithComments(mockPlace, testPlaceDTO, CommentMode.NONE);
			// Then
			assertNotNull(testPlaceDTO.getComments());
			assertTrue(testPlaceDTO.getComments().isEmpty());
		}

		/**
		 * Should handle lazy initialization for comments
		 */
		@Test
		@DisplayName("Should handle lazy initialization for comments")
		void shouldHandleLazyInitializationForComments() {
			// Given
			when(mockPlace.getComments()).thenThrow(LazyInitializationException.class);
			// When
			placeEnrichmentService.enrichWithComments(mockPlace, testPlaceDTO, CommentMode.MAX_3);
			// Then
			assertNotNull(testPlaceDTO.getComments());
			assertTrue(testPlaceDTO.getComments().isEmpty());
		}
	}

	/**
	 * Enrich place with photos tests
	 */
	@Nested
	@DisplayName("Enrich place with photos tests")
	class EnrichPlaceWithPhotosTests {

		/**
		 * Should enrich with photos
		 */
		@Test
		@DisplayName("Should enrich with photos")
		void shouldEnrichWithPhotos() {
			// Given
			when(mockPlace.getPhotos()).thenReturn(test5Photos);
			when(mockPhotoMapper.toDTO(any(Photo.class))).thenReturn(testPhotoDTO);
			// When
			placeEnrichmentService.enrichWithPhotos(mockPlace, testPlaceDTO, PhotoMode.MAX_3);
			// Then
			assertNotNull(testPlaceDTO.getPhotos());
			assertEquals(3, testPlaceDTO.getPhotos().size());
			PhotoDTO photoDTO = testPlaceDTO.getPhotos().get(0);
			assertEquals(TestConstants.ID, photoDTO.getId());
			assertEquals(TestConstants.ID, photoDTO.getPlaceId());
			assertEquals(TestConstants.URL, photoDTO.getUrl());
			assertEquals(TestConstants.DESCRIPTION, photoDTO.getDescription());
			assertEquals(TestConstants.DATE, photoDTO.getUploadDate());
		}

		/**
		 * Should not enrich with photos
		 */
		@Test
		@DisplayName("Should not enrich with photos")
		void shouldNotEnrichWithPhotos() {
			// When
			placeEnrichmentService.enrichWithPhotos(mockPlace, testPlaceDTO, PhotoMode.NONE);
			// Then
			assertNotNull(testPlaceDTO.getPhotos());
			assertTrue(testPlaceDTO.getPhotos().isEmpty());
		}

		/**
		 * Should handle lazy initialization for photos
		 */
		@Test
		@DisplayName("Should handle lazy initialization for photos")
		void shouldHandleLazyInitializationForPhotos() {
			// Given
			when(mockPlace.getPhotos()).thenThrow(LazyInitializationException.class);
			// When
			placeEnrichmentService.enrichWithPhotos(mockPlace, testPlaceDTO, PhotoMode.MAX_3);
			// Then
			assertNotNull(testPlaceDTO.getPhotos());
			assertTrue(testPlaceDTO.getPhotos().isEmpty());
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
			when(mockCommentMapper.toDTO(any(CommentPlace.class)))
					.thenAnswer(invocation -> TestFixtures.toCommentDTO(invocation.getArgument(0)));
			// When
			List<CommentDTO> commentDTOs = placeEnrichmentService.getTopComments(test5Comments, 3);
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
			when(mockCommentMapper.toDTO(any(CommentPlace.class))).thenReturn(testCommentDTO);
			// When
			List<CommentDTO> commentDTOs = placeEnrichmentService.getTopComments(test2Comments, 3);
			// Then
			assertEquals(test2Comments.size(), commentDTOs.size());
			assertEquals(testCommentDTO.getId(), commentDTOs.get(0).getId());
		}

		/**
		 * Should return an empty list for a null list
		 */
		@Test
		@DisplayName("Should return an empty list for a null list")
		void shouldReturnAnEmptyListForANullList() {
			// When
			List<CommentDTO> commentDTOs = placeEnrichmentService.getTopComments(null, 3);
			// Then
			assertNotNull(commentDTOs);
			assertTrue(commentDTOs.isEmpty());
		}
	}

	/**
	 * Get top photos tests
	 */
	@Nested
	@DisplayName("Get top photos tests")
	class GetTopPhotosTests {

		/**
		 * Should return the 3 most recent photos
		 */
		@Test
		@DisplayName("Should return the 3 most recent photos")
		void shouldReturnThe3MostRecentPhotos() {
			// Given
			when(mockPhotoMapper.toDTO(any(Photo.class)))
					.thenAnswer(invocation -> TestFixtures.toPhotoDTO(invocation.getArgument(0)));
			// When
			List<PhotoDTO> photoDTOs = placeEnrichmentService.getTopPhotos(test5Photos, 3);
			// Then
			assertEquals(3, photoDTOs.size());
			// Verify photos are sorted by descending upload date
			for (int i = 0; i < photoDTOs.size() - 1; i++) {
				assertTrue(photoDTOs.get(i).getUploadDate().after(photoDTOs.get(i + 1).getUploadDate()));
			}
		}

		/**
		 * Should return all photos when count below the limit
		 */
		@Test
		@DisplayName("Should return all photos when count below the limit")
		void shouldReturnAllPhotosWhenCountBelowTheLimit() {
			// Given
			when(mockPhotoMapper.toDTO(any(Photo.class))).thenReturn(testPhotoDTO);
			// When
			List<PhotoDTO> photoDTOs = placeEnrichmentService.getTopPhotos(test2Photos, 3);
			// Then
			assertEquals(test2Photos.size(), photoDTOs.size());
			assertEquals(testPhotoDTO.getId(), photoDTOs.get(0).getId());
		}

		/**
		 * Should return an empty list for a null list
		 */
		@Test
		@DisplayName("Should return an empty list for a null list")
		void shouldReturnAnEmptyListForANullList() {
			// When
			List<PhotoDTO> photoDTOs = placeEnrichmentService.getTopPhotos(null, 3);
			// Then
			assertNotNull(photoDTOs);
			assertTrue(photoDTOs.isEmpty());
		}
	}
}
