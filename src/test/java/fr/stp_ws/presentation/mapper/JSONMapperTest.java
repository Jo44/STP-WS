package fr.stp_ws.presentation.mapper;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;

/**
 * JSON mapper tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class JSONMapperTest {

	/**
	 * Should return same mapper instance for every context
	 */
	@Test
	@DisplayName("Should return same mapper instance for every context")
	void shouldReturnSameMapperInstanceForEveryContext() {
		// Given
		JSONMapper jsonMapper = new JSONMapper();
		// When
		ObjectMapper objectMapperA = jsonMapper.getContext(String.class);
		ObjectMapper objectMapperB = jsonMapper.getContext(Integer.class);
		// Then
		assertNotNull(objectMapperA);
		assertSame(objectMapperA, objectMapperB);
	}

	/**
	 * Should configure timestamp serialization and deserialization flags
	 */
	@Test
	@DisplayName("Should configure timestamp serialization and deserialization flags")
	void shouldConfigureTimestampSerializationAndDeserializationFlags() {
		// Given
		JSONMapper jsonMapper = new JSONMapper();
		ObjectMapper objectMapper = jsonMapper.getContext(Object.class);
		// When & Then
		assertNotNull(objectMapper);
		assertTrue(objectMapper.isEnabled(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS));
		assertFalse(objectMapper.isEnabled(SerializationFeature.WRITE_DATE_TIMESTAMPS_AS_NANOSECONDS));
		assertFalse(objectMapper.isEnabled(DeserializationFeature.READ_DATE_TIMESTAMPS_AS_NANOSECONDS));
		assertFalse(objectMapper.isEnabled(DeserializationFeature.ADJUST_DATES_TO_CONTEXT_TIME_ZONE));
	}

	/**
	 * Should deserialize entity enum values used by the API
	 */
	@Test
	@DisplayName("Should deserialize entity enum values used by the API")
	void shouldDeserializeEntityEnumValues() throws Exception {
		// Given
		ObjectMapper objectMapper = new JSONMapper().getContext(Object.class);
		// When
		EntityCategory category = objectMapper.readValue("\"tourist\"", EntityCategory.class);
		EntityType type = objectMapper.readValue("\"eat\"", EntityType.class);
		// Then
		assertEquals(EntityCategory.TOURIST, category);
		assertEquals(EntityType.EAT, type);
	}
}
