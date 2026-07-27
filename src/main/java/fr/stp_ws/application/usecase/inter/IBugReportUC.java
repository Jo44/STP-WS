package fr.stp_ws.application.usecase.inter;

import java.io.InputStream;

import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;
import fr.stp_ws.domain.model.miscellaneous.BugReportResponse;

/**
 * Bug report use-cases interface
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public interface IBugReportUC {

	/**
	 * Collect bug report
	 *
	 * @param userId      Integer
	 * @param logFile     InputStream
	 * @param logName     String
	 * @param description String
	 * @return BugReportResponse
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public BugReportResponse collectBugReport(Integer userId, InputStream logFile, String logName, String description)
			throws FunctionalException, TechnicalException;
}
