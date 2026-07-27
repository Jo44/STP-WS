package fr.stp_ws.presentation.validation.validator;

import static fr.stp_ws.fixtures.TestFixtures.getCommentCreateDTO;
import static fr.stp_ws.fixtures.TestFixtures.getCommentDeleteDTO;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.CommentDeleteDTO;
import fr.stp_ws.fixtures.preset.CommentDTOPreset;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;

/**
 * Comment validator tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class CommentValidatorTest {

	private CommentValidator validator;
	private final CommentCreateDTO validCommentCreateDTO;
	private final CommentDeleteDTO validCommentDeleteDTO;
	private final CommentCreateDTO invalidCommentCreateDTO;

	/**
	 * Constructor
	 */
	public CommentValidatorTest() {
		// Initialize test fixtures
		validCommentCreateDTO = getCommentCreateDTO(CommentDTOPreset.DEFAULT);
		validCommentDeleteDTO = getCommentDeleteDTO(CommentDTOPreset.DEFAULT);
		invalidCommentCreateDTO = getCommentCreateDTO(CommentDTOPreset.INVALID);
	}

	/**
	 * Set up system under test
	 */
	@BeforeEach
	void setUp() {
		validator = new CommentValidator();
	}

	/**
	 * Assert that the result has an error for the given field and code
	 * 
	 * @param result FieldErrorCollector
	 * @param field  String
	 * @param code   ErrorCode
	 */
	private static void assertHasError(FieldErrorCollector result, String field, ErrorCode code) {
		assertFalse(result.isValid());
		assertTrue(result.getErrors().stream()
				.anyMatch(error -> field.equals(error.getField()) && code.getName().equals(error.getCode())));
	}

	/**
	 * Should accept comment creation without an ID
	 */
	@Test
	@DisplayName("Should accept comment creation without an ID")
	void shouldAcceptCommentCreationWithoutID() {
		// When
		FieldErrorCollector result = validator.validateCreate(validCommentCreateDTO);
		// Then
		assertTrue(result.isValid());
	}

	/**
	 * Should accept valid comment deletion
	 */
	@Test
	@DisplayName("Should accept valid comment deletion")
	void shouldAcceptValidCommentDeletion() {
		// When
		FieldErrorCollector result = validator.validateDelete(validCommentDeleteDTO);
		// Then
		assertTrue(result.isValid());
	}

	/**
	 * Should reject null comment
	 */
	@Test
	@DisplayName("Should reject null comment")
	void shouldRejectNullComment() {
		// When
		FieldErrorCollector result = validator.validateCreate(null);
		// Then
		assertHasError(result, "object", ErrorCode.REQUIRED);
	}

	/**
	 * Should reject comment with invalid fields
	 */
	@Test
	@DisplayName("Should reject comment with invalid fields")
	void shouldRejectCommentWithInvalidFields() {
		// When
		FieldErrorCollector result = validator.validateCreate(invalidCommentCreateDTO);
		// Then
		assertHasError(result, "rating", ErrorCode.OUT_OF_RANGE);
		assertHasError(result, "message", ErrorCode.REQUIRED);
	}

	/**
	 * Should reject comment deletion with ID zero
	 */
	@Test
	@DisplayName("Should reject comment deletion with ID zero")
	void shouldRejectCommentDeletionWithIDZero() {
		// Given
		CommentDeleteDTO comment = getCommentDeleteDTO(0);
		// When
		FieldErrorCollector result = validator.validateDelete(comment);
		// Then
		assertHasError(result, "id", ErrorCode.OUT_OF_RANGE);
	}
}
