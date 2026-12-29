package ge.seu.media.material.dto;

import ge.seu.media.material.MaterialEdit;
import ge.seu.media.material.MaterialRemoval;
import ge.seu.media.material.MaterialStatus;
import ge.seu.media.material.RemovalKind;

// მასალის შესწორება და მოხსნის ან წაშლის მოთხოვნა; რაც არ არის, null-ია.
// removal removalComment-ის გარეშე ნიშნავს, რომ მოთხოვნა ელოდება.
public record ChangeResponse(MaterialStatus editStatus, String editComment, RemovalKind removal,
		String removalComment) {

	public static ChangeResponse of(MaterialEdit edit, MaterialRemoval removal) {
		return new ChangeResponse(edit == null ? null : edit.getStatus(), edit == null ? null : edit.getDecisionComment(),
				removal == null ? null : removal.getKind(), removal == null ? null : removal.getDecisionComment());
	}
}
