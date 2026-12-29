package ge.seu.media.material;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "section")
public class Section {

	@Id
	@Enumerated(EnumType.STRING)
	private SectionCode code;

	private String brand;

	@Column(name = "name_ge")
	private String nameGe;

	private int position;

	// null: ლოგო ჯერ არ არის ატვირთული.
	private String logoUrl;

	public SectionCode getCode() {
		return code;
	}

	public String getBrand() {
		return brand;
	}

	public String getNameGe() {
		return nameGe;
	}

	public String getLogoUrl() {
		return logoUrl;
	}

	public void edit(String brand, String nameGe, String logoUrl, int position) {
		this.brand = brand;
		this.nameGe = nameGe;
		this.logoUrl = logoUrl;
		this.position = position;
	}
}
