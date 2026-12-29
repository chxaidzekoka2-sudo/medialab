package ge.seu.media.material;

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

	// საჯარო სია: მხოლოდ გამოქვეყნებული მასალა.
	@EntityGraph(attributePaths = "section")
	@Query("""
			select m from Material m
			where m.status = ge.seu.media.material.MaterialStatus.PUBLISHED
			  and (:section is null or m.section.code = :section)
			  and (:year is null or m.academicYear = :year)
			  and (:semester is null or m.semester = :semester)
			  and (:author = '' or exists (
			        select 1 from Material x join x.authors a
			        where x = m
			          and (locate(:author, lower(concat(a.author.firstName, ' ', a.author.lastName))) > 0
			            or locate(:author, lower(concat(a.author.lastName, ' ', a.author.firstName))) > 0)))
			""")
	Page<Material> findPublished(SectionCode section, Integer year, Semester semester, String author, Pageable pageable);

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

	// განსახილველი: რედაქტორს საკუთარი არ უჩანს.
	@EntityGraph(attributePaths = { "section", "createdBy" })
	@Query("""
			select m from Material m
			where m.status = ge.seu.media.material.MaterialStatus.PENDING
			  and (:all = true or m.createdBy is null or m.createdBy.id <> :reviewerId)
			""")
	Page<Material> findPending(long reviewerId, boolean all, Pageable pageable);

	@Query("""
			select count(m) from Material m
			where m.status = ge.seu.media.material.MaterialStatus.PENDING
			  and (:all = true or m.createdBy is null or m.createdBy.id <> :reviewerId)
			""")
	long countPending(long reviewerId, boolean all);

	// ჩაკეტვა: ამტვირთავის შესწორება და ადმინის გამოქვეყნება ერთმანეთს ვერ გადაფარავს.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select m from Material m where m.publicId = :publicId")
	Optional<Material> findForUpdate(String publicId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			select m from Material m
			where m.createdBy.id = :userId and m.status = ge.seu.media.material.MaterialStatus.PENDING
			""")
	List<Material> findPendingForUpdate(long userId);

	Material save(Material material);

	@Query("""
			select distinct m.academicYear from Material m
			where m.status = ge.seu.media.material.MaterialStatus.PUBLISHED
			  and (:section is null or m.section.code = :section)
			order by m.academicYear desc
			""")
	List<Integer> findPublishedYears(SectionCode section);
}
