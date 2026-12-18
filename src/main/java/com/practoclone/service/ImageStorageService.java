package com.practoclone.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;

import com.practoclone.util.FileUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageStorageService {

    private final Path uploadDirectory;

    public ImageStorageService(@Value("${app.upload.dir:${user.dir}/uploads}") String uploadDirectory) {
        this.uploadDirectory = Paths.get(uploadDirectory).toAbsolutePath().normalize();
    }

    public String store(MultipartFile imageFile) throws IOException {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }

        String extension = extensionFor(imageFile.getContentType());
        try (InputStream input = imageFile.getInputStream()) {
            if (!FileUtil.hasValidImageSignature(input, imageFile.getContentType())) {
                throw new InvalidImageException("Uploaded file is not a valid supported image.");
            }
        }

        Files.createDirectories(uploadDirectory);
        String fileName = UUID.randomUUID() + extension;
        Path destination = uploadDirectory.resolve(fileName).normalize();
        if (!destination.startsWith(uploadDirectory)) {
            throw new InvalidImageException("Invalid image file name.");
        }

        imageFile.transferTo(destination);
        return "/images/" + fileName;
    }

    public Path getUploadDirectory() {
        return uploadDirectory;
    }

    private String extensionFor(String contentType) {
        if (contentType == null) {
            throw new InvalidImageException("Only JPEG, PNG, GIF, and WEBP images are supported.");
        }

        return switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/gif" -> ".gif";
            case "image/webp" -> ".webp";
            default -> throw new InvalidImageException("Only JPEG, PNG, GIF, and WEBP images are supported.");
        };
    }

}