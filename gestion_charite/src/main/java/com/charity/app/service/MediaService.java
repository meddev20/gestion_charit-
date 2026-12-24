package com.charity.app.service;

import com.charity.app.model.MediaDocument;
import com.charity.app.model.enums.MediaType;
import com.charity.app.repository.MediaDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaService {

    private final MediaDocumentRepository mediaDocumentRepository;

    @Value("${upload.dir}")
    private String uploadDir;

    private static final List<String> ALLOWED_TYPES = Arrays.asList("image/jpeg", "image/png", "video/mp4");

    public MediaDocument uploadMedia(Long charityActionId, MultipartFile file) throws IOException {
        validateFile(file);

        String contentType = file.getContentType();
        MediaType type = contentType.startsWith("image") ? MediaType.IMAGE : MediaType.VIDEO;
        
        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path path = Paths.get(uploadDir).resolve(fileName);
        
        if (!Files.exists(Paths.get(uploadDir))) {
            Files.createDirectories(Paths.get(uploadDir));
        }
        
        Files.copy(file.getInputStream(), path);

        MediaDocument document = MediaDocument.builder()
                .charityActionId(charityActionId.toString())
                .type(type)
                .url(fileName)
                .uploadedAt(LocalDateTime.now())
                .build();

        return mediaDocumentRepository.save(document);
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new RuntimeException("Invalid file type. Only JPEG, PNG and MP4 are allowed.");
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new RuntimeException("File size exceeds 10MB limit");
        }
    }

    public List<MediaDocument> findByActionId(Long actionId) {
        return mediaDocumentRepository.findByCharityActionId(actionId.toString());
    }
}
