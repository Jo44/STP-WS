package fr.stp_ws.presentation.validation.validator;

import static fr.stp_ws.fixtures.TestFixtures.getPlaceCreateDTO;
import static fr.stp_ws.fixtures.TestFixtures.getPlaceUpdateDTO;
import static fr.stp_ws.fixtures.TestConstants.ID;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.model.dto.resource.request.PlaceCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlaceUpdateDTO;
import fr.stp_ws.fixtures.preset.PlaceDTOPreset;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;

/**
 * Place validator tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class PlaceValidatorTest {

	private PlaceValidator validator;
	private final PlaceCreateDTO validPlaceCreateDTO;
	private final PlaceCreateDTO optionalFieldsPlaceCreateDTO;
	private final PlaceCreateDTO invalidPlaceCreateDTO;

	/**
	 * Constructor
	 */
	public PlaceValidatorTest() {
		// Initialize test fixtures
		validPlaceCreateDTO = getPlaceCreateDTO(PlaceDTOPreset.DEFAULT);
		optionalFieldsPlaceCreateDTO = getPlaceCreateDTO(PlaceDTOPreset.OPTIONAL_FIELDS);
		invalidPlaceCreateDTO = getPlaceCreateDTO(PlaceDTOPreset.INVALID);
	}

	/**
	 * Set up system under test
	 */
	@BeforeEach
	void setUp() {
		validator = new PlaceValidator();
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
	 * Should accept place creation without an ID
	 */
	@Test
	@DisplayName("Should accept place creation without an ID")
	void shouldAcceptPlaceCreationWithoutID() {
		// When
		FieldErrorCollector result = validator.validateCreate(validPlaceCreateDTO);
		// Then
		assertTrue(result.isValid());
	}

	/**
	 * Should accept place with optional fields
	 */
	@Test
	@DisplayName("Should accept place with optional fields")
	void shouldAcceptPlaceWithOptionalFields() {
		// When
		FieldErrorCollector result = validator.validateCreate(optionalFieldsPlaceCreateDTO);
		// Then
		assertTrue(result.isValid());
	}

	/**
	 * Should reject null place
	 */
	@Test
	@DisplayName("Should reject null place")
	void shouldRejectNullPlace() {
		// When
		FieldErrorCollector result = validator.validateCreate(null);
		// Then
		assertHasError(result, "object", ErrorCode.REQUIRED);
	}

	/**
	 * Should reject place with invalid fields
	 */
	@Test
	@DisplayName("Should reject place with invalid fields")
	void shouldRejectPlaceWithInvalidFields() {
		// When
		FieldErrorCollector result = validator.validateCreate(invalidPlaceCreateDTO);
		// Then
		assertHasError(result, "latitude", ErrorCode.OUT_OF_RANGE);
		assertHasError(result, "longitude", ErrorCode.OUT_OF_RANGE);
		assertHasError(result, "visibility", ErrorCode.REQUIRED);
		assertHasError(result, "type", ErrorCode.REQUIRED);
		assertHasError(result, "title", ErrorCode.REQUIRED);
		assertHasError(result, "description", ErrorCode.TOO_LONG);
		assertHasError(result, "openingHours", ErrorCode.REQUIRED);
	}

	/**
	 * Should reject place update with ID zero
	 */
	@Test
	@DisplayName("Should reject place update with ID zero")
	void shouldRejectPlaceUpdateWithIDZero() {
		// Given
		PlaceUpdateDTO place = getPlaceUpdateDTO(PlaceDTOPreset.DEFAULT, 0);
		// When
		FieldErrorCollector result = validator.validateUpdate(place);
		// Then
		assertHasError(result, "id", ErrorCode.OUT_OF_RANGE);
	}

	/**
	 * Should accept valid place update
	 */
	@Test
	@DisplayName("Should accept valid place update")
	void shouldAcceptValidPlaceUpdate() {
		// Given
		PlaceUpdateDTO place = getPlaceUpdateDTO(PlaceDTOPreset.DEFAULT, ID);
		// When
		FieldErrorCollector result = validator.validateUpdate(place);
		// Then
		assertTrue(result.isValid());
	}
}
