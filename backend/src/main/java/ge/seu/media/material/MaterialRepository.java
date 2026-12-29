package ge.seu.media.material;

import ge.seu.media.material.dto.ReviewRow;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface MaterialRepository extends Repository<Material, Long> {

	// საჯარო სია: მხოლოდ გამოქვეყნებული მასალა. საერთო ნაკადში (მთავარი გვერდი) SEU Stories არ ერევა,
	// ავტორის ძებნასა და პროფილში კი ჩანს. პროფილშია, რაც მომხმარებელმა ატვირთა ან რაშიც მისი მეილია მითითებული.
	@EntityGraph(attributePaths = "section")
	@Query("""
			select m from Material m
			where m.status = ge.seu.media.material.MaterialStatus.PUBLISHED
			  and (m.section.code = :section or (:section is null
			    and (:author <> '' or :profile <> '' or m.section.code <> ge.seu.media.material.SectionCode.STORIES)))
			  and (:year is null or m.academicYear = :year)
			  and (:semester is null or m.semester = :semester)
			  and (:profile = '' or exists (
			        select 1 from User u
			        where u.profileCode = :profile and u.roleState <> ge.seu.media.user.RoleState.UNCONFIRMED
			          and (m.createdBy = u or exists (
			                select 1 from Material y join y.authors b where y = m and b.author.email = u.email))))
			  and (:author = '' or exists (
			        select 1 from Material x join x.authors a
			        where x = m
			          and (locate(:author, lower(concat(a.author.firstName, ' ', a.author.lastName))) > 0
			            or locate(:author, lower(concat(a.author.lastName, ' ', a.author.firstName))) > 0)))
			""")
	Page<Material> findPublished(SectionCode section, Integer year, Semester semester, String author, String profile,
			Pageable pageable);

	@EntityGraph(attributePaths = "section")
	Optional<Material> findByPublicIdAndStatus(String publicId, MaterialStatus status);

	// ქვემოთ სამი: მხოლოდ ადმინისტრატორისთვის, ყველა სტატუსი.
	@EntityGraph(attributePaths = "section")
	Page<Material> findAll(Pageable pageable);

	@EntityGraph(attributePaths = "section")
	Optional<Material> findByPublicId(String publicId);

	// ქვემოთ ორი: მხოლოდ საკუთარი მასალა.
	@EntityGraph(attributePaths = "section")
	Page<Material> findByCreatedById(Long userId, Pageable pageable);

	@EntityGraph(attributePaths = "section")
	Optional<Material> findByPublicIdAndCreatedById(String publicId, Long userId);

	// განსახილველი: ახალი მასალა, შესწორება, ადმინისთვის კი (all) მოხსნა და წაშლაც. რედაქტორს საკუთარი არ უჩანს.
	@Query(value = """
			select new ge.seu.media.material.dto.ReviewRow(m.publicId, coalesce(e.title, m.title), m.section.brand,
			  c.firstName, c.lastName, coalesce(r.requestedAt, e.submittedAt, m.submittedAt), e.id, r.kind)
			from Material m
			left join m.createdBy c
			left join MaterialEdit e on e.material = m and e.status = ge.seu.media.material.MaterialStatus.PENDING
			left join MaterialRemoval r on r.material = m and r.decisionComment is null and :all = true
			where (m.status = ge.seu.media.material.MaterialStatus.PENDING or e.id is not null or r.id is not null)
			  and (:all = true or c.id is null or c.id <> :reviewerId)
			order by coalesce(r.requestedAt, e.submittedAt, m.submittedAt), m.id
			""", countQuery = """
			select count(m)
			from Material m
			left join m.createdBy c
			left join MaterialEdit e on e.material = m and e.status = ge.seu.media.material.MaterialStatus.PENDING
			left join MaterialRemoval r on r.material = m and r.decisionComment is null and :all = true
			where (m.status = ge.seu.media.material.MaterialStatus.PENDING or e.id is not null or r.id is not null)
			  and (:all = true or c.id is null or c.id <> :reviewerId)
			""")
	Page<ReviewRow> findPending(long reviewerId, boolean all, Pageable pageable);

	@Query("""
			select count(m)
			from Material m
			left join m.createdBy c
			left join MaterialEdit e on e.material = m and e.status = ge.seu.media.material.MaterialStatus.PENDING
			left join MaterialRemoval r on r.material = m and r.decisionComment is null and :all = true
			where (m.status = ge.seu.media.material.MaterialStatus.PENDING or e.id is not null or r.id is not null)
			  and (:all = true or c.id is null or c.id <> :reviewerId)
			""")
	long countPending(long reviewerId, boolean all);

	// ჩაკეტვა: ამტვირთავის შესწორება და ადმინის გამოქვეყნება ერთმანეთს ვერ გადაფარავს.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select m from Material m where m.publicId = :publicId")
	Optional<Material> findForUpdate(String publicId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			select m from Material m
			where m.createdBy.id = :userId
			  and (m.status = ge.seu.media.material.MaterialStatus.PENDING
			    or exists (select 1 from MaterialEdit e
			               where e.material = m and e.status = ge.seu.media.material.MaterialStatus.PENDING)
			    or exists (select 1 from MaterialRemoval r where r.material = m and r.decisionComment is null))
			""")
	List<Material> findPendingForUpdate(long userId);

	Material save(Material material);

	void delete(Material material);

	@Query("""
			select distinct m.academicYear from Material m
			where m.status = ge.seu.media.material.MaterialStatus.PUBLISHED
			  and (:section is null or m.section.code = :section)
			order by m.academicYear desc
			""")
	List<Integer> findPublishedYears(SectionCode section);
}
