package ge.seu.media.analytics;

import ge.seu.media.analytics.dto.AnalyticsRow;
import ge.seu.media.material.Material;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface AnalyticsRepository extends Repository<Material, Long> {

	// ყველა სექციის მასალა ითვლება (BRD 15). publishedAt რჩება დეაქტივაციის შემდეგაც.
	@Query(value = """
			select new ge.seu.media.analytics.dto.AnalyticsRow(u.id, u.firstName, u.lastName, u.email,
			  sum(case when m.publishedAt is not null then 1L else 0L end),
			  sum(case when m.status = ge.seu.media.material.MaterialStatus.REJECTED then 1L else 0L end),
			  count(m))
			from Material m join m.createdBy u
			group by u.id, u.firstName, u.lastName, u.email
			order by u.lastName, u.firstName, u.id
			""", countQuery = "select count(distinct m.createdBy) from Material m")
	Page<AnalyticsRow> perUploader(Pageable pageable);
}
