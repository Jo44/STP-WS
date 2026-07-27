package fr.stp_ws.data.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.application.security.ITokenService;
import fr.stp_ws.config.Settings;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.FunctionalException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Jwts.SIG;
import io.jsonwebtoken.security.InvalidKeyException;
import io.jsonwebtoken.security.Keys;
import jakarta.inject.Inject;

/**
 * Token service implementation
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class TokenService implements ITokenService {

	private static final Logger LOGGER = LogManager.getLogger(TokenService.class);
	private final SecretKey signingStptKey;
	private final SecretKey signingJwtKey;

	/**
	 * Constructor
	 *
	 * @param settings Settings
	 */
	@Inject
	public TokenService(Settings settings) {
		// Load security keys from settings
		String stptKey = settings.getString("auth.stpt.key");
		signingStptKey = Keys.hmacShaKeyFor(stptKey.getBytes(StandardCharsets.UTF_8));
		String jwtKey = settings.getString("auth.jwt.key");
		signingJwtKey = Keys.hmacShaKeyFor(jwtKey.getBytes(StandardCharsets.UTF_8));
	}

	/**
	 * Generate STPT for user
	 *
	 * @param user User
	 * @return String
	 * @throws FunctionalException
	 */
	@Override
	public String generateSTPT(User user) throws FunctionalException {
		LOGGER.debug("Generating STPT");
		String stpt = null;
		if (user == null) {
			throw new FunctionalException("User cannot be null");
		}
		try {
			Map<String, Object> claims = Jwts.claims().subject(String.valueOf(user.getId())).issuedAt(new Date())
					.expiration(Date.from(Instant.now().plus(Duration.ofDays(1)))).build();
			stpt = Jwts.builder().claims(claims).signWith(signingStptKey, SIG.HS256).compact();
		} catch (InvalidKeyException ikex) {
			LOGGER.error("Error while generating STPT : {}", ikex.getMessage());
			throw new FunctionalException("Unable to generate STPT");
		}
		return stpt;
	}

	/**
	 * Generate JWT for user
	 *
	 * @param user User
	 * @return String
	 * @throws FunctionalException
	 */
	@Override
	public String generateJWT(User user) throws FunctionalException {
		LOGGER.debug("Generating JWT");
		String jwt = null;
		if (user == null) {
			throw new FunctionalException("User cannot be null");
		}
		try {
			Map<String, Object> claims = Jwts.claims().subject(String.valueOf(user.getId())).issuedAt(new Date())
					.expiration(Date.from(Instant.now().plus(Duration.ofHours(1)))).build();
			jwt = Jwts.builder().claims(claims).signWith(signingJwtKey, SIG.HS256).compact();
		} catch (InvalidKeyException ikex) {
			LOGGER.error("Error while generating JWT : {}", ikex.getMessage());
			throw new FunctionalException("Unable to generate JWT");
		}
		return jwt;
	}

	/**
	 * Get user ID from STPT
	 *
	 * @param stpt String
	 * @return Integer
	 * @throws FunctionalException
	 */
	@Override
	public Integer getIDFromSTPT(String stpt) throws FunctionalException {
		LOGGER.debug("Retrieving user ID from STPT");
		Integer id;
		try {
			JwtParser parser = Jwts.parser().verifyWith(signingStptKey).build();
			Jwt<?, ?> jwtObj = parser.parse(stpt);
			Claims claims = (Claims) jwtObj.getPayload();
			String idStr = claims.getSubject();
			if (idStr == null || idStr.trim().isEmpty()) {
				throw new FunctionalException("Incorrect ID");
			} else {
				id = Integer.valueOf(idStr);
			}
		} catch (Exception ex) {
			LOGGER.error("Error while retrieving user ID from STPT : {}", ex.getMessage());
			throw new FunctionalException("Unable to get user ID from STPT");
		}
		return id;
	}

	/**
	 * Get user ID from JWT
	 *
	 * @param jwt String
	 * @return Integer
	 * @throws FunctionalException
	 */
	@Override
	public Integer getIDFromJWT(String jwt) throws FunctionalException {
		LOGGER.debug("Retrieving user ID from JWT");
		Integer id;
		try {
			JwtParser parser = Jwts.parser().verifyWith(signingJwtKey).build();
			Jwt<?, ?> jwtObj = parser.parse(jwt);
			Claims claims = (Claims) jwtObj.getPayload();
			String idStr = claims.getSubject();
			if (idStr == null || idStr.trim().isEmpty()) {
				throw new FunctionalException("Incorrect ID");
			} else {
				id = Integer.valueOf(idStr);
			}
		} catch (Exception ex) {
			LOGGER.error("Error while retrieving user ID from JWT : {}", ex.getMessage());
			throw new FunctionalException("Unable to get user ID from JWT");
		}
		return id;
	}
}
