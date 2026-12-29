package ge.seu.media.material.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// დაბრუნებასაც და უარყოფასაც ახსნა სჭირდება.
public record DecisionRequest(@NotBlank @Size(max = 2000) String comment) {
}
