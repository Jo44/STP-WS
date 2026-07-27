package fr.stp_ws.presentation.validation.validator;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.error.FieldErrorCollector;

/**
 * Parameter validator tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class ParameterValidatorTest {

	private ParameterValidator validator;

	/**
	 * Set up test fixtures
	 */
	@BeforeEach
	void setUp() {
		validator = new ParameterValidator();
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
	 * ID validation
	 */
	@Nested
	@DisplayName("ID validation")
	class IdValidation {

		/**
		 * Should accept valid ID
		 */
		@Test
		@DisplayName("Should accept valid ID")
		void shouldAcceptValidId() {
			// When
			FieldErrorCollector result = validator.validateID(42);
			// Then
			assertTrue(result.isValid());
		}

		/**
		 * Should reject null ID
		 */
		@Test
		@DisplayName("Should reject null ID")
		void shouldRejectNullId() {
			// When
			FieldErrorCollector result = validator.validateID(null);
			// Then
			assertHasError(result, "id", ErrorCode.REQUIRED);
		}

		/**
		 * Should reject negative ID
		 */
		@Test
		@DisplayName("Should reject negative ID")
		void shouldRejectNegativeId() {
			// When
			FieldErrorCollector result = validator.validateID(-1);
			// Then
			assertHasError(result, "id", ErrorCode.OUT_OF_RANGE);
		}

		/**
		 * Should reject zero ID
		 */
		@Test
		@DisplayName("Should reject zero ID")
		void shouldRejectZeroId() {
			// When
			FieldErrorCollector result = validator.validateID(0);
			// Then
			assertHasError(result, "id", ErrorCode.OUT_OF_RANGE);
		}
	}

	/**
	 * Area search validation
	 */
	@Nested
	@DisplayName("Area search validation")
	class AreaSearchValidation {

		/**
		 * Should accept valid search area
		 */
		@Test
		@DisplayName("Should accept valid search area")
		void shouldAcceptValidSearchArea() {
			// When
			FieldErrorCollector result = validator.validateAreaSearch(48.0, 49.0, 2.0, 3.0);
			// Then
			assertTrue(result.isValid());
		}

		/**
		 * Should reject invalid latitude
		 */
		@Test
		@DisplayName("Should reject invalid latitude")
		void shouldRejectInvalidLatitude() {
			// When
			FieldErrorCollector result = validator.validateAreaSearch(91.0, 49.0, 2.0, 3.0);
			// Then
			assertHasError(result, "latitude", ErrorCode.OUT_OF_RANGE);
		}

		/**
		 * Should reject invalid longitude
		 */
		@Test
		@DisplayName("Should reject invalid longitude")
		void shouldRejectInvalidLongitude() {
			// When
			FieldErrorCollector result = validator.validateAreaSearch(48.0, 49.0, -181.0, 3.0);
			// Then
			assertHasError(result, "longitude", ErrorCode.OUT_OF_RANGE);
		}

		/**
		 * Should reject null coordinates
		 */
		@Test
		@DisplayName("Should reject null coordinates")
		void shouldRejectNullCoordinates() {
			// When
			FieldErrorCollector result = validator.validateAreaSearch(null, null, null, null);
			// Then
			assertHasError(result, "latitude", ErrorCode.REQUIRED);
			assertHasError(result, "longitude", ErrorCode.REQUIRED);
		}

		/**
		 * Should reject reversed area bounds
		 */
		@Test
		@DisplayName("Should reject reversed area bounds")
		void shouldRejectReversedAreaBounds() {
			// When
			FieldErrorCollector result = validator.validateAreaSearch(49.0, 48.0, 3.0, 2.0);
			// Then
			assertHasError(result, "area", ErrorCode.INVALID_VALUE);
		}
	}

	/**
	 * Entity filter validation
	 */
	@Nested
	@DisplayName("Entity filter validation")
	class EntityFilterValidation {

		/**
		 * Should accept valid entity filters
		 */
		@Test
		@DisplayName("Should accept valid entity filters")
		void shouldAcceptValidEntityFilters() {
			// When
			FieldErrorCollector result = validator.validateEntityFilters("user", "eat");
			// Then
			assertTrue(result.isValid());
		}

		/**
		 * Should accept unknown entity filters as all
		 */
		@Test
		@DisplayName("Should accept unknown entity filters as all")
		void shouldAcceptUnknownEntityFiltersAsAll() {
			// When
			FieldErrorCollector result = validator.validateEntityFilters("unknown", "invalid");
			// Then
			assertTrue(result.isValid());
		}
	}
}
