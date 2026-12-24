package ge.seu.media.material.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// დაბრუნების ან უარყოფის მიზეზი: ამტვირთველს უჩანს.
public record DecisionRequest(@NotBlank @Size(max = 2000) String comment) {
}
