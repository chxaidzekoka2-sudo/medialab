package ge.seu.media.material;

import java.util.List;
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
			""")
	Page<Material> findPublished(SectionCode section, Integer year, Semester semester, Pageable pageable);

	@Query("""
			select distinct m.academicYear from Material m
			where m.status = ge.seu.media.material.MaterialStatus.PUBLISHED
			  and (:section is null or m.section.code = :section)
			order by m.academicYear desc
			""")
	List<Integer> findPublishedYears(SectionCode section);
}
