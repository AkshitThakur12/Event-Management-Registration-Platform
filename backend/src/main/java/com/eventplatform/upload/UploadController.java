package com.eventplatform.upload;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/org/upload")
public class UploadController {
    private final Path uploadRoot;
    public UploadController(@Value("${app.upload-dir:uploads}") String dir) { uploadRoot = Paths.get(dir).toAbsolutePath().normalize(); }
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty() || !Objects.requireNonNullElse(file.getContentType(), "").startsWith("image/")) throw new IllegalArgumentException("Please upload an image");
        Files.createDirectories(uploadRoot); String name = UUID.randomUUID() + "-" + Paths.get(Objects.requireNonNull(file.getOriginalFilename())).getFileName(); Files.copy(file.getInputStream(), uploadRoot.resolve(name), StandardCopyOption.REPLACE_EXISTING); return Map.of("url", "/uploads/" + name);
    }
}
