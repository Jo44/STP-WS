package fr.stp_ws.application.mapper;

import static fr.stp_ws.fixtures.TestConstants.DESCRIPTION;
import static fr.stp_ws.fixtures.TestConstants.DATE;
import static fr.stp_ws.fixtures.TestConstants.ID;
import static fr.stp_ws.fixtures.TestConstants.INVALID_ID;
import static fr.stp_ws.fixtures.TestConstants.URL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

import fr.stp_ws.data.model.Photo;
import fr.stp_ws.data.model.PlaceUser;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.resource.request.PhotoCreateDTO;
import fr.stp_ws.domain.model.dto.resource.response.PhotoDTO;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.PhotoDTOPreset;
import fr.stp_ws.fixtures.preset.PhotoPreset;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.UserPreset;

/**
 * Photo mapper tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class PhotoMapperTest {

	@InjectMocks
	private PhotoMapper photoMapper;
	@Mock
	private Photo mockPhoto;

	private User testUser;
	private PlaceUser testPlace;
	private Photo testPhoto;
	private PhotoCreateDTO testPhotoCreateDTO;

	/**
	 * Constructor
	 */
	public PhotoMapperTest() {
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testPlace = (PlaceUser) TestFixtures.getPlace(PlacePreset.DEFAULT, testUser);
		testPhoto = TestFixtures.getPhoto(PhotoPreset.DEFAULT, testPlace);
		testPhotoCreateDTO = TestFixtures.getPhotoCreateDTO(PhotoDTOPreset.DEFAULT);
	}

	/**
	 * Map photo entity to DTO tests
	 */
	@Nested
	@DisplayName("Map photo entity to DTO tests")
	class ToDTOTests {

		/**
		 * Should map a valid photo to DTO
		 */
		@Test
		@DisplayName("Should map a valid photo to DTO")
		void shouldMapValidPhotoToDTO() {
			// When
			PhotoDTO photoDTO = photoMapper.toDTO(testPhoto);
			// Then
			assertNotNull(photoDTO);
			assertEquals(ID, photoDTO.getId());
			assertEquals(ID, photoDTO.getPlaceId());
			assertEquals(URL, photoDTO.getUrl());
			assertEquals(DESCRIPTION, photoDTO.getDescription());
			assertEquals(DATE, photoDTO.getUploadDate());
		}

		/**
		 * Should return null for a null photo
		 */
		@Test
		@DisplayName("Should return null for a null photo")
		void shouldReturnNullForNullPhoto() {
			// When
			PhotoDTO photoDTO = photoMapper.toDTO(null);
			// Then
			assertNull(photoDTO);
		}

		/**
		 * Should handle lazy initialization for place
		 */
		@Test
		@DisplayName("Should handle lazy initialization for place")
		void shouldHandleLazyInitializationForPlace() {
			// Given
			when(mockPhoto.getPlace()).thenThrow(LazyInitializationException.class);
			// When
			PhotoDTO photoDTO = photoMapper.toDTO(mockPhoto);
			// Then
			assertNotNull(photoDTO);
			assertEquals(INVALID_ID, photoDTO.getPlaceId());
		}
	}

	/**
	 * Map photo entities to DTOs tests
	 */
	@Nested
	@DisplayName("Map photo entities to DTOs tests")
	class ToDTOsTests {

		/**
		 * Should map a list of valid photos to DTOs
		 */
		@Test
		@DisplayName("Should map a list of valid photos to DTOs")
		void shouldMapListValidPhotosToDTOs() {
			// Given
			List<Photo> photos = new ArrayList<>();
			photos.add(testPhoto);
			// When
			List<PhotoDTO> photoDTOs = photoMapper.toDTOs(photos);
			// Then
			assertNotNull(photoDTOs);
			assertEquals(1, photoDTOs.size());
			PhotoDTO photoDTO = photoDTOs.get(0);
			assertEquals(ID, photoDTO.getId());
			assertEquals(ID, photoDTO.getPlaceId());
			assertEquals(URL, photoDTO.getUrl());
			assertEquals(DESCRIPTION, photoDTO.getDescription());
			assertEquals(DATE, photoDTO.getUploadDate());
		}

		/**
		 * Should return an empty list for a null list
		 */
		@Test
		@DisplayName("Should return an empty list for a null list")
		void shouldReturnEmptyListForNullList() {
			// When
			List<PhotoDTO> photoDTOs = photoMapper.toDTOs(null);
			// Then
			assertNotNull(photoDTOs);
			assertTrue(photoDTOs.isEmpty());
		}

		/**
		 * Should return an empty list for an empty list
		 */
		@Test
		@DisplayName("Should return an empty list for an empty list")
		void shouldReturnEmptyListForEmptyList() {
			// When
			List<PhotoDTO> photoDTOs = photoMapper.toDTOs(new ArrayList<>());
			// Then
			assertNotNull(photoDTOs);
			assertTrue(photoDTOs.isEmpty());
		}
	}

	/**
	 * Map photo DTO to entity tests
	 */
	@Nested
	@DisplayName("Map photo DTO to entity tests")
	class ToEntityTests {

		/**
		 * Should map a DTO to Photo
		 */
		@Test
		@DisplayName("Should map a DTO to Photo")
		void shouldMapDTOToPhoto() {
			// When
			Photo photo = photoMapper.toEntity(testPhotoCreateDTO, testPlace);
			// Then
			assertNotNull(photo);
			assertNull(photo.getId());
			assertEquals(testPlace, photo.getPlace());
			assertEquals(URL, photo.getUrl());
			assertEquals(DESCRIPTION, photo.getDescription());
			assertTrue(photo.getUploadDate().after(DATE));
		}

		/**
		 * Should return null for a null DTO
		 */
		@Test
		@DisplayName("Should return null for a null DTO")
		void shouldReturnNullForNullDTO() {
			// When
			Photo photo = photoMapper.toEntity(null, testPlace);
			// Then
			assertNull(photo);
		}

		/**
		 * Should create a photo without an ID
		 */
		@Test
		@DisplayName("Should create a photo without an ID")
		void shouldCreatePhotoWithoutID() {
			// When
			Photo photo = photoMapper.toEntity(testPhotoCreateDTO, testPlace);
			// Then
			assertNotNull(photo);
			assertNull(photo.getId());
			assertTrue(photo.getUploadDate().after(DATE));
		}
	}
}
