package fr.stp_ws.fixtures;

import java.sql.Timestamp;

import fr.stp_ws.domain.model.miscellaneous.EntityCategory;
import fr.stp_ws.domain.model.miscellaneous.EntityType;

/**
 * Test constants
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public final class TestConstants {

	// -------------------------------------------------------------------------
	// Miscellaneous
	// -------------------------------------------------------------------------

	public static final Integer ID = 1;
	public static final Integer OTHER_ID = 2;
	public static final Integer ANOTHER_ID = 10;
	public static final Integer NON_EXISTENT_ID = 999;
	public static final Integer INVALID_ID = -1;
	public static final Timestamp DATE = new Timestamp(1_780_308_000_000L);
	public static final Timestamp FUTURE_DATE = new Timestamp(4_115_530_800_000L);
	public static final String LOG_NAME = "error.log";
	public static final String ERROR_FIELD = "field";
	public static final String ERROR_CODE = "CODE";
	public static final String ERROR_MESSAGE = "message";

	// -------------------------------------------------------------------------
	// User
	// -------------------------------------------------------------------------

	public static final String NAME = "Alice";
	public static final String OTHER_NAME = "Bob";
	public static final String EMAIL = "address@domain.com";
	public static final String OTHER_EMAIL = "other_address@domain.com";
	public static final String SECRET = "p@ssw0rd-2026";
	public static final String REPOSITORY_PASSWORD = "test_password";
	public static final String UNKNOWN_USER = "Unknown user";
	public static final String INVALID_USER_NAME = "Al";
	public static final String INVALID_EMAIL = "invalid-email";

	// -------------------------------------------------------------------------
	// Tokens
	// -------------------------------------------------------------------------

	public static final String GOOGLE_TOKEN = "google-token-value";
	public static final String REFRESH_TOKEN = "refresh.token";
	public static final String STPT = "stpt.token";
	public static final String JWT = "jwt.token";

	// -------------------------------------------------------------------------
	// Place / Placelist
	// -------------------------------------------------------------------------

	public static final Double LATITUDE = 48.8566;
	public static final Double LONGITUDE = 2.3522;
	public static final Boolean VISIBILITY = true;
	public static final EntityCategory CATEGORY = EntityCategory.USER;
	public static final EntityType TYPE = EntityType.CULTURE;
	public static final String TITLE = "Tour Eiffel";
	public static final String DESCRIPTION = "The Eiffel Tower is a lattice tower on the Champ de Mars in Paris, France. It is named after the engineer Gustave Eiffel, whose company designed and built the tower from 1887 to 1889.";
	public static final String OPENING_HOURS = "9:45 - 22:30";
	public static final Double NEW_LATITUDE = 52.7640;
	public static final Double NEW_LONGITUDE = 4.8357;
	public static final Double OTHER_LATITUDE = 48.8570;
	public static final Double OTHER_LONGITUDE = 2.3530;
	public static final String OTHER_TITLE = "Other Title";
	public static final String UPDATED_TITLE = "Updated Title";
	public static final String NEW_DESCRIPTION = "New Description";
	public static final String NEW_PLACELIST_TITLE = "New Placelist";
	public static final String OTHER_PRIVATE_PLACELIST_TITLE = "Other Private Placelist";
	public static final String OTHER_DESCRIPTION = "Other Description";
	public static final String UPDATED_DESCRIPTION = "Updated Description";
	public static final String NEW_OPENING_HOURS = "09:00 - 18:00";
	public static final String OTHER_OPENING_HOURS = "09:30 - 19:00";
	public static final Integer TOTAL_PLACES = 2;
	public static final Double INVALID_LATITUDE = 100.0;
	public static final Double INVALID_LONGITUDE = -200.0;
	public static final String LONG_TITLE = "x".repeat(31);
	public static final String LONG_DESCRIPTION = "x".repeat(1001);

	// -------------------------------------------------------------------------
	// Comment
	// -------------------------------------------------------------------------

	public static final Integer TOTAL_COMMENTS = 5;
	public static final Float RATING = 4.5f;
	public static final String MESSAGE = "What a great place !";
	public static final String NEW_COMMENT_MESSAGE = "Message";
	public static final Float NEW_COMMENT_RATING = 4.0f;
	public static final Integer SINGLE_COUNT = 1;
	public static final Float INVALID_RATING = 5.2f;

	// -------------------------------------------------------------------------
	// Photo
	// -------------------------------------------------------------------------

	public static final Integer TOTAL_PHOTOS = 3;
	public static final String URL = "https://example.com/photo.jpg";
	public static final String INVALID_URL = "http://bad.com";
	public static final String LONG_PHOTO_DESCRIPTION = "x".repeat(501);

	// -------------------------------------------------------------------------
	// User limits
	// -------------------------------------------------------------------------

	public static final Integer USER_MAX_PLACES = 50;
	public static final Integer USER_MAX_PHOTOS_PER_PLACE = 5;
	public static final Integer USER_MAX_PLACELISTS = 5;
	public static final Integer USER_MAX_PLACES_PER_PLACELIST = 10;

	// -------------------------------------------------------------------------
	// Tourist limits
	// -------------------------------------------------------------------------

	public static final Integer TOURIST_MAX_PLACES = 500;
	public static final Integer TOURSIT_MAX_PHOTOS_PER_PLACE = 20;
	public static final Integer TOURIST_MAX_PLACELISTS = 20;
	public static final Integer TOURIST_MAX_PLACES_PER_PLACELIST = 100;

	/**
	 * Constructor
	 */
	private TestConstants() {
		super();
	}
}
