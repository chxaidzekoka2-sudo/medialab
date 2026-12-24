package ge.seu.media.material;

import ge.seu.media.auth.CurrentActor;
import ge.seu.media.material.dto.DecisionRequest;
import ge.seu.media.material.dto.QueuePageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// რედაქტორი და ადმინი (ReviewService ამოწმებს).
@RestController
@RequestMapping("/panel/review")
public class ReviewController {

	private final ReviewService service;
	private final CurrentActor actor;

	public ReviewController(ReviewService service, CurrentActor actor) {
		this.service = service;
		this.actor = actor;
	}

	@GetMapping
	public QueuePageResponse queue(@PageableDefault(size = 20) Pageable pageable) {
		return service.queue(pageable, actor.get());
	}

	@PostMapping("/{publicId}/approve")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void approve(@PathVariable String publicId) {
		service.approve(publicId, actor.get());
	}

	@PostMapping("/{publicId}/return")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void sendBack(@PathVariable String publicId, @Valid @RequestBody DecisionRequest body) {
		service.sendBack(publicId, body.comment(), actor.get());
	}

	@PostMapping("/{publicId}/reject")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void reject(@PathVariable String publicId, @Valid @RequestBody DecisionRequest body) {
		service.reject(publicId, body.comment(), actor.get());
	}
}
