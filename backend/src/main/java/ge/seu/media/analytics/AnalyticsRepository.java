package ge.seu.media.analytics;

import ge.seu.media.analytics.dto.AnalyticsRow;
import ge.seu.media.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface AnalyticsRepository extends Repository<User, Long> {

	// ითვლება მოქმედებების ისტორიიდან: იქ გადაწყვეტილება მასალის წაშლის შემდეგაც რჩება.
	// მასალის პატრონი ისაა, ვინც ის დაამატა; ერთი მასალა ერთხელ ითვლება, თუნდაც ხელახლა გამოქვეყნდეს.
	// ჩანს ყველა აქტიური ამტვირთავი, არააქტიური კი მხოლოდ მაშინ, თუ მის მასალაზე გადაწყვეტილება არსებობს.
	@Query(value = """
			select new ge.seu.media.analytics.dto.AnalyticsRow(u.id, u.firstName, u.lastName, u.email,
			  coalesce(w.approved, 0L), coalesce(w.rejected, 0L))
			from User u
			left join (
			  select added.actor.id as userId,
			    count(distinct case when decided.action <> ge.seu.media.audit.AuditAction.MATERIAL_REJECTED
			      then decided.materialPublicId end) as approved,
			    count(distinct case when decided.action = ge.seu.media.audit.AuditAction.MATERIAL_REJECTED
			      then decided.materialPublicId end) as rejected
			  from AuditEntry added join AuditEntry decided on decided.materialPublicId = added.materialPublicId
			  where added.action = ge.seu.media.audit.AuditAction.MATERIAL_ADDED
			    and decided.action in (ge.seu.media.audit.AuditAction.MATERIAL_APPROVED,
			      ge.seu.media.audit.AuditAction.MATERIAL_PUBLISHED, ge.seu.media.audit.AuditAction.MATERIAL_REJECTED)
			  group by added.actor.id
			) w on w.userId = u.id
			where u.role = ge.seu.media.user.Role.UPLOADER
			  and (u.roleState = ge.seu.media.user.RoleState.ACTIVE or w.userId is not null)
			order by u.lastName, u.firstName, u.id
			""", countQuery = """
			select count(u) from User u
			where u.role = ge.seu.media.user.Role.UPLOADER
			  and (u.roleState = ge.seu.media.user.RoleState.ACTIVE or exists (
			    select 1
			    from AuditEntry added join AuditEntry decided on decided.materialPublicId = added.materialPublicId
			    where added.actor = u and added.action = ge.seu.media.audit.AuditAction.MATERIAL_ADDED
			      and decided.action in (ge.seu.media.audit.AuditAction.MATERIAL_APPROVED,
			        ge.seu.media.audit.AuditAction.MATERIAL_PUBLISHED, ge.seu.media.audit.AuditAction.MATERIAL_REJECTED)))
			""")
	Page<AnalyticsRow> findUploaders(Pageable pageable);
}
