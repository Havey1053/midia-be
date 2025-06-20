package dev.huyhoangg.midia.api.rest;

import dev.huyhoangg.midia.business.user.UserCommonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController("/api/v1/verify-email")
@RequiredArgsConstructor
public class EmailVerificationController {
    private final UserCommonService userCommonService;

    @GetMapping("/{token}")
    public ResponseEntity<Map<String, String>> verifyEmail(@PathVariable String token) {
        Map<String, String> response;
        if (userCommonService.verifyEmail(token)) {
            response = Map.of("message", "Email verified successfully");
            return ResponseEntity.ok(response);
        }
        response = Map.of("message", "Email verification failed");
        return ResponseEntity.badRequest().body(response);
    }
}
