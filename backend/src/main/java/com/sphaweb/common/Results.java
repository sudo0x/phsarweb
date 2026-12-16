package com.sphaweb.common;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public record Results<T>(List<T> items, int page, int size, boolean hasNext) {
  public static void validate(int page, int size) {
    if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_PAGE");
  }
}
