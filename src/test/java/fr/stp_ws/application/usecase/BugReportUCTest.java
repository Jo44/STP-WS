package fr.stp_ws.application.usecase;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.stp_ws.application.repository.IBugReportRepo;
import fr.stp_ws.application.repository.IUserRepo;
import fr.stp_ws.application.usecase.impl.BugReportUC;
import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.miscellaneous.BugReportResponse;
import fr.stp_ws.fixtures.TestConstants;

/**
 * Bug report use-cases tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class BugReportUCTest {

	@InjectMocks
	private BugReportUC bugReportUC;
	@Mock
	private IUserRepo mockUserRepo;
	@Mock
	private IBugReportRepo mockBugReportRepo;

	/**
	 * Collect bug report tests
	 */
	@Nested
	@DisplayName("Collect bug report tests")
	class CollectBugReportTests {

		/**
		 * Should collect bug report successfully
		 */
		@Test
		@DisplayName("Should collect bug report successfully")
		void shouldCollectBugReportSuccessfully() throws FunctionalException, TechnicalException, IOException {
			// Given
			byte[] content = "Content".getBytes();
			InputStream logFile = new ByteArrayInputStream(content);
			doNothing().when(mockBugReportRepo).add(anyInt(), anyString(), anyString());
			// When
			BugReportResponse response = bugReportUC.collectBugReport(TestConstants.ID, logFile, TestConstants.LOG_NAME,
					TestConstants.DESCRIPTION);
			// Then
			assertNotNull(response);
			assertTrue(response.isCollected());
			assertNotNull(response.getDate());
			verify(mockBugReportRepo).add(TestConstants.ID, TestConstants.LOG_NAME, TestConstants.DESCRIPTION);
		}

		/**
		 * Should handle IO error when saving file
		 */
		@Test
		@DisplayName("Should handle IO error when saving file")
		void shouldHandleIOExceptionWhenSavingFile() throws FunctionalException, TechnicalException, IOException {
			// Given
			InputStream mockInputStream = mock(InputStream.class);
			when(mockInputStream.read(any(byte[].class))).thenThrow(new IOException("Simulated IO error"));
			// When & Then
			TechnicalException tex = assertThrows(TechnicalException.class,
					() -> bugReportUC.collectBugReport(TestConstants.ID, mockInputStream, TestConstants.LOG_NAME,
							TestConstants.DESCRIPTION));
			assertNotNull(tex.getMessage());
			verify(mockBugReportRepo, never()).add(anyInt(), anyString(), anyString());
		}

		/**
		 * Should reject invalid user identifier
		 */
		@Test
		@DisplayName("Should reject invalid user identifier")
		void shouldRejectInvalidUserIdentifier() throws FunctionalException, TechnicalException {
			// Given
			InputStream logFile = new ByteArrayInputStream("Content".getBytes());
			// When & Then
			assertThrows(FunctionalException.class, () -> bugReportUC.collectBugReport(TestConstants.INVALID_ID,
					logFile, TestConstants.LOG_NAME, TestConstants.DESCRIPTION));
			verify(mockBugReportRepo, never()).add(anyInt(), anyString(), anyString());
		}

		/**
		 * Should reject path traversal in log name
		 */
		@Test
		@DisplayName("Should reject path traversal in log name")
		void shouldRejectPathTraversalInLogName() throws FunctionalException, TechnicalException {
			// Given
			InputStream logFile = new ByteArrayInputStream("Content".getBytes());
			// When & Then
			assertThrows(FunctionalException.class, () -> bugReportUC.collectBugReport(TestConstants.ID, logFile,
					"..\\..\\evil.log", TestConstants.DESCRIPTION));
			verify(mockBugReportRepo, never()).add(anyInt(), anyString(), anyString());
		}

		/**
		 * Should reject missing log file
		 */
		@Test
		@DisplayName("Should reject missing log file")
		void shouldRejectMissingLogFile() throws FunctionalException, TechnicalException {
			// When & Then
			assertThrows(FunctionalException.class, () -> bugReportUC.collectBugReport(TestConstants.ID, null,
					TestConstants.LOG_NAME, TestConstants.DESCRIPTION));
			verify(mockBugReportRepo, never()).add(anyInt(), anyString(), anyString());
		}
	}
}
