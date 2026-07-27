package fr.stp_ws.application.repository;

import fr.stp_ws.domain.exception.FunctionalException;
import fr.stp_ws.domain.exception.TechnicalException;

/**
 * Bug report repository interface
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public interface IBugReportRepo {

	/**
	 * Add a bug report
	 *
	 * @param userId      Integer
	 * @param logName     String
	 * @param description String
	 * @throws FunctionalException
	 * @throws TechnicalException
	 */
	public void add(Integer userId, String logName, String description) throws FunctionalException, TechnicalException;
}
