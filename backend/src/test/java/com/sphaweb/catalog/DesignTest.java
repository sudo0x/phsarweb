package com.sphaweb.catalog;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

class DesignTest {
  @Test
  void everyRendererHasValidEditableContent() throws Exception {
    var mapper = new ObjectMapper();
    try (var factory = Validation.buildDefaultValidatorFactory()) {
      for (var design : Catalog.values()) {
        var sample = design.offer().sample();
        assertTrue(factory.getValidator().validate(sample).isEmpty(), design.name());
        design.validate(sample);
        assertEquals(design.hasSections(), !sample.sections().isEmpty());
        assertEquals(
            sample, mapper.readValue(mapper.writeValueAsBytes(sample), Catalog.Content.class));
      }
    }
  }

  @Test
  void previousContentRemainsReadable() throws Exception {
    var mapper = new ObjectMapper();
    var json = mapper.valueToTree(Catalog.CAFE.offer().sample());
    ((com.fasterxml.jackson.databind.node.ObjectNode) json).remove("sections");
    assertTrue(mapper.treeToValue(json, Catalog.Content.class).sections().isEmpty());
  }
}
