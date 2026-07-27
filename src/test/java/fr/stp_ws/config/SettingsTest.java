package fr.stp_ws.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Settings tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class SettingsTest {

	private Settings settings;

	/**
	 * Set up test fixtures
	 */
	@BeforeEach
	void setUp() {
		settings = new Settings();
	}

	/**
	 * String retrieval tests
	 */
	@Nested
	@DisplayName("String retrieval tests")
	class StringSettingsTests {

		/**
		 * Should retrieve an existing string
		 */
		@Test
		@DisplayName("Should retrieve an existing string")
		void shouldRetrieveAnExistingString() {
			// Given
			String key = "smtp.hostname";
			// When
			String value = settings.getString(key);
			// Then
			assertEquals("smtp.yopmail.com", value);
		}

		/**
		 * Should return null for a non-existent key
		 */
		@Test
		@DisplayName("Should return null for a non-existent key")
		void shouldReturnNullForANonExistentKey() {
			// Given
			String key = "non.existent.key";
			// When
			String value = settings.getString(key);
			// Then
			assertNull(value);
		}
	}

	/**
	 * Integer retrieval tests
	 */
	@Nested
	@DisplayName("Integer retrieval tests")
	class IntegerSettingsTests {

		/**
		 * Should retrieve an existing integer
		 */
		@Test
		@DisplayName("Should retrieve an existing integer")
		void shouldRetrieveAnExistingInteger() {
			// Given
			String key = "smtp.port";
			// When
			int value = settings.getInt(key);
			// Then
			assertEquals(587, value);
		}

		/**
		 * Should throw exception when key does not exist
		 */
		@Test
		@DisplayName("Should throw exception when key does not exist")
		void shouldThrowExceptionWhenKeyDoesNotExist() {
			// Given
			String key = "non.existent.key";
			// When & Then
			NumberFormatException nfex = assertThrows(NumberFormatException.class, () -> settings.getInt(key));
			assertNotNull(nfex.getMessage());
		}

		/**
		 * Should throw exception when value is non-numeric
		 */
		@Test
		@DisplayName("Should throw exception when value is non-numeric")
		void shouldThrowExceptionWhenValueIsNonNumeric() {
			// Given
			String key = "smtp.hostname";
			// When & Then
			NumberFormatException nfex = assertThrows(NumberFormatException.class, () -> settings.getInt(key));
			assertNotNull(nfex.getMessage());
		}
	}

	/**
	 * Boolean retrieval tests
	 */
	@Nested
	@DisplayName("Boolean retrieval tests")
	class BooleanSettingsTests {

		/**
		 * Should retrieve a true boolean
		 */
		@Test
		@DisplayName("Should retrieve a true boolean")
		void shouldRetrieveATrueBoolean() {
			// Given
			String key = "smtp.ssl";
			// When
			boolean value = settings.getBoolean(key);
			// Then
			assertTrue(value);
		}

		/**
		 * Should return false for a non-existent key
		 */
		@Test
		@DisplayName("Should return false for a non-existent key")
		void shouldReturnFalseForANonExistentKey() {
			// Given
			String key = "non.existent.key";
			// When
			boolean value = settings.getBoolean(key);
			// Then
			assertFalse(value);
		}

		/**
		 * Should return false for a non-boolean value
		 */
		@Test
		@DisplayName("Should return false for a non-boolean value")
		void shouldReturnFalseForANonBooleanValue() {
			// Given
			String key = "smtp.hostname";
			// When
			boolean value = settings.getBoolean(key);
			// Then
			assertFalse(value);
		}
	}
}
