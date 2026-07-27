package fr.stp_ws.presentation.endpoint;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.usecase.inter.IAuthUC;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.auth.request.LogInDTO;
import fr.stp_ws.domain.model.dto.auth.request.SignUpDTO;
import fr.stp_ws.domain.model.dto.auth.request.TokenDTO;
import fr.stp_ws.domain.model.dto.auth.response.StateDTO;
import fr.stp_ws.domain.model.dto.auth.response.UserDTO;
import fr.stp_ws.presentation.error.ErrorCode;
import fr.stp_ws.presentation.validation.validator.AuthValidator;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * Authentication endpoints
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthEndpoint extends AbstractEndpoint {

	private static final Logger LOGGER = LogManager.getLogger(AuthEndpoint.class);
	private final AuthValidator validator;
	private final IAuthUC authUC;

	/**
	 * Constructor
	 *
	 * @param validator AuthValidator
	 * @param authUC    IAuthUC
	 */
	@Inject
	public AuthEndpoint(AuthValidator validator, IAuthUC authUC) {
		super();
		this.validator = validator;
		this.authUC = authUC;
	}

	/* Authentication - [GET] / [POST] */

	/**
	 * Get API state
	 *
	 * @return StateDTO
	 */
	// Endpoint: /auth/state
	@GET
	@Path("/state")
	public StateDTO getState() {
		// Generate response
		return new StateDTO(true);
	}

	/**
	 * User signup
	 *
	 * @param signUpDTO SignUpDTO
	 * @return UserDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /auth/signup
	@POST
	@Path("/signup")
	public UserDTO signup(SignUpDTO signUpDTO) throws FunctionalException, TechnicalException {
		LOGGER.info("Authentication Endpoint --> [POST] Signup - /signup");
		return execute(LOGGER, () -> {
			UserDTO user = new UserDTO();
			// Check signup information
			check(validator.validateSignUp(signUpDTO), ErrorCode.INVALID_SIGNUP, "Invalid signup information");
			// Create user from credentials
			user = authUC.createUserFromCredentials(signUpDTO.getName(), signUpDTO.getEmail(), signUpDTO.getPassword());
			// Return DTO
			return user;
		});
	}

	/**
	 * User login
	 *
	 * @param logInDTO LogInDTO
	 * @return UserDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /auth/login
	@POST
	@Path("/login")
	public UserDTO login(LogInDTO logInDTO) throws FunctionalException, TechnicalException {
		LOGGER.info("Authentication Endpoint --> [POST] Login - /login");
		return execute(LOGGER, () -> {
			UserDTO user = new UserDTO();
			// Check login information
			check(validator.validateLogIn(logInDTO), ErrorCode.INVALID_LOGIN, "Invalid login information");
			// Retrieve user from credentials
			user = authUC.getUserFromCredentials(logInDTO.getEmail(), logInDTO.getPassword(),
					logInDTO.getGoogleToken());
			// Return DTO
			return user;
		});
	}

	/**
	 * Refresh STPT
	 *
	 * @param tokenDTO TokenDTO
	 * @return TokenDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /auth/refresh-stpt
	@POST
	@Path("/refresh-stpt")
	public TokenDTO refreshSTPT(TokenDTO tokenDTO) throws FunctionalException, TechnicalException {
		LOGGER.info("Authentication Endpoint --> [POST] Refresh STPT - /refresh-stpt");
		return execute(LOGGER, () -> {
			TokenDTO token = new TokenDTO();
			// Check token
			check(validator.validateToken(tokenDTO), ErrorCode.INVALID_TOKEN, "Invalid token");
			// Retrieve user from refresh token
			UserDTO userDTO = authUC.getUserFromRefreshToken(tokenDTO.getToken());
			// Create token
			token = new TokenDTO(userDTO.getStpt());
			// Return DTO
			return token;
		});
	}

	/**
	 * Refresh JWT
	 *
	 * @param tokenDTO TokenDTO
	 * @return TokenDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /auth/refresh-jwt
	@POST
	@Path("/refresh-jwt")
	public TokenDTO refreshJWT(TokenDTO tokenDTO) throws FunctionalException, TechnicalException {
		LOGGER.info("Authentication Endpoint --> [POST] Refresh JWT - /refresh-jwt");
		return execute(LOGGER, () -> {
			TokenDTO token = new TokenDTO();
			// Check token
			check(validator.validateToken(tokenDTO), ErrorCode.INVALID_TOKEN, "Invalid token");
			// Generate JWT from STPT
			String jwt = authUC.generateJWTFromSTPT(tokenDTO.getToken());
			// Create token
			token = new TokenDTO(jwt);
			// Return DTO
			return token;
		});
	}

	/**
	 * User logout
	 *
	 * @param tokenDTO TokenDTO
	 * @return UserDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	// Endpoint: /auth/logout
	@POST
	@Path("/logout")
	public UserDTO logout(TokenDTO tokenDTO) throws FunctionalException, TechnicalException {
		LOGGER.info("Authentication Endpoint --> [POST] Logout - /logout");
		return execute(LOGGER, () -> {
			UserDTO user = new UserDTO();
			// Check token
			check(validator.validateToken(tokenDTO), ErrorCode.INVALID_TOKEN, "Invalid token");
			// Logout user
			user = authUC.logoutWithRefreshToken(tokenDTO.getToken());
			// Return DTO
			return user;
		});
	}
}
