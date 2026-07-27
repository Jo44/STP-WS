package fr.stp_ws.fixtures;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.mindrot.jbcrypt.BCrypt;

import fr.stp_ws.application.config.ILimitsProvider;
import fr.stp_ws.data.model.Comment;
import fr.stp_ws.data.model.CommentPlace;
import fr.stp_ws.data.model.CommentPlacelist;
import fr.stp_ws.data.model.Entity;
import fr.stp_ws.data.model.Photo;
import fr.stp_ws.data.model.Place;
import fr.stp_ws.data.model.PlaceTourist;
import fr.stp_ws.data.model.PlaceUser;
import fr.stp_ws.data.model.Placelist;
import fr.stp_ws.data.model.PlacelistTourist;
import fr.stp_ws.data.model.PlacelistUser;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.auth.request.LogInDTO;
import fr.stp_ws.domain.model.dto.auth.request.SignUpDTO;
import fr.stp_ws.domain.model.dto.auth.request.TokenDTO;
import fr.stp_ws.domain.model.dto.auth.response.UserDTO;
import fr.stp_ws.domain.model.dto.resource.request.CommentCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.CommentDeleteDTO;
import fr.stp_ws.domain.model.dto.resource.request.PhotoCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PhotoDeleteDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlaceCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlaceUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistCreateDTO;
import fr.stp_ws.domain.model.dto.resource.request.PlacelistUpdateDTO;
import fr.stp_ws.domain.model.dto.resource.response.CommentDTO;
import fr.stp_ws.domain.model.dto.resource.response.CountDTO;
import fr.stp_ws.domain.model.dto.resource.response.PhotoDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlaceDTO;
import fr.stp_ws.domain.model.dto.resource.response.PlacelistDTO;
import fr.stp_ws.fixtures.preset.CommentDTOPreset;
import fr.stp_ws.fixtures.preset.CommentPreset;
import fr.stp_ws.fixtures.preset.LogInDTOPreset;
import fr.stp_ws.fixtures.preset.PhotoDTOPreset;
import fr.stp_ws.fixtures.preset.PhotoPreset;
import fr.stp_ws.fixtures.preset.PlaceDTOPreset;
import fr.stp_ws.fixtures.preset.PlacePreset;
import fr.stp_ws.fixtures.preset.PlacelistDTOPreset;
import fr.stp_ws.fixtures.preset.PlacelistPreset;
import fr.stp_ws.fixtures.preset.SignUpDTOPreset;
import fr.stp_ws.fixtures.preset.TokenDTOPreset;
import fr.stp_ws.fixtures.preset.UserDTOPreset;
import fr.stp_ws.fixtures.preset.UserPreset;

