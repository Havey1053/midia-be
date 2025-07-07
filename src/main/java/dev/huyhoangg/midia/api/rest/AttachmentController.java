package dev.huyhoangg.midia.api.rest;

import dev.huyhoangg.midia.business.attachment.AttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/attachments")
@Tag(name = "Upload File", description = "Upload File API")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping
    @Operation(summary = "Create Attachment", description = "Upload File To Server and Create Attachment")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Success"),
                @ApiResponse(responseCode = "400", description = "Bad Request"),
                @ApiResponse(responseCode = "500", description = "Internal Server Error")
            })
    @RequestBody(
            required = true,
            description = "File to upload",
            content = @Content(mediaType = "multipart/form-data", schema = @Schema(type = "string", format = "binary")))
    public CompletableFuture<ResponseEntity<Map<String, Object>>> createAttachment(
            @RequestParam("file") MultipartFile multipartFile) {
        return attachmentService
                .createAttachmentFromFile(multipartFile)
                .thenApply(attachment -> {
                    Map<String, Object> response = Map.of(
                            "success",
                            true,
                            "attachmentId",
                            attachment.getId(),
                            "message",
                            "File uploaded successfully");
                    return ResponseEntity.ok(response);
                })
                .exceptionally(e -> {
                    Map<String, Object> response =
                            Map.of("success", false, "message", "Failed to upload file: " + e.getMessage());
                    return ResponseEntity.badRequest().body(response);
                });
    }
}
