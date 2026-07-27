package fr.stp_ws.presentation.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Validation rules tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class ValidationRulesTest {

	/**
	 * Object validation
	 */
	@Nested
	@DisplayName("Object validation")
	class ObjectValidation {

		/**
		 * Should return VALID when object is present
		 */
		@Test
		@DisplayName("Should return VALID when object is present")
		void shouldReturnValidWhenObjectIsPresent() {
			// When & Then
			assertEquals(ValidationResult.VALID, ValidationRules.checkObject("value", true));
		}

		/**
		 * Should return VALID when object is null and not required
		 */
		@Test
		@DisplayName("Should return VALID when object is null and not required")
		void shouldReturnValidWhenObjectIsNullAndNotRequired() {
			// When & Then
			assertEquals(ValidationResult.VALID, ValidationRules.checkObject(null, false));
		}

		/**
		 * Should return REQUIRED when object is null and required
		 */
		@Test
		@DisplayName("Should return REQUIRED when object is null and required")
		void shouldReturnRequiredWhenObjectIsNullAndRequired() {
			// When & Then
			assertEquals(ValidationResult.REQUIRED, ValidationRules.checkObject(null, true));
		}

	}

	/**
	 * Integer validation
	 */
	@Nested
	@DisplayName("Integer validation")
	class IntegerValidation {

		/**
		 * Should return VALID for integer in default range
		 */
		@Test
		@DisplayName("Should return VALID for integer in default range")
		void shouldReturnValidForIntegerInDefaultRange() {
			// When & Then
			assertEquals(ValidationResult.VALID, ValidationRules.checkInteger(0));
			assertEquals(ValidationResult.VALID, ValidationRules.checkInteger(42));
		}

		/**
		 * Should return VALID when integer is null and not required
		 */
		@Test
		@DisplayName("Should return VALID when integer is null and not required")
		void shouldReturnValidWhenIntegerIsNullAndNotRequired() {
			// When & Then
			assertEquals(ValidationResult.VALID, ValidationRules.checkInteger(null, false));
		}

		/**
		 * Should return REQUIRED when integer is null and required
		 */
		@Test
		@DisplayName("Should return REQUIRED when integer is null and required")
		void shouldReturnRequiredWhenIntegerIsNullAndRequired() {
			// When & Then
			assertEquals(ValidationResult.REQUIRED, ValidationRules.checkInteger(null, true));
		}

		/**
		 * Should return OUT_OF_RANGE when integer is outside bounds
		 */
		@Test
		@DisplayName("Should return OUT_OF_RANGE when integer is outside bounds")
		void shouldReturnOutOfRangeWhenIntegerIsOutsideBounds() {
			// When & Then
			assertEquals(ValidationResult.OUT_OF_RANGE, ValidationRules.checkInteger(-1, true, 0, 10));
			assertEquals(ValidationResult.OUT_OF_RANGE, ValidationRules.checkInteger(11, 0, 10));
		}

		/**
		 * Should return INVALID_VALUE when integer bounds are invalid
		 */
		@Test
		@DisplayName("Should return INVALID_VALUE when integer bounds are invalid")
		void shouldReturnInvalidValueWhenIntegerBoundsAreInvalid() {
			// When & Then
			assertEquals(ValidationResult.INVALID_VALUE, ValidationRules.checkInteger(5, true, 10, 0));
		}
	}

	/**
	 * Float validation
	 */
	@Nested
	@DisplayName("Float validation")
	class FloatValidation {

		/**
		 * Should return VALID for float in range
		 */
		@Test
		@DisplayName("Should return VALID for float in range")
		void shouldReturnValidForFloatInRange() {
			// When & Then
			assertEquals(ValidationResult.VALID, ValidationRules.checkFloat(2.5f, true, 0f, 5f));
		}

		/**
		 * Should return VALID when float is null and not required
		 */
		@Test
		@DisplayName("Should return VALID when float is null and not required")
		void shouldReturnValidWhenFloatIsNullAndNotRequired() {
			// When & Then
			assertEquals(ValidationResult.VALID, ValidationRules.checkFloat(null, false));
		}

		/**
		 * Should return REQUIRED when float is null and required
		 */
		@Test
		@DisplayName("Should return REQUIRED when float is null and required")
		void shouldReturnRequiredWhenFloatIsNullAndRequired() {
			// When & Then
			assertEquals(ValidationResult.REQUIRED, ValidationRules.checkFloat(null, true));
		}

		/**
		 * Should return OUT_OF_RANGE when float is outside bounds
		 */
		@Test
		@DisplayName("Should return OUT_OF_RANGE when float is outside bounds")
		void shouldReturnOutOfRangeWhenFloatIsOutsideBounds() {
			// When & Then
			assertEquals(ValidationResult.OUT_OF_RANGE, ValidationRules.checkFloat(6f, true, 0f, 5f));
		}

		/**
		 * Should return INVALID_VALUE for NaN or infinite float
		 */
		@Test
		@DisplayName("Should return INVALID_VALUE for NaN or infinite float")
		void shouldReturnInvalidValueForNaNOrInfiniteFloat() {
			// When & Then
			assertEquals(ValidationResult.INVALID_VALUE, ValidationRules.checkFloat(Float.NaN, true, 0f, 5f));
			assertEquals(ValidationResult.INVALID_VALUE,
					ValidationRules.checkFloat(Float.POSITIVE_INFINITY, true, 0f, 5f));
		}
	}

	/**
	 * Double validation
	 */
	@Nested
	@DisplayName("Double validation")
	class DoubleValidation {

		/**
		 * Should return VALID for double in geographic range
		 */
		@Test
		@DisplayName("Should return VALID for double in geographic range")
		void shouldReturnValidForDoubleInGeographicRange() {
			// When & Then
			assertEquals(ValidationResult.VALID, ValidationRules.checkDouble(48.8566, true, -90.0, 90.0));
		}

		/**
		 * Should return REQUIRED when double is null and required
		 */
		@Test
		@DisplayName("Should return VALID when double is null and not required")
		void shouldReturnValidWhenDoubleIsNullAndNotRequired() {
			// When & Then
			assertEquals(ValidationResult.VALID, ValidationRules.checkDouble(null, false, -90.0, 90.0));
		}

		/**
		 * Should return OUT_OF_RANGE when double is outside bounds
		 */
		@Test
		@DisplayName("Should return OUT_OF_RANGE when double is outside bounds")
		void shouldReturnOutOfRangeWhenDoubleIsOutsideBounds() {
			// When & Then
			assertEquals(ValidationResult.OUT_OF_RANGE, ValidationRules.checkDouble(91.0, true, -90.0, 90.0));
		}

		/**
		 * Should return INVALID_VALUE for NaN or infinite double
		 */
		@Test
		@DisplayName("Should return INVALID_VALUE for NaN or infinite double")
		void shouldReturnInvalidValueForNaNOrInfiniteDouble() {
			// When & Then
			assertEquals(ValidationResult.INVALID_VALUE, ValidationRules.checkDouble(Double.NaN, true, -90.0, 90.0));
			assertEquals(ValidationResult.INVALID_VALUE,
					ValidationRules.checkDouble(Double.NEGATIVE_INFINITY, true, -180.0, 180.0));
		}
	}

	/**
	 * String validation
	 */
	@Nested
	@DisplayName("String validation")
	class StringValidation {

		/**
		 * Should return VALID for string within default bounds
		 */
		@Test
		@DisplayName("Should return VALID for string within default bounds")
		void shouldReturnValidForStringWithinDefaultBounds() {
			// When & Then
			assertEquals(ValidationResult.VALID, ValidationRules.checkString("hello"));
		}

		/**
		 * Should return VALID when string is null or blank and not required
		 */
		@Test
		@DisplayName("Should return VALID when string is blank and not required")
		void shouldReturnValidWhenStringIsBlankAndNotRequired() {
			// When & Then
			assertEquals(ValidationResult.VALID, ValidationRules.checkString(null, false, 0, 100));
			assertEquals(ValidationResult.VALID, ValidationRules.checkString("   ", false, 0, 100));
		}

		/**
		 * Should return VALID when string matches pattern
		 */
		@Test
		@DisplayName("Should return VALID when string matches pattern")
		void shouldReturnValidWhenStringMatchesPattern() {
			// When & Then
			assertEquals(ValidationResult.VALID,
					ValidationRules.checkString("user@example.com", true, 1, 100, ".+@.+\\..+"));
		}

		/**
		 * Should return REQUIRED when string is null or blank and required
		 */
		@Test
		@DisplayName("Should return REQUIRED when string is null or blank and required")
		void shouldReturnRequiredWhenStringIsNullOrBlankAndRequired() {
			// When & Then
			assertEquals(ValidationResult.REQUIRED, ValidationRules.checkString(null, true));
			assertEquals(ValidationResult.REQUIRED, ValidationRules.checkString("   ", true));
		}

		/**
		 * Should return TOO_SHORT when string is below minimum length
		 */
		@Test
		@DisplayName("Should return TOO_SHORT when string is below minimum length")
		void shouldReturnTooShortWhenStringIsBelowMinimumLength() {
			// When & Then
			assertEquals(ValidationResult.TOO_SHORT, ValidationRules.checkString("ab", true, 3, 10, null));
		}

		/**
		 * Should return TOO_LONG when string exceeds maximum length
		 */
		@Test
		@DisplayName("Should return TOO_LONG when string exceeds maximum length")
		void shouldReturnTooLongWhenStringExceedsMaximumLength() {
			// When & Then
			assertEquals(ValidationResult.TOO_LONG, ValidationRules.checkString("abcdefghijk", true, 1, 10, null));
		}

		/**
		 * Should return INVALID_FORMAT when string does not match pattern
		 */
		@Test
		@DisplayName("Should return INVALID_FORMAT when string does not match pattern")
		void shouldReturnInvalidFormatWhenStringDoesNotMatchPattern() {
			// When & Then
			assertEquals(ValidationResult.INVALID_FORMAT,
					ValidationRules.checkString("invalid-email", true, 1, 100, ".+@.+\\..+"));
		}

		/**
		 * Should return INVALID_VALUE when string bounds are invalid
		 */
		@Test
		@DisplayName("Should return INVALID_VALUE when string bounds are invalid")
		void shouldReturnInvalidValueWhenStringBoundsAreInvalid() {
			// When & Then
			assertEquals(ValidationResult.INVALID_VALUE, ValidationRules.checkString("value", true, 10, 5, null));
		}
	}
}
