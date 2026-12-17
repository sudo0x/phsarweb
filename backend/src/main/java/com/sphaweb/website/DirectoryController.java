package com.sphaweb.website;

import com.sphaweb.catalog.Catalog;
import com.sphaweb.common.Results;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff/sites")
class DirectoryController {
  private final StaffDirectory directory;

  DirectoryController(StaffDirectory directory) {
    this.directory = directory;
  }

  @GetMapping
  Results<StaffDirectory.Entry> list(
      @RequestParam(defaultValue = "") String query,
      @RequestParam(required = false) Site.Status status,
      @RequestParam(defaultValue = "ALL") StaffDirectory.Scope scope,
      @RequestParam(defaultValue = "") List<Catalog> designs,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "25") int size) {
    return directory.search(query, status, scope, designs, page, size);
  }

  @GetMapping("/totals")
  StaffDirectory.Totals totals() {
    return directory.totals();
  }
}
