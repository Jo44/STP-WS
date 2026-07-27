package fr.stp_ws.presentation.validation.validator;

import static fr.stp_ws.fixtures.TestFixtures.getPlacelistCreateDTO;
import static fr.stp_ws.fixtures.TestFixtures.getPlacelistUpdateDTO;
import static fr.stp_ws.fixtures.TestConstants.ID;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.stp_ws.domain.model.dto.resource.request.PlacelistCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistUpdateDTO;
import fr.stp_ws.fixtures.preset.PlacelistDTOPreset;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;

/**
 * Placelist validator tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class PlacelistValidatorTest {

	private PlacelistValidator validator;
	private final PlacelistCreateDTO validPlacelistCreateDTO;
	private final PlacelistCreateDTO optionalFieldsPlacelistCreateDTO;
	private final PlacelistCreateDTO invalidPlacelistCreateDTO;

	/**
	 * Constructor
	 */
	public PlacelistValidatorTest() {
		// Initialize test fixtures
		validPlacelistCreateDTO = getPlacelistCreateDTO(PlacelistDTOPreset.DEFAULT);
		optionalFieldsPlacelistCreateDTO = getPlacelistCreateDTO(PlacelistDTOPreset.OPTIONAL_FIELDS);
		invalidPlacelistCreateDTO = getPlacelistCreateDTO(PlacelistDTOPreset.INVALID);
	}

	/**
	 * Set up system under test
	 */
	@BeforeEach
	void setUp() {
		validator = new PlacelistValidator();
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
	 * Should accept placelist creation without an ID
	 */
	@Test
	@DisplayName("Should accept placelist creation without an ID")
	void shouldAcceptPlacelistCreationWithoutID() {
		// When
		FieldErrorCollector result = validator.validateCreate(validPlacelistCreateDTO);
		// Then
		assertTrue(result.isValid());
	}

	/**
	 * Should accept placelist with optional fields
	 */
	@Test
	@DisplayName("Should accept placelist with optional fields")
	void shouldAcceptPlacelistWithOptionalFields() {
		// When
		FieldErrorCollector result = validator.validateCreate(optionalFieldsPlacelistCreateDTO);
		// Then
		assertTrue(result.isValid());
	}

	/**
	 * Should reject null placelist
	 */
	@Test
	@DisplayName("Should reject null placelist")
	void shouldRejectNullPlacelist() {
		// When
		FieldErrorCollector result = validator.validateCreate(null);
		// Then
		assertHasError(result, "object", ErrorCode.REQUIRED);
	}

	/**
	 * Should reject placelist with invalid fields
	 */
	@Test
	@DisplayName("Should reject placelist with invalid fields")
	void shouldRejectPlacelistWithInvalidFields() {
		// When
		FieldErrorCollector result = validator.validateCreate(invalidPlacelistCreateDTO);
		// Then
		assertHasError(result, "visibility", ErrorCode.REQUIRED);
		assertHasError(result, "type", ErrorCode.REQUIRED);
		assertHasError(result, "title", ErrorCode.TOO_LONG);
		assertHasError(result, "description", ErrorCode.TOO_LONG);
	}

	/**
	 * Should reject placelist update with ID zero
	 */
	@Test
	@DisplayName("Should reject placelist update with ID zero")
	void shouldRejectPlacelistUpdateWithIDZero() {
		// Given
		PlacelistUpdateDTO placelist = getPlacelistUpdateDTO(PlacelistDTOPreset.DEFAULT, 0);
		// When
		FieldErrorCollector result = validator.validateUpdate(placelist);
		// Then
		assertHasError(result, "id", ErrorCode.OUT_OF_RANGE);
	}

	/**
	 * Should accept valid placelist update
	 */
	@Test
	@DisplayName("Should accept valid placelist update")
	void shouldAcceptValidPlacelistUpdate() {
		// Given
		PlacelistUpdateDTO placelist = getPlacelistUpdateDTO(PlacelistDTOPreset.DEFAULT, ID);
		// When
		FieldErrorCollector result = validator.validateUpdate(placelist);
		// Then
		assertTrue(result.isValid());
	}
}
