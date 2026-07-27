package fr.stp_ws.application.usecase.inter;

import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.dto.auth.response.UserDTO;

/**
 * Authentication use-cases interface
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public interface IAuthUC {

	/**
	 * Get user from ID
	 *
	 * @param userId Integer
	 * @return UserDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public UserDTO getUserFromID(Integer userId) throws FunctionalException, TechnicalException;

	/**
	 * Get user from credentials
	 *
	 * @param email       String
	 * @param password    String
	 * @param googleToken String
	 * @return UserDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public UserDTO getUserFromCredentials(String email, String password, String googleToken)
			throws FunctionalException, TechnicalException;

	/**
	 * Get user from refresh token
	 *
	 * @param refreshToken String
	 * @return UserDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public UserDTO getUserFromRefreshToken(String refreshToken) throws FunctionalException, TechnicalException;

	/**
	 * Create user from credentials
	 *
	 * @param name     String
	 * @param email    String
	 * @param password String
	 * @return UserDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public UserDTO createUserFromCredentials(String name, String email, String password)
			throws FunctionalException, TechnicalException;

	/**
	 * Logout user with refresh token
	 *
	 * @param refreshToken String
	 * @return UserDTO
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public UserDTO logoutWithRefreshToken(String refreshToken) throws FunctionalException, TechnicalException;

	/**
	 * Generate STPT from refresh token
	 *
	 * @param refreshToken String
	 * @return String
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public String generateSTPTFromRefreshToken(String refreshToken) throws FunctionalException, TechnicalException;

	/**
	 * Generate JWT from STPT
	 *
	 * @param stpt String
	 * @return String
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public String generateJWTFromSTPT(String stpt) throws FunctionalException, TechnicalException;
}
