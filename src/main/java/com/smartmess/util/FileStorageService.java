package com.smartmess.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Component
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp", "gif");

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.upload.dir:uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadRoot);
        } catch (IOException e) {
            throw new IllegalStateException("Could not initialize upload directory", e);
        }
    }

    /**
     * Stores an uploaded image file under a subfolder and returns its public URL path (e.g. /uploads/complaints/uuid.jpg).
     */
    public String storeImage(MultipartFile file, String subFolder) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String ext = "";
        int dotIdx = original.lastIndexOf('.');
        if (dotIdx >= 0 && dotIdx < original.length() - 1) {
            ext = original.substring(dotIdx + 1).toLowerCase();
        }
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Only image files (PNG, JPG, JPEG, WEBP, GIF) are allowed.");
        }

        try {
            Path folderPath = uploadRoot.resolve(subFolder).normalize();
            Files.createDirectories(folderPath);
            String filename = UUID.randomUUID() + "." + ext;
            Path target = folderPath.resolve(filename).normalize();
            if (!target.startsWith(uploadRoot)) {
                throw new SecurityException("Invalid file destination path.");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return "/uploads/" + subFolder + "/" + filename;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store uploaded image.", e);
        }
    }
}
