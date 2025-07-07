package dev.huyhoangg.midia.business.attachment;

import dev.huyhoangg.midia.business.storage.ObjectStorageService;
import dev.huyhoangg.midia.domain.model.attachment.Attachment;
import dev.huyhoangg.midia.domain.repository.attachment.AttachmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttachmentServiceImpl implements AttachmentService {
    private final ObjectStorageService objectStorageService;
    private final AttachmentRepository attachmentRepository;

    @Override
    @Async
    public CompletableFuture<Attachment> createAttachmentFromFile(MultipartFile file) {
        try {
            var originalFilename = file.getOriginalFilename();

            if (originalFilename == null || originalFilename.isBlank()) {
                throw new IllegalArgumentException("Filename is null or blank");
            }

            return objectStorageService.upload(file).thenApply(objectKey -> {
                // Tạo Attachment mới
                var attachment = Attachment.builder()
                        .id(UUID.randomUUID().toString())
                        .title(originalFilename)
                        .originalLink(objectKey)
                        .createdAt(Instant.now())
                        .updatedAt(Instant.now())
                        .build();
                return attachmentRepository.save(attachment);
            });
        } catch (IOException e) {
            log.error("Failed to upload file", e);
            throw new RuntimeException(e);
        }
    }
}
