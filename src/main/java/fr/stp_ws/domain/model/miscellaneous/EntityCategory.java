package fr.stp_ws.domain.model.miscellaneous;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Entity category enumeration
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public enum EntityCategory {

	// All entity categories
	ALL("all"),

	// Entities owned by a tourist office
	TOURIST("tourist"),

	// Entities owned by a standard user
	USER("user");

	private final String value;

	/**
	 * Constructor
	 *
	 * @param value String
	 */
	private EntityCategory(String value) {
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
	 * Get category from value
	 *
	 * @param value String
	 * @return EntityCategory
	 */
	@JsonCreator
	public static EntityCategory fromValue(String value) {
		EntityCategory category = EntityCategory.ALL;
		if (value != null && !value.trim().isEmpty()) {
			for (EntityCategory foundCategory : EntityCategory.values()) {
				if (foundCategory.value.equalsIgnoreCase(value)) {
					category = foundCategory;
					break;
				}
			}
		}
		return category;
	}
}