/**
 * Test fixtures
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public final class TestFixtures {

	/**
	 * Constructor
	 */
	private TestFixtures() {
		super();
	}

	// Entities

	/**
	 * Get user test entity
	 *
	 * @param preset UserPreset
	 * @return User
	 */
	public static User getUser(UserPreset preset) {
		User user = null;
		// Get user based on preset
		switch (preset) {
			// User (email and password)
			case DEFAULT -> {
				user = new User(TestConstants.ID, TestConstants.NAME, TestConstants.EMAIL, false, false,
						TestConstants.SECRET, TestConstants.REFRESH_TOKEN, TestConstants.FUTURE_DATE,
						TestConstants.DATE, TestConstants.DATE, new ArrayList<>(), new ArrayList<>(),
						new ArrayList<>());
				break;
			}
			// User (Google)
			case GOOGLE -> {
				user = new User(TestConstants.ID, TestConstants.NAME, TestConstants.EMAIL, false, true,
						TestConstants.SECRET, TestConstants.REFRESH_TOKEN, TestConstants.FUTURE_DATE,
						TestConstants.DATE, TestConstants.DATE, new ArrayList<>(), new ArrayList<>(),
						new ArrayList<>());
				break;
			}
			// Tourist office
			case TOURIST -> {
				user = new User(TestConstants.ID, TestConstants.NAME, TestConstants.EMAIL, true, false,
						TestConstants.SECRET, TestConstants.REFRESH_TOKEN, TestConstants.FUTURE_DATE,
						TestConstants.DATE, TestConstants.DATE, new ArrayList<>(), new ArrayList<>(),
						new ArrayList<>());
				break;
			}
			// Another user
			case OTHER -> {
				user = new User(TestConstants.OTHER_ID, TestConstants.OTHER_NAME, TestConstants.OTHER_EMAIL, false,
						false, TestConstants.SECRET, TestConstants.REFRESH_TOKEN, TestConstants.FUTURE_DATE,
						TestConstants.DATE, TestConstants.DATE, new ArrayList<>(), new ArrayList<>(),
						new ArrayList<>());
				break;
			}
			// Transient user
			case TRANSIENT -> {
				user = new User(null, TestConstants.NAME, TestConstants.EMAIL, false, false, TestConstants.SECRET,
						TestConstants.REFRESH_TOKEN, TestConstants.FUTURE_DATE, TestConstants.DATE, TestConstants.DATE,
						new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Transient other user
			case OTHER_TRANSIENT -> {
				user = new User(null, TestConstants.OTHER_NAME, TestConstants.OTHER_EMAIL, false, false,
						TestConstants.SECRET, TestConstants.REFRESH_TOKEN, TestConstants.FUTURE_DATE,
						TestConstants.DATE, TestConstants.DATE, new ArrayList<>(), new ArrayList<>(),
						new ArrayList<>());
				break;
			}
			// Transient user with a BCrypt secret
			case BCRYPT -> {
				user = new User(null, TestConstants.NAME, TestConstants.EMAIL, false, false,
						BCrypt.hashpw(TestConstants.REPOSITORY_PASSWORD, BCrypt.gensalt()), TestConstants.REFRESH_TOKEN,
						TestConstants.FUTURE_DATE, TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Others
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return user;
	}

	/**
	 * Get place test entity
	 *
	 * @param preset PlacePreset
	 * @param owner  User
	 * @return Place
	 */
	public static Place getPlace(PlacePreset preset, User owner) {
		Place place = null;
		// Get place based on preset
		switch (preset) {
			// User place
			case DEFAULT -> {
				place = new PlaceUser(TestConstants.ID, TestConstants.LATITUDE, TestConstants.LONGITUDE, owner, true,
						TestConstants.TYPE, 0, TestConstants.RATING, 0, TestConstants.TITLE, TestConstants.DESCRIPTION,
						TestConstants.OPENING_HOURS, TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Full place
			case FULL -> {
				place = new PlaceUser(TestConstants.ID, TestConstants.LATITUDE, TestConstants.LONGITUDE, owner, true,
						TestConstants.TYPE, TestConstants.TOTAL_COMMENTS, TestConstants.RATING,
						TestConstants.TOTAL_PHOTOS, TestConstants.TITLE, TestConstants.DESCRIPTION,
						TestConstants.OPENING_HOURS, TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>(), new ArrayList<>());
				// Add comments
				List<CommentPlace> comments = new ArrayList<>();
				for (int i = 0; i < TestConstants.TOTAL_COMMENTS; i++) {
					comments.add((CommentPlace) getComment(CommentPreset.PLACE, owner, place));
				}
				place.setComments(comments);
				// Add photos
				List<Photo> photos = new ArrayList<>();
				for (int i = 0; i < TestConstants.TOTAL_PHOTOS; i++) {
					photos.add(getPhoto(PhotoPreset.DEFAULT, place));
				}
				place.setPhotos(photos);
				break;
			}
			// Invisible place
			case INVISIBLE -> {
				place = new PlaceUser(TestConstants.ID, TestConstants.LATITUDE, TestConstants.LONGITUDE, owner, false,
						TestConstants.TYPE, 0, TestConstants.RATING, 0, TestConstants.TITLE, TestConstants.DESCRIPTION,
						TestConstants.OPENING_HOURS, TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Tourist office place
			case TOURIST -> {
				place = new PlaceTourist(TestConstants.ID, TestConstants.LATITUDE, TestConstants.LONGITUDE, owner, true,
						TestConstants.TYPE, 0, TestConstants.RATING, 0, TestConstants.TITLE, TestConstants.DESCRIPTION,
						TestConstants.OPENING_HOURS, TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>(), new ArrayList<>());
				break;
			}
			// New place
			case NEW -> {
				place = new PlaceUser(null, TestConstants.NEW_LATITUDE, TestConstants.NEW_LONGITUDE, owner, true,
						TestConstants.TYPE, 0, TestConstants.RATING, 0, TestConstants.TITLE, TestConstants.DESCRIPTION,
						TestConstants.NEW_OPENING_HOURS, TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Private place owned by another user
			case PRIVATE -> {
				place = new PlaceUser(null, TestConstants.OTHER_LATITUDE, TestConstants.OTHER_LONGITUDE, owner, false,
						TestConstants.TYPE, 0, TestConstants.RATING, 0, TestConstants.OTHER_TITLE,
						TestConstants.OTHER_DESCRIPTION, TestConstants.OTHER_OPENING_HOURS, TestConstants.DATE,
						TestConstants.DATE, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Place with one comment
			case WITH_ONE_COMMENT -> {
				place = new PlaceUser(null, TestConstants.LATITUDE, TestConstants.LONGITUDE, owner, true,
						TestConstants.TYPE, TestConstants.SINGLE_COUNT, TestConstants.RATING, 0, TestConstants.TITLE,
						TestConstants.DESCRIPTION, TestConstants.OPENING_HOURS, TestConstants.DATE, TestConstants.DATE,
						new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Transient place
			case TRANSIENT -> {
				place = new PlaceUser(null, TestConstants.LATITUDE, TestConstants.LONGITUDE, owner, true,
						TestConstants.TYPE, 0, TestConstants.RATING, 0, TestConstants.TITLE, TestConstants.DESCRIPTION,
						TestConstants.OPENING_HOURS, TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Non-existent place
			case NON_EXISTENT -> {
				place = new PlaceUser(TestConstants.NON_EXISTENT_ID, TestConstants.LATITUDE, TestConstants.LONGITUDE,
						owner, true, TestConstants.TYPE, 0, TestConstants.RATING, 0, TestConstants.TITLE,
						TestConstants.DESCRIPTION, TestConstants.OPENING_HOURS, TestConstants.DATE, TestConstants.DATE,
						new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Others
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return place;
	}

	/**
	 * Get list places test entities
	 * 
	 * @param preset PlacePreset
	 * @param owner  User
	 * @param count  int
	 * @return List<Place>
	 */
	public static List<Place> getPlaces(PlacePreset preset, User owner, int count) {
		List<Place> places = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			Place place = getPlace(preset, owner);
			place.setId(11 + i);
			place.setCreationDate(Timestamp.valueOf("2026-01-" + (11 + i) + " 00:00:00.000"));
			places.add(place);
		}
		return places;
	}

	/**
	 * Get placelist test entity
	 *
	 * @param preset PlacelistPreset
	 * @param owner  User
	 * @return Placelist
	 */
	public static Placelist getPlacelist(PlacelistPreset preset, User owner) {
		Placelist placelist = null;
		// Get placelist based on preset
		switch (preset) {
			// User placelist
			case DEFAULT -> {
				placelist = new PlacelistUser(TestConstants.ID, owner, true, TestConstants.TYPE, 0,
						TestConstants.RATING, 0, TestConstants.TITLE, TestConstants.DESCRIPTION, TestConstants.DATE,
						TestConstants.DATE, new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Full placelist
			case FULL -> {
				placelist = new PlacelistUser(TestConstants.ID, owner, true, TestConstants.TYPE,
						TestConstants.TOTAL_COMMENTS, TestConstants.RATING, TestConstants.TOTAL_PLACES,
						TestConstants.TITLE, TestConstants.DESCRIPTION, TestConstants.DATE, TestConstants.DATE,
						new ArrayList<>(), new ArrayList<>());
				// Add comments
				List<CommentPlacelist> comments = new ArrayList<>();
				for (int i = 0; i < TestConstants.TOTAL_COMMENTS; i++) {
					comments.add((CommentPlacelist) getComment(CommentPreset.PLACELIST, owner, placelist));
				}
				placelist.setComments(comments);
				// Add places
				List<Place> places = new ArrayList<>();
				for (int i = 0; i < TestConstants.TOTAL_PLACES; i++) {
					places.add(getPlace(PlacePreset.DEFAULT, owner));
				}
				placelist.setPlaces(places);
				break;
			}
			// Invisible placelist
			case INVISIBLE -> {
				placelist = new PlacelistUser(TestConstants.ID, owner, false, TestConstants.TYPE, 0,
						TestConstants.RATING, 0, TestConstants.TITLE, TestConstants.DESCRIPTION, TestConstants.DATE,
						TestConstants.DATE, new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Tourist office placelist
			case TOURIST -> {
				placelist = new PlacelistTourist(TestConstants.ID, owner, true, TestConstants.TYPE, 0,
						TestConstants.RATING, 0, TestConstants.TITLE, TestConstants.DESCRIPTION, TestConstants.DATE,
						TestConstants.DATE, new ArrayList<>(), new ArrayList<>());
				break;
			}
			// New placelist
			case NEW -> {
				placelist = new PlacelistUser(null, owner, true, TestConstants.TYPE, 0, TestConstants.RATING, 0,
						TestConstants.NEW_PLACELIST_TITLE, TestConstants.NEW_DESCRIPTION, TestConstants.DATE,
						TestConstants.DATE, new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Private placelist owned by another user
			case PRIVATE -> {
				placelist = new PlacelistUser(null, owner, false, TestConstants.TYPE, 0, TestConstants.RATING, 0,
						TestConstants.OTHER_PRIVATE_PLACELIST_TITLE, TestConstants.OTHER_DESCRIPTION,
						TestConstants.DATE, TestConstants.DATE, new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Placelist with one comment
			case WITH_ONE_COMMENT -> {
				placelist = new PlacelistUser(null, owner, true, TestConstants.TYPE, TestConstants.SINGLE_COUNT,
						TestConstants.NEW_COMMENT_RATING, 0, TestConstants.TITLE, TestConstants.DESCRIPTION,
						TestConstants.DATE, TestConstants.DATE, new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Transient placelist
			case TRANSIENT -> {
				placelist = new PlacelistUser(null, owner, true, TestConstants.TYPE, 0, TestConstants.RATING, 0,
						TestConstants.TITLE, TestConstants.DESCRIPTION, TestConstants.DATE, TestConstants.DATE,
						new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Non-existent placelist
			case NON_EXISTENT -> {
				placelist = new PlacelistUser(TestConstants.NON_EXISTENT_ID, owner, true, TestConstants.TYPE, 0,
						TestConstants.RATING, 0, TestConstants.TITLE, TestConstants.DESCRIPTION, TestConstants.DATE,
						TestConstants.DATE, new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Others
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return placelist;
	}

	/**
	 * Get list placelists test entities
	 * 
	 * @param preset PlacelistPreset
	 * @param owner  User
	 * @param count  int
	 * @return List<Placelist>
	 */
	public static List<Placelist> getPlacelists(PlacelistPreset preset, User owner, int count) {
		List<Placelist> placelists = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			Placelist placelist = getPlacelist(preset, owner);
			placelist.setId(11 + i);
			placelist.setCreationDate(Timestamp.valueOf("2026-01-" + (11 + i) + " 00:00:00.000"));
			placelists.add(placelist);
		}
		return placelists;
	}

	/**
	 * Get comment test entity
	 *
	 * @param preset CommentPreset
	 * @param owner  User
	 * @param entity Entity
	 * @return Comment
	 */
	public static Comment getComment(CommentPreset preset, User owner, Entity entity) {
		Comment comment = null;
		// Get comment based on preset
		switch (preset) {
			// New comment
			case NEW -> {
				if (entity instanceof Place placeEntity) {
					comment = new CommentPlace(null, owner, TestConstants.NEW_COMMENT_RATING,
							TestConstants.NEW_COMMENT_MESSAGE, TestConstants.DATE, TestConstants.DATE, placeEntity);
				} else {
					comment = new CommentPlacelist(null, owner, TestConstants.NEW_COMMENT_RATING,
							TestConstants.NEW_COMMENT_MESSAGE, TestConstants.DATE, TestConstants.DATE,
							(Placelist) entity);
				}
				break;
			}
			// For place
			case PLACE -> {
				comment = new CommentPlace(TestConstants.ID, owner, TestConstants.RATING, TestConstants.MESSAGE,
						TestConstants.DATE, TestConstants.DATE, (Place) entity);
				break;
			}
			// For placelist
			case PLACELIST -> {
				comment = new CommentPlacelist(TestConstants.ID, owner, TestConstants.RATING, TestConstants.MESSAGE,
						TestConstants.DATE, TestConstants.DATE, (Placelist) entity);
				break;
			}
			// Transient comment
			case TRANSIENT -> {
				if (entity instanceof Place placeEntity) {
					comment = new CommentPlace(null, owner, TestConstants.RATING, TestConstants.MESSAGE,
							TestConstants.DATE, TestConstants.DATE, placeEntity);
				} else {
					comment = new CommentPlacelist(null, owner, TestConstants.RATING, TestConstants.MESSAGE,
							TestConstants.DATE, TestConstants.DATE, (Placelist) entity);
				}
				break;
			}
			// Others
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return comment;
	}

	/**
	 * Get list place comments test entities
	 * 
	 * @param preset CommentPreset
	 * @param owner  User
	 * @param entity Entity
	 * @param count  int
	 * @return List<CommentPlace>
	 */
	public static List<CommentPlace> getPlaceComments(CommentPreset preset, User owner, Entity entity, int count) {
		List<CommentPlace> comments = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			CommentPlace comment = (CommentPlace) getComment(preset, owner, entity);
			comment.setId(11 + i);
			comment.setCreationDate(Timestamp.valueOf("2026-01-" + (11 + i) + " 00:00:00.000"));
			comments.add(comment);
		}
		return comments;
	}

	/**
	 * Get list placelist comments test entities
	 * 
	 * @param preset CommentPreset
	 * @param owner  User
	 * @param entity Entity
	 * @param count  int
	 * @return List<CommentPlacelist>
	 */
	public static List<CommentPlacelist> getPlacelistComments(CommentPreset preset, User owner, Entity entity,
			int count) {
		List<CommentPlacelist> comments = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			CommentPlacelist comment = (CommentPlacelist) getComment(preset, owner, entity);
			comment.setId(11 + i);
			comment.setCreationDate(Timestamp.valueOf("2026-01-" + (11 + i) + " 00:00:00.000"));
			comments.add(comment);
		}
		return comments;
	}

	/**
	 * Get photo test entity
	 *
	 * @param preset PhotoPreset
	 * @param place  Place
	 * @return Photo
	 */
	public static Photo getPhoto(PhotoPreset preset, Place place) {
		Photo photo = null;
		// Get photo based on preset
		switch (preset) {
			// Default
			case DEFAULT -> {
				photo = new Photo(TestConstants.ID, place, TestConstants.URL, TestConstants.DESCRIPTION,
						TestConstants.DATE);
				break;
			}
			// Transient photo
			case TRANSIENT -> {
				photo = new Photo(null, place, TestConstants.URL, TestConstants.DESCRIPTION, TestConstants.DATE);
				break;
			}
			// Others
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return photo;
	}

	/**
	 * Get list photos test entities
	 * 
	 * @param preset PhotoPreset
	 * @param place  Place
	 * @param count  int
	 * @return List<Photo>
	 */
	public static List<Photo> getPhotos(PhotoPreset preset, Place place, int count) {
		List<Photo> photos = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			Photo photo = getPhoto(preset, place);
			photo.setId(11 + i);
			photo.setUploadDate(Timestamp.valueOf("2026-01-" + (11 + i) + " 00:00:00.000"));
			photos.add(photo);
		}
		return photos;
	}

	/**
	 * Get a placelist containing a place
	 *
	 * @param owner User
	 * @param place Place
	 * @return Placelist
	 */
	public static Placelist getPlacelistWithPlace(User owner, Place place) {
		List<Place> places = new ArrayList<>();
		places.add(place);
		return new PlacelistUser(null, owner, true, TestConstants.TYPE, 0, TestConstants.RATING,
				TestConstants.SINGLE_COUNT, TestConstants.TITLE, TestConstants.DESCRIPTION, TestConstants.DATE,
				TestConstants.DATE, places, new ArrayList<>());
	}

	/**
	 * Apply repository update values to a place
	 *
	 * @param place Place
	 */
	public static void applyPlaceUpdate(Place place) {
		place.setTitle(TestConstants.UPDATED_TITLE);
		place.setType(TestConstants.TYPE);
		place.setOpeningHours(TestConstants.NEW_OPENING_HOURS);
	}

	/**
	 * Apply repository update values to a placelist
	 *
	 * @param placelist Placelist
	 */
	public static void applyPlacelistUpdate(Placelist placelist) {
		placelist.setType(TestConstants.TYPE);
		placelist.setTitle(TestConstants.UPDATED_TITLE);
		placelist.setDescription(TestConstants.UPDATED_DESCRIPTION);
	}

	/**
	 * Increment the comment total
	 *
	 * @param entity Entity
	 */
	public static void addComment(Entity entity) {
		if (entity instanceof Place place) {
			place.setTotalComments(place.getTotalComments() + 1);
		} else if (entity instanceof Placelist placelist) {
			placelist.setTotalComments(placelist.getTotalComments() + 1);
		}
	}

	/**
	 * Decrement the comment total
	 *
	 * @param entity Entity
	 */
	public static void removeComment(Entity entity) {
		if (entity instanceof Place place) {
			place.setTotalComments(place.getTotalComments() - 1);
		} else if (entity instanceof Placelist placelist) {
			placelist.setTotalComments(placelist.getTotalComments() - 1);
		}
	}

	/**
	 * Increment the place total
	 *
	 * @param placelist Placelist
	 */
	public static void addPlace(Placelist placelist) {
		placelist.setTotalPlaces(placelist.getTotalPlaces() + 1);
	}

	/**
	 * Decrement the place total
	 *
	 * @param placelist Placelist
	 */
	public static void removePlace(Placelist placelist) {
		placelist.setTotalPlaces(placelist.getTotalPlaces() - 1);
	}

	// DTOs

	/**
	 * Get user test DTO
	 *
	 * @param preset UserDTOPreset
	 * @return UserDTO
	 */
	public static UserDTO getUserDTO(UserDTOPreset preset) {
		UserDTO userDTO = null;
		// Get user DTO based on preset
		switch (preset) {
			// Default user
			case DEFAULT -> {
				userDTO = new UserDTO(TestConstants.NAME, TestConstants.EMAIL, false, TestConstants.REFRESH_TOKEN,
						TestConstants.STPT, TestConstants.JWT);
				break;
			}
			// User without JWT
			case NO_JWT -> {
				userDTO = new UserDTO(TestConstants.NAME, TestConstants.EMAIL, false, TestConstants.REFRESH_TOKEN,
						TestConstants.STPT, null);
				break;
			}
			// User without tokens
			case EMPTY -> {
				userDTO = new UserDTO(TestConstants.NAME, TestConstants.EMAIL, false, null, null, null);
				break;
			}
			// Others
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return userDTO;
	}

	/**
	 * Get a place creation DTO
	 *
	 * @param preset PlaceDTOPreset
	 * @return PlaceCreateDTO
	 */
	public static PlaceCreateDTO getPlaceCreateDTO(PlaceDTOPreset preset) {
		PlaceDTO source = getPlaceDTO(preset);
		PlaceCreateDTO placeDTO = new PlaceCreateDTO();
		placeDTO.setLatitude(source.getLatitude());
		placeDTO.setLongitude(source.getLongitude());
		placeDTO.setVisibility(source.getVisibility());
		placeDTO.setType(source.getType());
		placeDTO.setTitle(source.getTitle());
		placeDTO.setDescription(source.getDescription());
		placeDTO.setOpeningHours(source.getOpeningHours());
		return placeDTO;
	}

	/**
	 * Get a place update DTO
	 *
	 * @param preset PlaceDTOPreset
	 * @return PlaceUpdateDTO
	 */
	public static PlaceUpdateDTO getPlaceUpdateDTO(PlaceDTOPreset preset) {
		PlaceDTO source = getPlaceDTO(preset);
		return getPlaceUpdateDTO(preset, source.getId());
	}

	/**
	 * Get a place update DTO with a specific ID
	 *
	 * @param preset PlaceDTOPreset
	 * @param id     Integer
	 * @return PlaceUpdateDTO
	 */
	public static PlaceUpdateDTO getPlaceUpdateDTO(PlaceDTOPreset preset, Integer id) {
		PlaceCreateDTO source = getPlaceCreateDTO(preset);
		PlaceUpdateDTO placeDTO = new PlaceUpdateDTO();
		placeDTO.setId(id);
		placeDTO.setLatitude(source.getLatitude());
		placeDTO.setLongitude(source.getLongitude());
		placeDTO.setVisibility(source.getVisibility());
		placeDTO.setType(source.getType());
		placeDTO.setTitle(source.getTitle());
		placeDTO.setDescription(source.getDescription());
		placeDTO.setOpeningHours(source.getOpeningHours());
		return placeDTO;
	}

	/**
	 * Get a placelist creation DTO
	 *
	 * @param preset PlacelistDTOPreset
	 * @return PlacelistCreateDTO
	 */
	public static PlacelistCreateDTO getPlacelistCreateDTO(PlacelistDTOPreset preset) {
		PlacelistDTO source = getPlacelistDTO(preset);
		PlacelistCreateDTO placelistDTO = new PlacelistCreateDTO();
		placelistDTO.setVisibility(source.getVisibility());
		placelistDTO.setType(source.getType());
		placelistDTO.setTitle(source.getTitle());
		placelistDTO.setDescription(source.getDescription());
		return placelistDTO;
	}

	/**
	 * Get a placelist update DTO
	 *
	 * @param preset PlacelistDTOPreset
	 * @return PlacelistUpdateDTO
	 */
	public static PlacelistUpdateDTO getPlacelistUpdateDTO(PlacelistDTOPreset preset) {
		PlacelistDTO source = getPlacelistDTO(preset);
		return getPlacelistUpdateDTO(preset, source.getId());
	}

	/**
	 * Get a placelist update DTO with a specific ID
	 *
	 * @param preset PlacelistDTOPreset
	 * @param id     Integer
	 * @return PlacelistUpdateDTO
	 */
	public static PlacelistUpdateDTO getPlacelistUpdateDTO(PlacelistDTOPreset preset, Integer id) {
		PlacelistCreateDTO source = getPlacelistCreateDTO(preset);
		PlacelistUpdateDTO placelistDTO = new PlacelistUpdateDTO();
		placelistDTO.setId(id);
		placelistDTO.setVisibility(source.getVisibility());
		placelistDTO.setType(source.getType());
		placelistDTO.setTitle(source.getTitle());
		placelistDTO.setDescription(source.getDescription());
		return placelistDTO;
	}

	/**
	 * Get a comment creation DTO
	 *
	 * @param preset CommentDTOPreset
	 * @return CommentCreateDTO
	 */
	public static CommentCreateDTO getCommentCreateDTO(CommentDTOPreset preset) {
		CommentDTO source = getCommentDTO(preset);
		CommentCreateDTO commentDTO = new CommentCreateDTO();
		commentDTO.setRating(source.getRating());
		commentDTO.setMessage(source.getMessage());
		return commentDTO;
	}

	/**
	 * Get a comment deletion DTO
	 *
	 * @param preset CommentDTOPreset
	 * @return CommentDeleteDTO
	 */
	public static CommentDeleteDTO getCommentDeleteDTO(CommentDTOPreset preset) {
		CommentDTO source = getCommentDTO(preset);
		return getCommentDeleteDTO(source.getId());
	}

	/**
	 * Get a comment deletion DTO with a specific ID
	 *
	 * @param id Integer
	 * @return CommentDeleteDTO
	 */
	public static CommentDeleteDTO getCommentDeleteDTO(Integer id) {
		CommentDeleteDTO commentDTO = new CommentDeleteDTO();
		commentDTO.setId(id);
		return commentDTO;
	}

	/**
	 * Get a photo creation DTO
	 *
	 * @param preset PhotoDTOPreset
	 * @return PhotoCreateDTO
	 */
	public static PhotoCreateDTO getPhotoCreateDTO(PhotoDTOPreset preset) {
		PhotoDTO source = getPhotoDTO(preset);
		PhotoCreateDTO photoDTO = new PhotoCreateDTO();
		photoDTO.setUrl(source.getUrl());
		photoDTO.setDescription(source.getDescription());
		return photoDTO;
	}

	/**
	 * Get a photo deletion DTO
	 *
	 * @param preset PhotoDTOPreset
	 * @return PhotoDeleteDTO
	 */
	public static PhotoDeleteDTO getPhotoDeleteDTO(PhotoDTOPreset preset) {
		PhotoDTO source = getPhotoDTO(preset);
		return getPhotoDeleteDTO(source.getId());
	}

	/**
	 * Get a photo deletion DTO with a specific ID
	 *
	 * @param id Integer
	 * @return PhotoDeleteDTO
	 */
	public static PhotoDeleteDTO getPhotoDeleteDTO(Integer id) {
		PhotoDeleteDTO photoDTO = new PhotoDeleteDTO();
		photoDTO.setId(id);
		return photoDTO;
	}

	/**
	 * Get place test DTO
	 *
	 * @param preset PlaceDTOPreset
	 * @return PlaceDTO
	 */
	public static PlaceDTO getPlaceDTO(PlaceDTOPreset preset) {
		PlaceDTO placeDTO = null;
		// Get place DTO based on preset
		switch (preset) {
			// Default place
			case DEFAULT -> {
				placeDTO = new PlaceDTO(TestConstants.ID, TestConstants.LATITUDE, TestConstants.LONGITUDE,
						TestConstants.NAME, TestConstants.VISIBILITY, TestConstants.CATEGORY, TestConstants.TYPE, 0,
						TestConstants.RATING, 0, TestConstants.TITLE, TestConstants.DESCRIPTION,
						TestConstants.OPENING_HOURS, TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>());
				break;
			}
			// Full place
			case FULL -> {
				placeDTO = new PlaceDTO(TestConstants.ID, TestConstants.LATITUDE, TestConstants.LONGITUDE,
						TestConstants.NAME, TestConstants.VISIBILITY, TestConstants.CATEGORY, TestConstants.TYPE,
						TestConstants.TOTAL_COMMENTS, TestConstants.RATING, TestConstants.TOTAL_PHOTOS,
						TestConstants.TITLE, TestConstants.DESCRIPTION, TestConstants.OPENING_HOURS, TestConstants.DATE,
						TestConstants.DATE, new ArrayList<>(), new ArrayList<>());
				// Add comments
				List<CommentDTO> comments = new ArrayList<>();
				for (int i = 0; i < TestConstants.TOTAL_COMMENTS; i++) {
					comments.add((CommentDTO) getCommentDTO(CommentDTOPreset.DEFAULT));
				}
				placeDTO.setComments(comments);
				// Add photos
				List<PhotoDTO> photos = new ArrayList<>();
				for (int i = 0; i < TestConstants.TOTAL_PHOTOS; i++) {
					photos.add(getPhotoDTO(PhotoDTOPreset.DEFAULT));
				}
				placeDTO.setPhotos(photos);
				break;
			}
			// Place with optional fields
			case OPTIONAL_FIELDS -> {
				placeDTO = new PlaceDTO(TestConstants.ID, TestConstants.LATITUDE, TestConstants.LONGITUDE, null,
						TestConstants.VISIBILITY, null, TestConstants.TYPE, null, null, null, TestConstants.TITLE, null,
						TestConstants.OPENING_HOURS, TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>());
				break;
			}
			// Place without totals
			case WITHOUT_TOTALS -> {
				placeDTO = new PlaceDTO(TestConstants.ID, TestConstants.LATITUDE, TestConstants.LONGITUDE,
						TestConstants.NAME, TestConstants.VISIBILITY, TestConstants.CATEGORY, TestConstants.TYPE, null,
						TestConstants.RATING, null, TestConstants.TITLE, TestConstants.DESCRIPTION,
						TestConstants.OPENING_HOURS, TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>());
				break;
			}
			// Empty place
			case EMPTY -> {
				placeDTO = new PlaceDTO();
				break;
			}
			// Invalid place
			case INVALID -> {
				placeDTO = new PlaceDTO(TestConstants.INVALID_ID, TestConstants.INVALID_LATITUDE,
						TestConstants.INVALID_LONGITUDE, TestConstants.INVALID_USER_NAME, null, null, null,
						TestConstants.INVALID_ID, TestConstants.INVALID_RATING, TestConstants.INVALID_ID, "",
						TestConstants.LONG_DESCRIPTION, "", TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>());
				break;
			}
			// Others
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return placeDTO;
	}

	/**
	 * Get placelist test DTO
	 *
	 * @param preset PlacelistDTOPreset
	 * @return PlacelistDTO
	 */
	public static PlacelistDTO getPlacelistDTO(PlacelistDTOPreset preset) {
		PlacelistDTO placelistDTO = new PlacelistDTO();
		// Get placelist DTO based on preset
		switch (preset) {
			// Default placelist
			case DEFAULT -> {
				placelistDTO = new PlacelistDTO(TestConstants.ID, TestConstants.NAME, TestConstants.VISIBILITY,
						TestConstants.CATEGORY, TestConstants.TYPE, 0, TestConstants.RATING, 0, TestConstants.TITLE,
						TestConstants.DESCRIPTION, TestConstants.DATE, TestConstants.DATE, new ArrayList<>(),
						new ArrayList<>());
				break;
			}
			// Full placelist
			case FULL -> {
				placelistDTO = new PlacelistDTO(TestConstants.ID, TestConstants.NAME, TestConstants.VISIBILITY,
						TestConstants.CATEGORY, TestConstants.TYPE, TestConstants.TOTAL_COMMENTS, TestConstants.RATING,
						TestConstants.TOTAL_PLACES, TestConstants.TITLE, TestConstants.DESCRIPTION, TestConstants.DATE,
						TestConstants.DATE, new ArrayList<>(), new ArrayList<>());
				// Add comments
				List<CommentDTO> comments = new ArrayList<>();
				for (int i = 0; i < TestConstants.TOTAL_COMMENTS; i++) {
					comments.add((CommentDTO) getCommentDTO(CommentDTOPreset.DEFAULT));
				}
				placelistDTO.setComments(comments);
				// Add places
				List<PlaceDTO> places = new ArrayList<>();
				for (int i = 0; i < TestConstants.TOTAL_PLACES; i++) {
					places.add(getPlaceDTO(PlaceDTOPreset.DEFAULT));
				}
				placelistDTO.setPlaces(places);
				break;
			}
			// Placelist with optional fields
			case OPTIONAL_FIELDS -> {
				placelistDTO = new PlacelistDTO(TestConstants.ID, null, TestConstants.VISIBILITY, null,
						TestConstants.TYPE, null, null, null, TestConstants.TITLE, TestConstants.DESCRIPTION,
						TestConstants.DATE, TestConstants.DATE, new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Placelist without totals
			case WITHOUT_TOTALS -> {
				placelistDTO = new PlacelistDTO(TestConstants.ID, TestConstants.NAME, TestConstants.VISIBILITY,
						TestConstants.CATEGORY, TestConstants.TYPE, null, TestConstants.RATING, null,
						TestConstants.TITLE, TestConstants.DESCRIPTION, TestConstants.DATE, TestConstants.DATE,
						new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Empty placelist
			case EMPTY -> {
				placelistDTO = new PlacelistDTO();
				break;
			}
			// Invalid placelist
			case INVALID -> {
				placelistDTO = new PlacelistDTO(null, TestConstants.INVALID_USER_NAME, null, null, null,
						TestConstants.INVALID_ID, TestConstants.INVALID_RATING, TestConstants.INVALID_ID,
						TestConstants.LONG_TITLE, TestConstants.LONG_DESCRIPTION, TestConstants.DATE,
						TestConstants.DATE, new ArrayList<>(), new ArrayList<>());
				break;
			}
			// Others
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return placelistDTO;
	}

	/**
	 * Get comment test DTO
	 *
	 * @param preset CommentDTOPreset
	 * @return CommentDTO
	 */
	public static CommentDTO getCommentDTO(CommentDTOPreset preset) {
		CommentDTO commentDTO = null;
		// Get comment DTO based on preset
		switch (preset) {
			// Default comment
			case DEFAULT -> {
				commentDTO = new CommentDTO(TestConstants.ID, TestConstants.NAME, TestConstants.RATING,
						TestConstants.MESSAGE, TestConstants.DATE);
				break;
			}
			// Comment without owner
			case WITHOUT_OWNER -> {
				commentDTO = new CommentDTO(TestConstants.ID, null, TestConstants.RATING, TestConstants.MESSAGE,
						TestConstants.DATE);
				break;
			}
			// Comment without creation date
			case WITHOUT_CREATION_DATE -> {
				commentDTO = new CommentDTO(TestConstants.ID, TestConstants.NAME, TestConstants.RATING,
						TestConstants.MESSAGE, null);
				break;
			}
			// Empty comment
			case EMPTY -> {
				commentDTO = new CommentDTO();
				break;
			}
			// Invalid comment
			case INVALID -> {
				commentDTO = new CommentDTO(TestConstants.INVALID_ID, TestConstants.INVALID_USER_NAME,
						TestConstants.INVALID_RATING, "", TestConstants.DATE);
				break;
			}
			// Others
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return commentDTO;
	}

	/**
	 * Get photo test DTO
	 *
	 * @param preset PhotoDTOPreset
	 * @return PhotoDTO
	 */
	public static PhotoDTO getPhotoDTO(PhotoDTOPreset preset) {
		PhotoDTO photoDTO = null;
		// Get photo DTO based on preset
		switch (preset) {
			// Default photo
			case DEFAULT -> {
				photoDTO = new PhotoDTO(TestConstants.ID, TestConstants.ID, TestConstants.URL,
						TestConstants.DESCRIPTION, TestConstants.DATE);
				break;
			}
			// Photo without description
			case WITHOUT_DESCRIPTION -> {
				photoDTO = new PhotoDTO(TestConstants.ID, TestConstants.ID, TestConstants.URL, null,
						TestConstants.DATE);
				break;
			}
			// Photo without upload date
			case WITHOUT_UPLOAD_DATE -> {
				photoDTO = new PhotoDTO(TestConstants.ID, TestConstants.ID, TestConstants.URL,
						TestConstants.DESCRIPTION, null);
				break;
			}
			// Empty photo
			case EMPTY -> {
				photoDTO = new PhotoDTO();
				break;
			}
			// Invalid photo
			case INVALID -> {
				photoDTO = new PhotoDTO(TestConstants.INVALID_ID, null, TestConstants.INVALID_URL,
						TestConstants.LONG_PHOTO_DESCRIPTION, TestConstants.DATE);
				break;
			}
			// Others
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return photoDTO;
	}

	/**
	 * Get count test DTO
	 *
	 * @param count int
	 * @return CountDTO
	 */
	public static CountDTO getCountDTO(int count) {
		return new CountDTO(count);
	}

	/**
	 * Get place test DTO with a specific id
	 *
	 * @param preset PlaceDTOPreset
	 * @param id     int
	 * @return PlaceDTO
	 */
	public static PlaceDTO getPlaceDTO(PlaceDTOPreset preset, int id) {
		PlaceDTO placeDTO = getPlaceDTO(preset);
		placeDTO.setId(id);
		return placeDTO;
	}

	/**
	 * Get placelist test DTO with a specific id
	 *
	 * @param preset PlacelistDTOPreset
	 * @param id     int
	 * @return PlacelistDTO
	 */
	public static PlacelistDTO getPlacelistDTO(PlacelistDTOPreset preset, int id) {
		PlacelistDTO placelistDTO = getPlacelistDTO(preset);
		placelistDTO.setId(id);
		return placelistDTO;
	}

	/**
	 * Get comment test DTO with a specific id
	 *
	 * @param preset CommentDTOPreset
	 * @param id     int
	 * @return CommentDTO
	 */
	public static CommentDTO getCommentDTO(CommentDTOPreset preset, int id) {
		CommentDTO commentDTO = getCommentDTO(preset);
		commentDTO.setId(id);
		return commentDTO;
	}

	/**
	 * Get photo test DTO with a specific id
	 *
	 * @param preset PhotoDTOPreset
	 * @param id     int
	 * @return PhotoDTO
	 */
	public static PhotoDTO getPhotoDTO(PhotoDTOPreset preset, int id) {
		PhotoDTO photoDTO = getPhotoDTO(preset);
		photoDTO.setId(id);
		return photoDTO;
	}

	/**
	 * Map a comment entity to a minimal CommentDTO (enrichment tests)
	 *
	 * @param comment Comment
	 * @return CommentDTO
	 */
	public static CommentDTO toCommentDTO(Comment comment) {
		CommentDTO commentDTO = new CommentDTO();
		commentDTO.setId(comment.getId());
		commentDTO.setCreationDate(comment.getCreationDate());
		return commentDTO;
	}

	/**
	 * Map a photo entity to a minimal PhotoDTO (enrichment tests)
	 *
	 * @param photo Photo
	 * @return PhotoDTO
	 */
	public static PhotoDTO toPhotoDTO(Photo photo) {
		PhotoDTO photoDTO = new PhotoDTO();
		photoDTO.setId(photo.getId());
		photoDTO.setUploadDate(photo.getUploadDate());
		return photoDTO;
	}

	// Auth DTOs

	/**
	 * Get sign up test DTO
	 *
	 * @param preset SignUpDTOPreset
	 * @return SignUpDTO
	 */
	public static SignUpDTO getSignUpDTO(SignUpDTOPreset preset) {
		SignUpDTO signUpDTO = null;
		switch (preset) {
			// Default sign up
			case DEFAULT -> {
				signUpDTO = new SignUpDTO(TestConstants.NAME, TestConstants.EMAIL, TestConstants.SECRET);
				break;
			}
			// Invalid sign up
			case INVALID -> {
				signUpDTO = new SignUpDTO(TestConstants.INVALID_USER_NAME, TestConstants.INVALID_EMAIL, "");
				break;
			}
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return signUpDTO;
	}

	/**
	 * Get log in test DTO
	 *
	 * @param preset LogInDTOPreset
	 * @return LogInDTO
	 */
	public static LogInDTO getLogInDTO(LogInDTOPreset preset) {
		LogInDTO logInDTO = null;
		switch (preset) {
			// Login with email and password
			case EMAIL_PASSWORD -> {
				logInDTO = new LogInDTO(TestConstants.EMAIL, TestConstants.SECRET, null);
				break;
			}
			// Login with Google token only
			case GOOGLE_ONLY -> {
				logInDTO = new LogInDTO(null, null, TestConstants.GOOGLE_TOKEN);
				break;
			}
			// Empty login
			case EMPTY -> {
				logInDTO = new LogInDTO();
				break;
			}
			// Invalid email login
			case INVALID_EMAIL -> {
				logInDTO = new LogInDTO(TestConstants.INVALID_EMAIL, "x", "x");
				break;
			}
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return logInDTO;
	}

	/**
	 * Get token test DTO
	 *
	 * @param preset TokenDTOPreset
	 * @return TokenDTO
	 */
	public static TokenDTO getTokenDTO(TokenDTOPreset preset) {
		TokenDTO tokenDTO = null;
		switch (preset) {
			// Default token
			case DEFAULT -> {
				tokenDTO = new TokenDTO("refresh-token-value");
				break;
			}
			// Blank token
			case BLANK -> {
				tokenDTO = new TokenDTO("   ");
				break;
			}
			default -> throw new IllegalArgumentException("Unexpected value : " + preset);
		}
		return tokenDTO;
	}

	// Limits provider

	/**
	 * Get limits provider for service tests
	 *
	 * @return ILimitsProvider
	 */
	public static ILimitsProvider getLimitsProvider() {
		return new ILimitsProvider() {
			@Override
			public int getUserMaxPlaces() {
				return TestConstants.USER_MAX_PLACES;
			}

			@Override
			public int getUserMaxPhotosPerPlace() {
				return TestConstants.USER_MAX_PHOTOS_PER_PLACE;
			}

			@Override
			public int getUserMaxPlacelists() {
				return TestConstants.USER_MAX_PLACELISTS;
			}

			@Override
			public int getUserMaxPlacesPerPlacelist() {
				return TestConstants.USER_MAX_PLACES_PER_PLACELIST;
			}

			@Override
			public int getTouristMaxPlaces() {
				return TestConstants.TOURIST_MAX_PLACES;
			}

			@Override
			public int getTouristMaxPhotosPerPlace() {
				return TestConstants.TOURSIT_MAX_PHOTOS_PER_PLACE;
			}

			@Override
			public int getTouristMaxPlacelists() {
				return TestConstants.TOURIST_MAX_PLACELISTS;
			}

			@Override
			public int getTouristMaxPlacesPerPlacelist() {
				return TestConstants.TOURIST_MAX_PLACES_PER_PLACELIST;
			}
		};
	}
}
