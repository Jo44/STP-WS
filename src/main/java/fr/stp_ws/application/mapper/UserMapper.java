package fr.stp_ws.application.mapper;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.model.dto.auth.response.UserDTO;

/**
 * User mapper
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class UserMapper {

	private static final Logger LOGGER = LogManager.getLogger(UserMapper.class);

	/**
	 * Constructor
	 */
	public UserMapper() {
		super();
	}

	/**
	 * Map user to DTO
	 *
	 * @param user         User
	 * @param refreshToken String
	 * @param stpt         String
	 * @param jwt          String
	 * @return UserDTO
	 */
	public UserDTO toDTO(User user, String refreshToken, String stpt, String jwt) {
		if (user == null) {
			return null;
		}
		LOGGER.debug("Mapping user to DTO");
		return new UserDTO(user.getName(), user.getEmail(), user.getTourist(), refreshToken, stpt, jwt);
	}
}
