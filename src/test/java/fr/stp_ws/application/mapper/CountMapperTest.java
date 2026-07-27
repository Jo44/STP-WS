package fr.stp_ws.application.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.stp_ws.domain.model.dto.resource.response.CountDTO;
import fr.stp_ws.fixtures.TestConstants;

/**
 * Count mapper tests
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@ExtendWith(MockitoExtension.class)
class CountMapperTest {

	@InjectMocks
	private CountMapper countMapper;

	/**
	 * Map count to DTO tests
	 */
	@Nested
	@DisplayName("Map count to DTO tests")
	class ToDTOTests {

		/**
		 * Should map positive count to DTO
		 */
		@Test
		@DisplayName("Should map positive count to DTO")
		void shouldMapPositiveCountToDTO() {
			// When
			CountDTO countDTO = countMapper.toDTO(TestConstants.TOTAL_COMMENTS);
			// Then
			assertNotNull(countDTO);
			assertEquals(TestConstants.TOTAL_COMMENTS, countDTO.getCount());
		}

		/**
		 * Should map zero count to DTO
		 */
		@Test
		@DisplayName("Should map zero count to DTO")
		void shouldMapZeroCountToDTO() {
			// When
			CountDTO countDTO = countMapper.toDTO(0);
			// Then
			assertNotNull(countDTO);
			assertEquals(0, countDTO.getCount());
		}

		/**
		 * Should return null when count is null
		 */
		@Test
		@DisplayName("Should return null when count is null")
		void shouldReturnNullWhenCountIsNull() {
			// When
			CountDTO countDTO = countMapper.toDTO(null);
			// Then
			assertNull(countDTO);
		}
	}
}
