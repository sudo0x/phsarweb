package com.sphaweb.catalog;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record Listing(
    @NotNull Catalog design,
    @Min(1) @Max(9999) int setup,
    @Min(0) @Max(999) int monthly,
    boolean active) {}
