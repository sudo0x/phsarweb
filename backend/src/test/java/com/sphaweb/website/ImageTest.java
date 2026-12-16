package com.sphaweb.website;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class ImageTest {
  @Test
  void imageDecoderValidatesActualBytes() throws Exception {
    assertThrows(
        IOException.class,
        () -> ImageCodec.normalize(new ByteArrayInputStream("not a photo".getBytes())));
    var out = new ByteArrayOutputStream();
    ImageIO.write(new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB), "jpeg", out);
    var photo = ImageCodec.normalize(new ByteArrayInputStream(out.toByteArray()));
    assertEquals("image/jpeg", photo.type());
  }
}
