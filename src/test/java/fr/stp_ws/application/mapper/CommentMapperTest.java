package fr.stp_ws.application.mapper;

import static fr.stp_ws.fixtures.TestConstants.DATE;
import static fr.stp_ws.fixtures.TestConstants.ID;
import static fr.stp_ws.fixtures.TestConstants.MESSAGE;
import static fr.stp_ws.fixtures.TestConstants.RATING;
import static fr.stp_ws.fixtures.TestConstants.NAME;
import static fr.stp_ws.fixtures.TestConstants.UNKNOWN_USER;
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

import fr.stp_ws.data.model.Comment;
import fr.stp_ws.data.model.CommentPlace;
import fr.stp_ws.data.model.CommentPlacelist;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.PlaceUser;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.model.PlacelistUser;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.CommentDTOPreset;
import fr.stp_ws.fixtures.preset.CommentPreset;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.PlacelistPreset;
import fr.stp_ws.fixtures.preset.UserPreset;

/**
 * Comment mapper tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class CommentMapperTest {

	@InjectMocks
	private CommentMapper commentMapper;
	@Mock
	private Comment mockComment;

	private User testUser;
	private PlaceUser testPlace;
	private PlacelistUser testPlacelist;
	private Comment testComment;
	private CommentCreateDTO testCommentCreateDTO;

	/**
	 * Constructor
	 */
	public CommentMapperTest() {
		// Initialize test fixtures
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
		testPlace = (PlaceUser) TestFixtures.getPlace(PlacePreset.DEFAULT, testUser);
		testPlacelist = (PlacelistUser) TestFixtures.getPlacelist(PlacelistPreset.DEFAULT, testUser);
		testComment = TestFixtures.getComment(CommentPreset.PLACE, testUser, testPlace);
		testCommentCreateDTO = TestFixtures.getCommentCreateDTO(CommentDTOPreset.DEFAULT);
	}

	/**
	 * Map comment entity to DTO tests
	 */
	@Nested
	@DisplayName("Map comment entity to DTO tests")
	class ToDTOTests {

		/**
		 * Should map a valid comment to DTO
		 */
		@Test
		@DisplayName("Should map a valid comment to DTO")
		void shouldMapValidCommentToDTO() {
			// When
			CommentDTO commentDTO = commentMapper.toDTO(testComment);
			// Then
			assertNotNull(commentDTO);
			assertEquals(ID, commentDTO.getId());
			assertEquals(NAME, commentDTO.getOwner());
			assertEquals(RATING, commentDTO.getRating());
			assertEquals(MESSAGE, commentDTO.getMessage());
			assertEquals(DATE, commentDTO.getCreationDate());
		}

		/**
		 * Should return null for a null comment
		 */
		@Test
		@DisplayName("Should return null for a null comment")
		void shouldReturnNullForNullComment() {
			// When
			CommentDTO commentDTO = commentMapper.toDTO(null);
			// Then
			assertNull(commentDTO);
		}

		/**
		 * Should handle lazy initialization for owner
		 */
		@Test
		@DisplayName("Should handle lazy initialization for owner")
		void shouldHandleLazyInitializationForOwner() {
			// Given
			when(mockComment.getOwner()).thenThrow(LazyInitializationException.class);
			// When
			CommentDTO commentDTO = commentMapper.toDTO(mockComment);
			// Then
			assertNotNull(commentDTO);
			assertEquals(UNKNOWN_USER, commentDTO.getOwner());
		}
	}

	/**
	 * Map comment entities to DTOs tests
	 */
	@Nested
	@DisplayName("Map comment entities to DTOs tests")
	class ToDTOsTests {

		/**
		 * Should map a list of valid comments to DTOs
		 */
		@Test
		@DisplayName("Should map a list of valid comments to DTOs")
		void shouldMapListValidCommentsToDTOs() {
			// Given
			List<Comment> comments = new ArrayList<>();
			comments.add(testComment);
			// When
			List<CommentDTO> commentDTOs = commentMapper.toDTOs(comments);
			// Then
			assertNotNull(commentDTOs);
			assertEquals(1, commentDTOs.size());
			CommentDTO commentDTO = commentDTOs.get(0);
			assertEquals(ID, commentDTO.getId());
			assertEquals(NAME, commentDTO.getOwner());
			assertEquals(RATING, commentDTO.getRating());
			assertEquals(MESSAGE, commentDTO.getMessage());
			assertEquals(DATE, commentDTO.getCreationDate());
		}

		/**
		 * Should return an empty list for a null list
		 */
		@Test
		@DisplayName("Should return an empty list for a null list")
		void shouldReturnEmptyListForNullList() {
			// When
			List<CommentDTO> commentDTOs = commentMapper.toDTOs(null);
			// Then
			assertNotNull(commentDTOs);
			assertTrue(commentDTOs.isEmpty());
		}

		/**
		 * Should return an empty list for an empty list
		 */
		@Test
		@DisplayName("Should return an empty list for an empty list")
		void shouldReturnEmptyListForEmptyList() {
			// Given
			List<Comment> comments = new ArrayList<>();
			// When
			List<CommentDTO> commentDTOs = commentMapper.toDTOs(comments);
			// Then
			assertNotNull(commentDTOs);
			assertTrue(commentDTOs.isEmpty());
		}
	}

	/**
	 * Map comment DTO to entity tests
	 */
	@Nested
	@DisplayName("Map comment DTO to entity tests")
	class ToEntityTests {

		/**
		 * Should map a DTO to CommentPlace
		 */
		@Test
		@DisplayName("Should map a DTO to CommentPlace")
		void shouldMapDTOToCommentPlace() {
			// When
			Comment comment = commentMapper.toEntity(testCommentCreateDTO, testUser, testPlace, Place.class);
			// Then
			assertNotNull(comment);
			assertTrue(comment instanceof CommentPlace);
			CommentPlace commentPlace = (CommentPlace) comment;
			assertNull(commentPlace.getId());
			assertEquals(testUser, commentPlace.getOwner());
			assertEquals(RATING, commentPlace.getRating());
			assertEquals(MESSAGE, commentPlace.getMessage());
			assertTrue(commentPlace.getCreationDate().after(DATE));
			assertTrue(commentPlace.getLastUpdate().after(DATE));
			assertEquals(testPlace, commentPlace.getPlace());
		}

		/**
		 * Should map a DTO to CommentPlacelist
		 */
		@Test
		@DisplayName("Should map a DTO to CommentPlacelist")
		void shouldMapDTOToCommentPlacelist() {
			// When
			Comment comment = commentMapper.toEntity(testCommentCreateDTO, testUser, testPlacelist, Placelist.class);
			// Then
			assertNotNull(comment);
			assertTrue(comment instanceof CommentPlacelist);
			CommentPlacelist commentPlacelist = (CommentPlacelist) comment;
			assertNull(commentPlacelist.getId());
			assertEquals(testUser, commentPlacelist.getOwner());
			assertEquals(RATING, commentPlacelist.getRating());
			assertEquals(MESSAGE, commentPlacelist.getMessage());
			assertTrue(commentPlacelist.getCreationDate().after(DATE));
			assertTrue(commentPlacelist.getLastUpdate().after(DATE));
			assertEquals(testPlacelist, commentPlacelist.getPlacelist());
		}

		/**
		 * Should return null for a null DTO
		 */
		@Test
		@DisplayName("Should return null for a null DTO")
		void shouldReturnNullForNullDTO() {
			// When
			Comment comment = commentMapper.toEntity(null, testUser, testPlace, Place.class);
			// Then
			assertNull(comment);
		}

		/**
		 * Should create a comment without an ID
		 */
		@Test
		@DisplayName("Should create a comment without an ID")
		void shouldCreateCommentWithoutID() {
			// When
			Comment comment = commentMapper.toEntity(testCommentCreateDTO, testUser, testPlace, Place.class);
			// Then
			assertNotNull(comment);
			assertNull(comment.getId());
			assertTrue(comment.getCreationDate().after(DATE));
		}
	}
}
