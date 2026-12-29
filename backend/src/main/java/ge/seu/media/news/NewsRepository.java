package ge.seu.media.news;

import ge.seu.media.material.Semester;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface NewsRepository extends Repository<News, Long> {

	@Query("""
			select n from News n
			where n.status = ge.seu.media.news.NewsStatus.PUBLISHED
			  and (:year is null or n.academicYear = :year)
			  and (:semester is null or n.semester = :semester)
			""")
	Page<News> findPublished(Integer year, Semester semester, Pageable pageable);

	Optional<News> findByPublicIdAndStatus(String publicId, NewsStatus status);

	// ქვემოთ: მხოლოდ ადმინისტრატორისთვის, ყველა სტატუსი.
	Page<News> findAll(Pageable pageable);

	Optional<News> findByPublicId(String publicId);

	News save(News news);

	void delete(News news);

	@Query("""
			select distinct n.academicYear from News n
			where n.status = ge.seu.media.news.NewsStatus.PUBLISHED
			order by n.academicYear desc
			""")
	List<Integer> findPublishedYears();
}
