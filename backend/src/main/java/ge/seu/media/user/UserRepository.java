package ge.seu.media.user;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmail(String email);

	Optional<User> findByProfileCode(String profileCode);

	Optional<User> findByGoogleSubject(String googleSubject);

	boolean existsByRoleAndRoleState(Role role, RoleState roleState);

	Page<User> findByRoleState(RoleState roleState, Pageable pageable);

	List<User> findByRoleInAndRoleState(Collection<Role> roles, RoleState roleState);

	Page<User> findByRoleStateIn(Collection<RoleState> states, Pageable pageable);

	// ყველა აქტიური ადმინი იკეტება: ორი ადმინი ერთმანეთს ერთდროულად ვერ გააუქმებს.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select u from User u where u.role = ge.seu.media.user.Role.ADMIN"
			+ " and u.roleState = ge.seu.media.user.RoleState.ACTIVE order by u.id")
	List<User> findActiveAdminsForUpdate();

	// ჩაკეტვა: ორი ადმინი ერთ მოთხოვნაზე სხვადასხვა გადაწყვეტილებას ვერ ჩაწერს.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select u from User u where u.id = :id")
	Optional<User> findForUpdate(@Param("id") long id);
}
