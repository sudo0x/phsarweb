package com.sphaweb.common;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
class ApiErrors {
  @ExceptionHandler(ResponseStatusException.class)
  ProblemDetail rejected(ResponseStatusException ex) {
    var status = HttpStatus.valueOf(ex.getStatusCode().value());
    var code = ex.getReason();
    return problem(status, code != null && code.matches("[A-Z_]+") ? code : status.name());
  }

  @ExceptionHandler(OptimisticLockingFailureException.class)
  ProblemDetail stale() {
    return problem(HttpStatus.CONFLICT, "STALE_VERSION");
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ProblemDetail conflict() {
    return problem(HttpStatus.CONFLICT, "DATA_CONFLICT");
  }

  @ExceptionHandler({
    MethodArgumentNotValidException.class,
    MethodArgumentTypeMismatchException.class,
    org.springframework.http.converter.HttpMessageNotReadableException.class
  })
  ProblemDetail invalid() {
    return problem(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
  }

  private ProblemDetail problem(HttpStatus status, String code) {
    var result = ProblemDetail.forStatus(status);
    result.setProperty("code", code);
    return result;
  }
}
