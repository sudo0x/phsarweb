package com.sphaweb.website;

import com.sphaweb.website.ImageCodec.Photo;
import java.io.IOException;
import java.security.Principal;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class ImageController {
  private final ImageService service;

  ImageController(ImageService service) {
    this.service = service;
  }

  @PostMapping("/manage/{slug}/images")
  Map<String, String> upload(
      @PathVariable String slug, Principal user, @RequestParam MultipartFile file) {
    Photo photo;
    try (var in = file.getInputStream()) {
      photo = ImageCodec.normalize(in);
    } catch (IOException | IllegalArgumentException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }

    return Map.of("url", service.store(slug, user, photo));
  }

  @GetMapping("/public/images/{id}")
  ResponseEntity<byte[]> read(
      @PathVariable UUID id, @RequestParam(required = false) UUID review, Principal user) {

    var photo = service.read(id, review, user);
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .contentType(MediaType.parseMediaType(photo.type()))
        .body(photo.body());
  }
}
