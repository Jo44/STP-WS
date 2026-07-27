package fr.stp_ws.data.model;

import java.sql.Timestamp;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Bug report model
 *
 * @author Jo44
 * @version 1.0 (27/07/2026)
 * @since 27/07/2026
 */
@Entity
@Table(name = "bug_reports")
public class BugReport {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "owner", nullable = false)
	private User user;

	@Column(name = "log_name", length = 30, nullable = false)
	private String logName;

	@Column(name = "description", length = 500, nullable = false)
	private String description;

	@Column(name = "collect_date", nullable = false)
	private Timestamp collectDate;

	/**
	 * Constructor
	 */
	public BugReport() {
		super();
	}

	/**
	 * Constructor
	 *
	 * @param id          Integer
	 * @param user        User
	 * @param logName     String
	 * @param description String
	 * @param collectDate Timestamp
	 */
	public BugReport(Integer id, User user, String logName, String description, Timestamp collectDate) {
		this();
		this.id = id;
		this.user = user;
		this.logName = logName;
		this.description = description;
		this.collectDate = collectDate;

	}

	/**
	 * Equals
	 *
	 * @param object Object
	 * @return boolean
	 */
	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}
		if (object == null || getClass() != object.getClass()) {
			return false;
		}
		BugReport that = (BugReport) object;
		return id != null && id.equals(that.id);
	}

	/**
	 * Hash code
	 *
	 * @return int
	 */
	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	/* Getters / Setters */

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getLogName() {
		return logName;
	}

	public void setLogName(String logName) {
		this.logName = logName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Timestamp getCollectDate() {
		return collectDate;
	}

	public void setCollectDate(Timestamp collectDate) {
		this.collectDate = collectDate;
	}
}
