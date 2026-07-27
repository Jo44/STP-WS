package fr.stp_ws.application.mapper;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.stp_ws.domain.model.dto.resource.response.CountDTO;

/**
 * Count mapper
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class CountMapper {

	private static final Logger LOGGER = LogManager.getLogger(CountMapper.class);

	/**
	 * Constructor
	 */
	public CountMapper() {
		super();
	}

	/**
	 * Map count to DTO
	 *
	 * @param count Integer
	 * @return CountDTO
	 */
	public CountDTO toDTO(Integer count) {
		if (count == null) {
			return null;
		}
		LOGGER.debug("Mapping count to DTO");
		CountDTO countDTO = new CountDTO();
		countDTO.setCount(count);
		return countDTO;
	}
}
