package com.sphaweb.inquiry;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class InquiryController {
  private final InquiryRepository inquiries;

  InquiryController(InquiryRepository inquiries) {
    this.inquiries = inquiries;
  }

  record Message(
      @NotBlank @Size(max = 120) String contact, @NotBlank @Size(max = 1000) String message) {}

  @PostMapping("/public/inquiries")
  void inquire(@Valid @RequestBody Message message) {
    inquiries.insert(message.contact(), message.message());
  }

  @GetMapping("/staff/inquiries")
  List<InquiryRepository.Inquiry> inbox() {
    return inquiries.inbox();
  }

  @PutMapping("/staff/inquiries/{id}")
  void resolve(@PathVariable UUID id, @RequestParam boolean handled) {
    inquiries.resolve(id, handled);
  }
}
