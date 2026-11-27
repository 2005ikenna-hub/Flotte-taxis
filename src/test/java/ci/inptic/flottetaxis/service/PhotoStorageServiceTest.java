package ci.inptic.flottetaxis.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhotoStorageServiceTest {
    @TempDir
    Path uploadDirectory;

    private PhotoStorageService photoStorageService;

    @BeforeEach
    void setUp() {
        photoStorageService = new PhotoStorageService(uploadDirectory.toString());
    }

    @Test
    void storesAndDeletesPngUsingItsActualFormat() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB), "png", output);
        MockMultipartFile upload = new MockMultipartFile(
                "photo", "photo.jpg", "image/jpeg", output.toByteArray());

        String filename = photoStorageService.store(upload);

        assertTrue(filename.endsWith(".png"));
        assertTrue(Files.exists(uploadDirectory.resolve(filename)));
        photoStorageService.delete(filename);
        assertFalse(Files.exists(uploadDirectory.resolve(filename)));
    }

    @Test
    void rejectsFilesThatAreNotImages() {
        MockMultipartFile upload = new MockMultipartFile(
                "photo", "photo.png", "image/png", "not an image".getBytes());

        assertThrows(PhotoStorageService.InvalidPhotoException.class,
                () -> photoStorageService.store(upload));
    }

    @Test
    void emptyUploadKeepsTheCurrentPhotoUnchanged() {
        MockMultipartFile upload = new MockMultipartFile(
                "photo", "", "application/octet-stream", new byte[0]);

        assertNull(photoStorageService.store(upload));
    }
}
