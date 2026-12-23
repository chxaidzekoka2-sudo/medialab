package ge.seu.media.material;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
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

	// მხოლოდ გამოქვეყნებული: სხვა სტატუსის მასალა საჯაროდ არ არსებობს.
	@EntityGraph(attributePaths = "section")
	Optional<Material> findByPublicIdAndStatus(String publicId, MaterialStatus status);

	// ქვემოთ სამი: მხოლოდ ადმინისტრატორისთვის, ყველა სტატუსი.
	@EntityGraph(attributePaths = "section")
	Page<Material> findAll(Pageable pageable);

	@EntityGraph(attributePaths = "section")
	Optional<Material> findByPublicId(String publicId);

	Material save(Material material);

	@Query("""
			select distinct m.academicYear from Material m
			where m.status = ge.seu.media.material.MaterialStatus.PUBLISHED
			  and (:section is null or m.section.code = :section)
			order by m.academicYear desc
			""")
	List<Integer> findPublishedYears(SectionCode section);
}
