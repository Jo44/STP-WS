package fr.stp_ws.presentation.validation.validator;

import static fr.stp_ws.fixtures.TestFixtures.getPhotoCreateDTO;
import static fr.stp_ws.fixtures.TestFixtures.getPhotoDeleteDTO;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.model.dto.resource.request.PhotoCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PhotoDeleteDTO;
import fr.stp_ws.fixtures.preset.PhotoDTOPreset;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;

/**
 * Photo validator tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class PhotoValidatorTest {

	private PhotoValidator validator;
	private final PhotoCreateDTO validPhotoCreateDTO;
	private final PhotoCreateDTO withoutDescriptionPhotoCreateDTO;
	private final PhotoCreateDTO invalidPhotoCreateDTO;

	/**
	 * Constructor
	 */
	public PhotoValidatorTest() {
		// Initialize test fixtures
		validPhotoCreateDTO = getPhotoCreateDTO(PhotoDTOPreset.DEFAULT);
		withoutDescriptionPhotoCreateDTO = getPhotoCreateDTO(PhotoDTOPreset.WITHOUT_DESCRIPTION);
		invalidPhotoCreateDTO = getPhotoCreateDTO(PhotoDTOPreset.INVALID);
	}

	/**
	 * Set up system under test
	 */
	@BeforeEach
	void setUp() {
		validator = new PhotoValidator();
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
	 * Should accept photo creation without an ID
	 */
	@Test
	@DisplayName("Should accept photo creation without an ID")
	void shouldAcceptPhotoCreationWithoutID() {
		// When
		FieldErrorCollector result = validator.validateCreate(validPhotoCreateDTO);
		// Then
		assertTrue(result.isValid());
	}

	/**
	 * Should accept photo with optional description
	 */
	@Test
	@DisplayName("Should accept photo with optional description")
	void shouldAcceptPhotoWithOptionalDescription() {
		// When
		FieldErrorCollector result = validator.validateCreate(withoutDescriptionPhotoCreateDTO);
		// Then
		assertTrue(result.isValid());
	}

	/**
	 * Should reject null photo
	 */
	@Test
	@DisplayName("Should reject null photo")
	void shouldRejectNullPhoto() {
		// When
		FieldErrorCollector result = validator.validateCreate(null);
		// Then
		assertHasError(result, "object", ErrorCode.REQUIRED);
	}

	/**
	 * Should reject photo with invalid fields
	 */
	@Test
	@DisplayName("Should reject photo with invalid fields")
	void shouldRejectPhotoWithInvalidFields() {
		// When
		FieldErrorCollector result = validator.validateCreate(invalidPhotoCreateDTO);
		// Then
		assertHasError(result, "url", ErrorCode.INVALID_FORMAT);
		assertHasError(result, "description", ErrorCode.TOO_LONG);
	}

	/**
	 * Should reject photo deletion with ID zero
	 */
	@Test
	@DisplayName("Should reject photo deletion with ID zero")
	void shouldRejectPhotoDeletionWithIDZero() {
		// Given
		PhotoDeleteDTO photo = getPhotoDeleteDTO(0);
		// When
		FieldErrorCollector result = validator.validateDelete(photo);
		// Then
		assertHasError(result, "id", ErrorCode.OUT_OF_RANGE);
	}
}
