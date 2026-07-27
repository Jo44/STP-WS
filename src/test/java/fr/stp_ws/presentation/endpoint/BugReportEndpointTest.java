package fr.stp_ws.presentation.endpoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.security.Principal;

import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import fr.stp_ws.application.usecase.inter.IBugReportUC;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.miscellaneous.BugReportResponse;
import fr.stp_ws.fixtures.TestConstants;
import fr.stp_ws.presentation.error.FieldErrorCollector;
import fr.stp_ws.presentation.exception.UnauthorizedException;
import fr.stp_ws.presentation.validation.validator.BugReportValidator;
import jakarta.ws.rs.core.SecurityContext;

/**
 * Bug report endpoint tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
class BugReportEndpointTest {

	private BugReportEndpoint bugReportEndpoint;
	private BugReportValidator validator;
	private IBugReportUC bugReportUC;
	private SecurityContext securityContext;

	/**
	 * Set up test fixtures
	 *
	 * @throws Exception
	 */
	@BeforeEach
	void setUp() throws Exception {
		// Wire mocks into endpoint
		validator = mock(BugReportValidator.class);
		bugReportUC = mock(IBugReportUC.class);
		securityContext = mock(SecurityContext.class);
		Principal principal = () -> String.valueOf(TestConstants.ID);
		when(securityContext.getUserPrincipal()).thenReturn(principal);
		when(validator.validate(any(InputStream.class), anyString(), anyString()))
				.thenReturn(new FieldErrorCollector());
		bugReportEndpoint = new BugReportEndpoint(validator, bugReportUC);
		// Inject the mocked SecurityContext
		Field securityContextField = BugReportEndpoint.class.getDeclaredField("securityContext");
		securityContextField.setAccessible(true);
		securityContextField.set(bugReportEndpoint, securityContext);
	}

	/**
	 * Submit bug report tests
	 */
	@Nested
	@DisplayName("Submit bug report tests")
	class SubmitBugReportTests {

		/**
		 * Should collect bug report successfully
		 */
		@Test
		@DisplayName("Should collect bug report successfully")
		void shouldCollectBugReportSuccessfully() throws FunctionalException, TechnicalException {
			// Given
			InputStream logFile = new ByteArrayInputStream("Content".getBytes());
			FormDataContentDisposition logDetail = mock(FormDataContentDisposition.class);
			String logName = "error.log";
			String description = "Description";
			when(logDetail.getFileName()).thenReturn(logName);
			BugReportResponse expectedResponse = new BugReportResponse(true);
			when(bugReportUC.collectBugReport(eq(TestConstants.ID), any(InputStream.class), eq(logName),
					eq(description))).thenReturn(expectedResponse);
			// When
			BugReportResponse response = bugReportEndpoint.collectBugReport(logFile, logDetail, description);
			// Then
			assertNotNull(response);
			assertTrue(response.isCollected());
			assertNotNull(response.getDate());
			verify(bugReportUC).collectBugReport(eq(TestConstants.ID), any(InputStream.class), eq(logName),
					eq(description));
		}

		/**
		 * Should throw exception during collection
		 */
		@Test
		@DisplayName("Should throw exception during collection")
		void shouldThrowExceptionDuringCollection() throws FunctionalException, TechnicalException {
			// Given
			InputStream logFile = new ByteArrayInputStream("Content".getBytes());
			FormDataContentDisposition logDetail = mock(FormDataContentDisposition.class);
			String description = "Description";
			when(logDetail.getFileName()).thenReturn("error.log");
			when(bugReportUC.collectBugReport(anyInt(), any(InputStream.class), anyString(), anyString()))
					.thenThrow(new TechnicalException("Simulated error"));
			// When & Then
			TechnicalException exception = assertThrows(TechnicalException.class,
					() -> bugReportEndpoint.collectBugReport(logFile, logDetail, description));
			assertEquals("Simulated error", exception.getMessage());
		}

		/**
		 * Should throw exception for unauthenticated user
		 */
		@Test
		@DisplayName("Should throw exception for unauthenticated user")
		void shouldThrowExceptionForUnauthenticatedUser() throws FunctionalException, TechnicalException {
			// Given
			when(securityContext.getUserPrincipal()).thenReturn(null);
			InputStream logFile = new ByteArrayInputStream("Content".getBytes());
			FormDataContentDisposition logDetail = mock(FormDataContentDisposition.class);
			String description = "Description";
			// When & Then
			assertThrows(UnauthorizedException.class,
					() -> bugReportEndpoint.collectBugReport(logFile, logDetail, description));
		}
	}
}
