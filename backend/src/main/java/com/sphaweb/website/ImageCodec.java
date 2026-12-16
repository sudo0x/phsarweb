package com.sphaweb.website;

import java.io.*;
import java.util.Locale;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

final class ImageCodec {
  private ImageCodec() {}

  record Photo(String type, byte[] body) {}

  static Photo normalize(InputStream input) throws IOException {
    try (var stream = new MemoryCacheImageInputStream(input)) {
      var readers = ImageIO.getImageReaders(stream);
      if (!readers.hasNext()) throw new IOException();
      var reader = readers.next();
      try {
        String format = reader.getFormatName().toLowerCase(Locale.ROOT);
        if (!Set.of("jpeg", "png").contains(format)) throw new IOException();
        reader.setInput(stream, true, true);
        if ((long) reader.getWidth(0) * reader.getHeight(0) > 6000000L) throw new IOException();
        var bytes = new ByteArrayOutputStream();
        if (!ImageIO.write(reader.read(0), format, bytes) || bytes.size() > 4000000)
          throw new IOException();
        return new Photo("image/" + format, bytes.toByteArray());
      } finally {
        reader.dispose();
      }
    }
  }
}
