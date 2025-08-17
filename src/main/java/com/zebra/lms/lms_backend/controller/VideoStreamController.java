package com.zebra.lms.lms_backend.controller;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.*;

@RestController
@RequestMapping("/stream/videos")
public class VideoStreamController {

    private final String VIDEO_DIR = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "videos";

    @GetMapping("/{fileName}")
    public ResponseEntity<StreamingResponseBody> streamVideo(
            @PathVariable String fileName,
            @RequestHeader(value = "Range", required = false) String rangeHeader) throws IOException {

        File videoFile = new File(VIDEO_DIR, fileName);
        if (!videoFile.exists()) {
            return ResponseEntity.notFound().build();
        }

        long fileLength = videoFile.length();
        long rangeStart = 0;
        long rangeEnd = fileLength - 1;

        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            String[] ranges = rangeHeader.substring(6).split("-");
            try {
                rangeStart = Long.parseLong(ranges[0]);
                if (ranges.length > 1) {
                    rangeEnd = Long.parseLong(ranges[1]);
                }
            } catch (NumberFormatException ignored) {}
        }

        if (rangeEnd > fileLength - 1) {
            rangeEnd = fileLength - 1;
        }

        long contentLength = rangeEnd - rangeStart + 1;
        RandomAccessFile raf = new RandomAccessFile(videoFile, "r");
        raf.seek(rangeStart);

        final long finalRangeStart = rangeStart;
        final long finalRangeEnd = rangeEnd;

        StreamingResponseBody responseStream = outputStream -> {
            try (raf; OutputStream out = outputStream) {
                byte[] buffer = new byte[1024 * 16]; // 16KB buffer
                long bytesToRead = contentLength;
                int len;
                while (bytesToRead > 0 && (len = raf.read(buffer, 0, (int) Math.min(buffer.length, bytesToRead))) != -1) {
                    out.write(buffer, 0, len);
                    bytesToRead -= len;
                }
            }
        };

        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Range", "bytes " + finalRangeStart + "-" + finalRangeEnd + "/" + fileLength);
        headers.set("Accept-Ranges", "bytes");

        return ResponseEntity.status(rangeHeader == null ? HttpStatus.OK : HttpStatus.PARTIAL_CONTENT)
                .headers(headers)
                .contentLength(contentLength)
                .contentType(MediaTypeFactory.getMediaType(videoFile.getName()).orElse(MediaType.APPLICATION_OCTET_STREAM))
                .body(responseStream);
    }
}
