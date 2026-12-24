package ge.seu.media.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "app_user")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "first_name")
	private String firstName;

	@Column(name = "last_name")
	private String lastName;

	private String email;

	@Column(name = "password_hash")
	private String passwordHash;

	@Column(name = "google_subject")
	private String googleSubject;

	@Enumerated(EnumType.STRING)
	private Role role;

	@Enumerated(EnumType.STRING)
	@Column(name = "role_state")
	private RoleState roleState;

	@Column(name = "profile_code")
	private String profileCode;

	@Column(name = "rules_accepted_at")
	private Instant rulesAcceptedAt;

	@Column(name = "created_at")
	private Instant createdAt;

	protected User() {
	}

	public User(String email, RoleState roleState) {
		this.email = email;
		this.roleState = roleState;
		this.profileCode = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
		this.createdAt = Instant.now();
	}

	public void describe(String firstName, String lastName, Role role) {
		this.firstName = firstName;
		this.lastName = lastName;
		this.role = role;
	}

	public void changePassword(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	// Google-ის მუდმივი იდენტიფიკატორი: შემდეგ შესვლაზე მეილის შეცვლაც არ უშლის.
	public void linkGoogle(String subject) {
		this.googleSubject = subject;
	}

	public String getGoogleSubject() {
		return googleSubject;
	}

	public void acceptRules() {
		this.rulesAcceptedAt = Instant.now();
	}

	public void changeState(RoleState roleState) {
		this.roleState = roleState;
	}

	// მეილის დადასტურების შემდეგ მომხმარებელი ადმინის რიგში დგება.
	public void confirmEmail() {
		if (roleState == RoleState.UNCONFIRMED) {
			roleState = RoleState.REQUESTED;
		}
	}

	public Long getId() {
		return id;
	}

	public String getFirstName() {
		return firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public String getEmail() {
		return email;
	}

	public String getProfileCode() {
		return profileCode;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public Role getRole() {
		return role;
	}

	public RoleState getRoleState() {
		return roleState;
	}
}
