package fr.stp_ws.data.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.stp_ws.config.Settings;
import fr.stp_ws.data.model.User;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.fixtures.TestFixtures;
import fr.stp_ws.fixtures.preset.UserPreset;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Token service tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

	@Mock
	private Settings settings;

	private TokenService tokenService;
	private User testUser;
	private String testStptKey;
	private String testJwtKey;

	/**
	 * Constructor
	 */
	public TokenServiceTest() {
		// Initialize test fixture
		testUser = TestFixtures.getUser(UserPreset.DEFAULT);
	}

	/**
	 * Set up test fixtures
	 */
	@BeforeEach
	void setUp() {
		Settings testSettings = new Settings();
		testStptKey = testSettings.getString("auth.stpt.key");
		testJwtKey = testSettings.getString("auth.jwt.key");
		// Mock configuration
		when(settings.getString("auth.stpt.key")).thenReturn(testStptKey);
		when(settings.getString("auth.jwt.key")).thenReturn(testJwtKey);
		// Service initialization
		tokenService = new TokenService(settings);
	}

	/**
	 * Generate STPT tests
	 */
	@Nested
	@DisplayName("Generate STPT tests")
	class GenerateSTPTTests {

		/**
		 * Should generate a valid STPT for a valid user
		 */
		@Test
		@DisplayName("Should generate a valid STPT for a valid user")
		void shouldGenerateAValidStptForAValidUser() throws FunctionalException {
			// When
			String stpt = tokenService.generateSTPT(testUser);
			// Then
			assertNotNull(stpt);
			// Verify token payload
			Jwt<?, Claims> parsedStpt = Jwts.parser()
					.verifyWith(Keys.hmacShaKeyFor(testStptKey.getBytes(StandardCharsets.UTF_8))).build()
					.parseSignedClaims(stpt);
			Claims claims = parsedStpt.getPayload();
			assertEquals(testUser.getId().toString(), claims.getSubject());
			assertNotNull(claims.getExpiration());
			assertNotNull(claims.getIssuedAt());
			// Verify validity duration (24h)
			long validityDuration = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
			assertEquals(86400000, validityDuration); // 24h in milliseconds
		}

		/**
		 * Should throw exception when user is null
		 */
		@Test
		@DisplayName("Should throw exception when user is null")
		void shouldThrowExceptionWhenUserIsNull() {
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class, () -> tokenService.generateSTPT(null));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Generate JWT tests
	 */
	@Nested
	@DisplayName("Generate JWT tests")
	class GenerateJWTTests {

		/**
		 * Should generate a valid JWT for a valid user
		 */
		@Test
		@DisplayName("Should generate a valid JWT for a valid user")
		void shouldGenerateAValidJwtForAValidUser() throws FunctionalException {
			// When
			String jwt = tokenService.generateJWT(testUser);
			// Then
			assertNotNull(jwt);
			// Verify token payload
			Jwt<?, Claims> parsedJwt = Jwts.parser()
					.verifyWith(Keys.hmacShaKeyFor(testJwtKey.getBytes(StandardCharsets.UTF_8))).build()
					.parseSignedClaims(jwt);
			Claims claims = parsedJwt.getPayload();
			assertEquals(testUser.getId().toString(), claims.getSubject());
			assertNotNull(claims.getExpiration());
			assertNotNull(claims.getIssuedAt());
			// Verify validity duration (1h)
			long validityDuration = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
			assertEquals(3600000, validityDuration); // 1h in milliseconds
		}

		/**
		 * Should throw exception when user is null
		 */
		@Test
		@DisplayName("Should throw exception when user is null")
		void shouldThrowExceptionWhenUserIsNull() {
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class, () -> tokenService.generateJWT(null));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Get user ID from STPT tests
	 */
	@Nested
	@DisplayName("Get user ID from STPT tests")
	class GetIDFromSTPTTests {

		/**
		 * Should extract user id from a valid STPT
		 */
		@Test
		@DisplayName("Should extract user id from a valid STPT")
		void shouldExtractUserIdFromAValidStpt() throws FunctionalException {
			// Given
			String stpt = tokenService.generateSTPT(testUser);
			// When
			Integer extractedId = tokenService.getIDFromSTPT(stpt);
			// Then
			assertEquals(testUser.getId(), extractedId);
		}

		/**
		 * Should throw exception when STPT is expired
		 */
		@Test
		@DisplayName("Should throw exception when STPT is expired")
		void shouldThrowExceptionWhenStptIsExpired() {
			// Given
			String expiredStpt = Jwts.builder().subject(testUser.getId().toString())
					.issuedAt(Date.from(Instant.now().minusSeconds(172800))) // -48h
					.expiration(Date.from(Instant.now().minusSeconds(86400))) // -24h
					.signWith(Keys.hmacShaKeyFor(testStptKey.getBytes(StandardCharsets.UTF_8))).compact();
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> tokenService.getIDFromSTPT(expiredStpt));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should throw exception when STPT is malformed
		 */
		@Test
		@DisplayName("Should throw exception when STPT is malformed")
		void shouldThrowExceptionWhenStptIsMalformed() {
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> tokenService.getIDFromSTPT("token.malformed.invalid"));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should throw exception when STPT has invalid signature
		 */
		@Test
		@DisplayName("Should throw exception when STPT has invalid signature")
		void shouldThrowExceptionWhenStptHasInvalidSignature() throws FunctionalException {
			// Given
			String stpt = tokenService.generateSTPT(testUser);
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> tokenService.getIDFromSTPT(stpt + "invalid"));
			assertNotNull(fex.getMessage());
		}
	}

	/**
	 * Get user ID from JWT tests
	 */
	@Nested
	@DisplayName("Get user ID from JWT tests")
	class GetIDFromJWTTests {

		/**
		 * Should extract user id from a valid JWT
		 */
		@Test
		@DisplayName("Should extract user id from a valid JWT")
		void shouldExtractUserIdFromAValidJwt() throws FunctionalException {
			// Given
			String jwt = tokenService.generateJWT(testUser);
			// When
			Integer extractedId = tokenService.getIDFromJWT(jwt);
			// Then
			assertEquals(testUser.getId(), extractedId);
		}

		/**
		 * Should throw exception when JWT is expired
		 */
		@Test
		@DisplayName("Should throw exception when JWT is expired")
		void shouldThrowExceptionWhenJwtIsExpired() {
			// Given
			String expiredJwt = Jwts.builder().subject(testUser.getId().toString())
					.issuedAt(Date.from(Instant.now().minusSeconds(7200))) // -2h
					.expiration(Date.from(Instant.now().minusSeconds(3600))) // -1h
					.signWith(Keys.hmacShaKeyFor(testJwtKey.getBytes(StandardCharsets.UTF_8))).compact();
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> tokenService.getIDFromJWT(expiredJwt));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should throw exception when JWT is malformed
		 */
		@Test
		@DisplayName("Should throw exception when JWT is malformed")
		void shouldThrowExceptionWhenJwtIsMalformed() {
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> tokenService.getIDFromJWT("token.malformed.invalid"));
			assertNotNull(fex.getMessage());
		}

		/**
		 * Should throw exception when JWT has invalid signature
		 */
		@Test
		@DisplayName("Should throw exception when JWT has invalid signature")
		void shouldThrowExceptionWhenJwtHasInvalidSignature() throws FunctionalException {
			// Given
			String jwt = tokenService.generateJWT(testUser);
			// When & Then
			FunctionalException fex = assertThrows(FunctionalException.class,
					() -> tokenService.getIDFromJWT(jwt + "invalid"));
			assertNotNull(fex.getMessage());
		}
	}
}
