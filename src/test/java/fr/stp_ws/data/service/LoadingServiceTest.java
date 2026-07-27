package fr.stp_ws.data.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.domain.model.miscellaneous.mode.CommentMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PhotoMode;
import fr.stp_ws.domain.model.miscellaneous.mode.PlacelistMode;

/**
 * Loading service tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class LoadingServiceTest {

	private LoadingService loadingService;

	/**
	 * Set up test fixtures
	 */
	@BeforeEach
	void setUp() {
		// Initialize loading service
		loadingService = new LoadingService();
	}

	/**
	 * Place association loading tests
	 */
	@Nested
	@DisplayName("Place association loading tests")
	class PlaceAssociationsTests {

		/**
		 * Should not load comments with NONE mode
		 */
		@Test
		@DisplayName("Should not load comments with NONE mode")
		void shouldNotLoadCommentsWithNoneMode() {
			// Given
			Place place = mock(Place.class);
			// When
			loadingService.loadPlaceAssociations(place, CommentMode.NONE, PhotoMode.MAX_3);
			// Then
			verify(place, never()).getComments();
		}

		/**
		 * Should not load photos with NONE mode
		 */
		@Test
		@DisplayName("Should not load photos with NONE mode")
		void shouldNotLoadPhotosWithNoneMode() {
			// Given
			Place place = mock(Place.class);
			// When
			loadingService.loadPlaceAssociations(place, CommentMode.MAX_3, PhotoMode.NONE);
			// Then
			verify(place, never()).getPhotos();
		}

		/**
		 * Should do nothing with a null place
		 */
		@Test
		@DisplayName("Should do nothing with a null place")
		void shouldDoNothingWithANullPlace() {
			// When & Then
			assertDoesNotThrow(() -> loadingService.loadPlaceAssociations(null, CommentMode.MAX_3, PhotoMode.MAX_3));
		}
	}

	/**
	 * Placelist association loading tests
	 */
	@Nested
	@DisplayName("Placelist association loading tests")
	class PlacelistAssociationsTests {

		/**
		 * Should not load places with WITHOUT_PLACES mode
		 */
		@Test
		@DisplayName("Should not load places with WITHOUT_PLACES mode")
		void shouldNotLoadPlacesWithWithoutPlacesMode() {
			// Given
			Placelist placelist = mock(Placelist.class);
			// When
			loadingService.loadPlacelistAssociations(placelist, CommentMode.MAX_3, PlacelistMode.WITHOUT_PLACES);
			// Then
			verify(placelist, never()).getPlaces();
		}

		/**
		 * Should not load comments with NONE mode
		 */
		@Test
		@DisplayName("Should not load comments with NONE mode")
		void shouldNotLoadCommentsWithNoneMode() {
			// Given
			Placelist placelist = mock(Placelist.class);
			// When
			loadingService.loadPlacelistAssociations(placelist, CommentMode.NONE, PlacelistMode.WITH_PLACES);
			// Then
			verify(placelist, never()).getComments();
		}

		/**
		 * Should do nothing with a null placelist
		 */
		@Test
		@DisplayName("Should do nothing with a null placelist")
		void shouldDoNothingWithANullPlacelist() {
			// When & Then
			assertDoesNotThrow(
					() -> loadingService.loadPlacelistAssociations(null, CommentMode.MAX_3, PlacelistMode.WITH_PLACES));
		}
	}

	/**
	 * Comment association loading tests
	 */
	@Nested
	@DisplayName("Comment association loading tests")
	class CommentAssociationsTests {

		/**
		 * Should do nothing with a null comment
		 */
		@Test
		@DisplayName("Should do nothing with a null comment")
		void shouldDoNothingWithANullComment() {
			// When & Then
			assertDoesNotThrow(() -> loadingService.loadCommentAssociations(null));
		}
	}

	/**
	 * Photo association loading tests
	 */
	@Nested
	@DisplayName("Photo association loading tests")
	class PhotoAssociationsTests {

		/**
		 * Should do nothing with a null photo
		 */
		@Test
		@DisplayName("Should do nothing with a null photo")
		void shouldDoNothingWithANullPhoto() {
			// When & Then
			assertDoesNotThrow(() -> loadingService.loadPhotoAssociations(null));
		}
	}
}
