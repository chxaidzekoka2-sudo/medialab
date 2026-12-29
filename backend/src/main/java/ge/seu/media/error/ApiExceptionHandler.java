package ge.seu.media.error;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiError badParameter(MethodArgumentTypeMismatchException e) {
		return new ApiError("BAD_REQUEST");
	}

	@ExceptionHandler({ MethodArgumentNotValidException.class, HttpMessageNotReadableException.class })
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiError badBody(Exception e) {
		return new ApiError("BAD_REQUEST");
	}

	@ExceptionHandler(AuthenticationException.class)
	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	ApiError wrongCredentials(AuthenticationException e) {
		return new ApiError("WRONG_CREDENTIALS");
	}

	@ExceptionHandler(InvalidInputException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiError invalidInput(InvalidInputException e) {
		return new ApiError("BAD_REQUEST");
	}

	@ExceptionHandler(InvalidTokenException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiError invalidToken(InvalidTokenException e) {
		return new ApiError("INVALID_TOKEN");
	}

	@ExceptionHandler(EmailDomainException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiError emailDomain(EmailDomainException e) {
		return new ApiError("EMAIL_DOMAIN");
	}

	@ExceptionHandler(EmailNotConfirmedException.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	ApiError notConfirmed(EmailNotConfirmedException e) {
		return new ApiError("EMAIL_NOT_CONFIRMED");
	}

	@ExceptionHandler(TooManyRequestsException.class)
	@ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
	ApiError tooMany(TooManyRequestsException e) {
		return new ApiError("TOO_MANY");
	}

	@ExceptionHandler(LastAdminException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	ApiError lastAdmin(LastAdminException e) {
		return new ApiError("LAST_ADMIN");
	}

	@ExceptionHandler(EmailTakenException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	ApiError emailTaken(EmailTakenException e) {
		return new ApiError("EMAIL_TAKEN");
	}

	@ExceptionHandler(UploadException.class)
	ResponseEntity<ApiError> upload(UploadException e) {
		return ResponseEntity.status(e.status()).body(new ApiError(e.code()));
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	@ResponseStatus(HttpStatus.CONTENT_TOO_LARGE)
	ApiError tooLarge(MaxUploadSizeExceededException e) {
		return new ApiError("TOO_LARGE");
	}

	@ExceptionHandler(IncompleteException.class)
	@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
	ApiError incomplete(IncompleteException e) {
		return new ApiError("INCOMPLETE");
	}

	@ExceptionHandler(ConfirmationRequiredException.class)
	@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
	ApiError confirmationRequired(ConfirmationRequiredException e) {
		return new ApiError("CONFIRMATION_REQUIRED");
	}

	@ExceptionHandler(ConflictException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	ApiError conflict(ConflictException e) {
		return new ApiError("CONFLICT");
	}

	@ExceptionHandler(NotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	ApiError notFound(NotFoundException e) {
		return new ApiError("NOT_FOUND");
	}

	@ExceptionHandler(DataAccessException.class)
	@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
	ApiError database(DataAccessException e) {
		return new ApiError("DATABASE_UNAVAILABLE");
	}
}
