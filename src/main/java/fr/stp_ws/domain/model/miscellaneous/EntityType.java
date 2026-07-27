package fr.stp_ws.domain.model.miscellaneous;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Entity type enumeration
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public enum EntityType {

	// All entity types
	ALL("all"),

	// Relaxation-related entities
	CHILL("chill"),

	// Culture-related entities
	CULTURE("culture"),

	// Drink-related entities
	DRINK("drink"),

	// Food-related entities
	EAT("eat"),

	// Family-related entities
	FAMILY("family"),

	// Nature-related entities
	NATURE("nature"),

	// Sport-related entities
	SPORT("sport");

	private final String value;

	/**
	 * Constructor
	 *
	 * @param value String
	 */
	private EntityType(String value) {
		this.value = value;
	}

	/**
	 * Get value
	 *
	 * @return String
	 */
	@JsonValue
	public String getValue() {
		return value;
	}

	/**
	 * Get type from value
	 *
	 * @param value String
	 * @return EntityType
	 */
	@JsonCreator
	public static EntityType fromValue(String value) {
		EntityType type = EntityType.ALL;
		if (value != null && !value.trim().isEmpty()) {
			for (EntityType foundType : EntityType.values()) {
				if (foundType.value.equalsIgnoreCase(value)) {
					type = foundType;
					break;
				}
			}
		}
		return type;
	}
}
