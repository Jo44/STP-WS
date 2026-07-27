package fr.stp_ws.domain.model.dto.auth.response;

/**
 * User DTO
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
public class UserDTO {

	private String name;
	private String email;
	private Boolean tourist;
	private String refreshToken;
	private String stpt;
	private String jwt;

	/**
	 * Constructor
	 */
	public UserDTO() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param name         String
	 * @param email        String
	 * @param tourist      Boolean
	 * @param refreshToken String
	 * @param stpt         String
	 * @param jwt          String
	 */
	public UserDTO(String name, String email, Boolean tourist, String refreshToken, String stpt, String jwt) {
		this();
		this.name = name;
		this.email = email;
		this.tourist = tourist;
		this.refreshToken = refreshToken;
		this.stpt = stpt;
		this.jwt = jwt;
	}

	/* Getters / Setters */

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Boolean getTourist() {
		return tourist;
	}

	public void setTourist(Boolean tourist) {
		this.tourist = tourist;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}

	public String getStpt() {
		return stpt;
	}

	public void setStpt(String stpt) {
		this.stpt = stpt;
	}

	public String getJwt() {
		return jwt;
	}

	public void setJwt(String jwt) {
		this.jwt = jwt;
	}
}
