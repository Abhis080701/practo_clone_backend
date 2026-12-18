package com.practoclone.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class ImageStorageServiceTest {

    @TempDir
    private Path uploadDirectory;

    @Test
    void storesImageUsingGeneratedNameAndValidatesItsSignature() throws Exception {
        ImageStorageService imageStorageService = new ImageStorageService(uploadDirectory.toString());
        byte[] imageBytes = {
                (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x00
        };
        MockMultipartFile image = new MockMultipartFile(
                "image", "../../profile.png", "image/png", imageBytes);

        String imagePath = imageStorageService.store(image);

        assertTrue(imagePath.matches("/images/[0-9a-f-]{36}\\.png"));
        assertArrayEquals(imageBytes, Files.readAllBytes(uploadDirectory.resolve(imagePath.substring(8))));
    }

    @Test
    void rejectsUnsupportedContentType() {
        ImageStorageService imageStorageService = new ImageStorageService(uploadDirectory.toString());
        MockMultipartFile image = new MockMultipartFile("image", "document.txt", "text/plain", new byte[]{1});

        assertThrows(InvalidImageException.class, () -> imageStorageService.store(image));
    }

    @Test
    void rejectsImageContentTypeWithInvalidSignature() {
        ImageStorageService imageStorageService = new ImageStorageService(uploadDirectory.toString());
        MockMultipartFile image = new MockMultipartFile("image", "fake.png", "image/png", new byte[]{1, 2, 3});

        assertThrows(InvalidImageException.class, () -> imageStorageService.store(image));
    }

    @Test
    void allowsMissingImage() throws Exception {
        ImageStorageService imageStorageService = new ImageStorageService(uploadDirectory.toString());

        assertNull(imageStorageService.store(null));
    }
}