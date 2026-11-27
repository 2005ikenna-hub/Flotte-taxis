package ci.inptic.flottetaxis.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;

@Service
public class PhotoStorageService {
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final long MAX_IMAGE_PIXELS = 25_000_000L;
    private static final int MAX_IMAGE_DIMENSION = 10_000;

    private final Path uploadDirectory;

    public PhotoStorageService(@Value("${app.upload-dir:uploads}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDirectory);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de créer le dossier de photos.", e);
        }
    }

    public String store(MultipartFile upload) {
        if (upload == null || upload.isEmpty()) {
            return null;
        }
        if (upload.getSize() > MAX_FILE_SIZE) {
            throw new InvalidPhotoException("La photo ne doit pas dépasser 5 Mo.");
        }

        byte[] content;
        try {
            content = upload.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de lire la photo envoyée.", e);
        }

        String extension = validateAndGetExtension(content);
        String filename = UUID.randomUUID() + "." + extension;
        Path destination = uploadDirectory.resolve(filename);
        try {
            Files.write(destination, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible d'enregistrer la photo.", e);
        }
        return filename;
    }

    public void delete(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }
        Path file = uploadDirectory.resolve(filename).normalize();
        if (!file.getParent().equals(uploadDirectory)) {
            throw new IllegalArgumentException("Nom de fichier photo invalide.");
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de supprimer l'ancienne photo.", e);
        }
    }

    private String validateAndGetExtension(byte[] content) {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(content))) {
            if (input == null) {
                throw new InvalidPhotoException("Le fichier envoyé n'est pas une image valide.");
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new InvalidPhotoException("Format non pris en charge. Utilisez une image JPG ou PNG.");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                String extension = switch (format) {
                    case "jpeg", "jpg" -> "jpg";
                    case "png" -> "png";
                    default -> throw new InvalidPhotoException(
                            "Format non pris en charge. Utilisez une image JPG ou PNG.");
                };
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > MAX_IMAGE_DIMENSION
                        || height > MAX_IMAGE_DIMENSION || (long) width * height > MAX_IMAGE_PIXELS) {
                    throw new InvalidPhotoException("Les dimensions de la photo sont trop importantes.");
                }
                reader.read(0);
                return extension;
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new InvalidPhotoException("Le fichier envoyé n'est pas une image valide.", e);
        }
    }

    public static class InvalidPhotoException extends RuntimeException {
        public InvalidPhotoException(String message) {
            super(message);
        }

        public InvalidPhotoException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
