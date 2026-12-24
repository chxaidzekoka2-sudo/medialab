package ge.seu.media.material;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ge.seu.media.user.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.Repository;

public interface MaterialRepository extends Repository<Material, Long> {

	// საჯარო სია: მხოლოდ გამოქვეყნებული მასალა.
	@EntityGraph(attributePaths = "section")
	@Query("""
			select m from Material m
			where m.status = ge.seu.media.material.MaterialStatus.PUBLISHED
			  and (:section is null or m.section.code = :section)
			  and (:year is null or m.academicYear = :year)
			  and (:semester is null or m.semester = :semester)
			  and (:home = false or m.section.code <> ge.seu.media.material.SectionCode.STORIES)
			  and (:profile = '' or exists (
			        select 1 from User u
			        where u.profileCode = :profile
			          and (m.createdBy = u or exists (
			                select 1 from Material y join y.authors b
			                where y = m and b.author.email = u.email))))
			  and (:author = '' or exists (
			        select 1 from Material x join x.authors a
			        where x = m
			          and (locate(:author, lower(concat(a.author.firstName, ' ', a.author.lastName))) > 0
			            or locate(:author, lower(concat(a.author.lastName, ' ', a.author.firstName))) > 0)))
			""")
	// home: მთავარი გვერდის ნაკადი, SEU Stories-ის გარეშე (BRD 15). ძებნაში და პროფილში სტატიები ჩანს.
	// profile: მომხმარებლის ატვირთული ან ის, სადაც ავტორის მეილი მისია (TD-18.5).
	Page<Material> findPublished(SectionCode section, Integer year, Semester semester, String author, boolean home,
			String profile, Pageable pageable);

	// მხოლოდ გამოქვეყნებული: სხვა სტატუსის მასალა საჯაროდ არ არსებობს.
	@EntityGraph(attributePaths = "section")
	Optional<Material> findByPublicIdAndStatus(String publicId, MaterialStatus status);

	// ქვემოთ სამი: მხოლოდ ადმინისტრატორისთვის, ყველა სტატუსი.
	@EntityGraph(attributePaths = "section")
	Page<Material> findAll(Pageable pageable);

	@EntityGraph(attributePaths = "section")
	Optional<Material> findByPublicId(String publicId);

	Material save(Material material);

	void delete(Material material);

	// ჩაკეტვა: ორი რედაქტორი ერთ მასალაზე სხვადასხვა გადაწყვეტილებას ვერ ჩაწერს.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select m from Material m where m.publicId = :publicId")
	Optional<Material> findForUpdate(@Param("publicId") String publicId);

	// ამტვირთველის საკუთარი მასალები, ყველა სტატუსი.
	@EntityGraph(attributePaths = "section")
	Page<Material> findByCreatedBy(User createdBy, Pageable pageable);

	// რედაქტორის რიგი: გაგზავნილი მასალა და შესწორების მოთხოვნა. საკუთარი არ ჩანს (exclude), ძველი პირველია.
	@EntityGraph(attributePaths = { "section", "createdBy" })
	@Query(value = """
			select m from Material m
			where (m.status = ge.seu.media.material.MaterialStatus.PENDING
			       or m.requestKind = ge.seu.media.material.RequestKind.EDIT)
			  and (:exclude is null or m.createdBy is null or m.createdBy.id <> :exclude)
			order by coalesce(m.requestedAt, m.submittedAt), m.id
			""", countQuery = """
			select count(m) from Material m
			where (m.status = ge.seu.media.material.MaterialStatus.PENDING
			       or m.requestKind = ge.seu.media.material.RequestKind.EDIT)
			  and (:exclude is null or m.createdBy is null or m.createdBy.id <> :exclude)
			""")
	Page<Material> findReviewQueue(@Param("exclude") Long exclude, Pageable pageable);

	// ადმინის რიგი: დეაქტივაციისა და წაშლის მოთხოვნები.
	@EntityGraph(attributePaths = { "section", "createdBy" })
	@Query(value = """
			select m from Material m
			where m.requestKind in (ge.seu.media.material.RequestKind.DEACTIVATE, ge.seu.media.material.RequestKind.DELETE)
			order by m.requestedAt, m.id
			""", countQuery = """
			select count(m) from Material m
			where m.requestKind in (ge.seu.media.material.RequestKind.DEACTIVATE, ge.seu.media.material.RequestKind.DELETE)
			""")
	Page<Material> findRemovalRequests(Pageable pageable);

	@Query("""
			select distinct m.academicYear from Material m
			where m.status = ge.seu.media.material.MaterialStatus.PUBLISHED
			  and (:section is null or m.section.code = :section)
			order by m.academicYear desc
			""")
	List<Integer> findPublishedYears(SectionCode section);
}
