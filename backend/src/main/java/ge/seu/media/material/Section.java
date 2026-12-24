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

	private String logoUrl;

	// ადმინი ცვლის სახელს, ბრენდს, რიგს და ლოგოს; ახალი განყოფილება არ ემატება (TD-2.19).
	public void edit(String brand, String nameGe, int position, String logoUrl) {
		this.brand = brand;
		this.nameGe = nameGe;
		this.position = position;
		this.logoUrl = logoUrl;
	}

	public int getPosition() {
		return position;
	}

	public String getLogoUrl() {
		return logoUrl;
	}

	public SectionCode getCode() {
		return code;
	}

	public String getBrand() {
		return brand;
	}

	public String getNameGe() {
		return nameGe;
	}
}
