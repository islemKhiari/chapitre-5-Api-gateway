package esprit.canditature.exception;

import esprit.canditature.DTO.ErrorResponse;
import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ----- erreurs métier -----
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(ResourceNotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req);                 // 404
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> conflict(ConflictException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), req);                  // 409
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> integrity(DataIntegrityViolationException ex, HttpServletRequest req) {
        return build(HttpStatus.CONFLICT, "Ce candidat a déjà postulé à ce job", req); // 409
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> badRequest(BadRequestException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req);               // 400
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> unreadable(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "JSON invalide (date au format yyyy-MM-dd)", req); // 400
    }

    // ----- erreurs distantes Feign -----
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ErrorResponse> feignNotFound(FeignException.NotFound ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "Ressource distante introuvable", req); // 404
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<ErrorResponse> decode(DecodeException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_GATEWAY, "Réponse JSON illisible : " + ex.getMessage(), req); // 502
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<ErrorResponse> retryable(RetryableException ex, HttpServletRequest req) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Service distant injoignable : " + ex.getMessage(), req); // 503
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponse> feign(FeignException ex, HttpServletRequest req) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Service distant indisponible : " + ex.getMessage(), req); // 503
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String msg, HttpServletRequest req) {
        return ResponseEntity.status(status).body(
                new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(), msg, req.getRequestURI()));
    }
    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> unavailable(ServiceUnavailableException ex, HttpServletRequest req) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), req); // 503
    }
}