package dev.huyhoangg.midia.business.auth;

import dev.huyhoangg.midia.business.user.UserCommonService;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.model.user.UserProfile;
import dev.huyhoangg.midia.domain.repository.user.UserRepository;
import dev.huyhoangg.midia.infrastructure.service.JwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2SuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws ServletException, IOException {
        log.info("authentication: {}", authentication);

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        log.info("oAuth2User: {}", oAuth2User);
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        var optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            var username = email.split("@")[0]; // Simple username from email
            var profile = UserProfile.builder()
                    .fullName(name)
                    .build();
            var user = User.builder()
                    .id(UUID.randomUUID().toString())
                    .username(username)
                    .email(email)
                    .profile(profile)
                    .build();
        } else {

        }

        // Generate JWT tokens
        // String accessToken = jwtService.generateToken(user, false);
        // String refreshToken = jwtService.generateToken(user, true);

        // // Redirect to frontend with tokens
        // String redirectUrl =
        // String.format("%s/oauth2/redirect?accessToken=%s&refreshToken=%s",
        // frontendBaseUrl,
        // URLEncoder.encode(accessToken, StandardCharsets.UTF_8),
        // URLEncoder.encode(refreshToken, StandardCharsets.UTF_8));

        // getRedirectStrategy().sendRedirect(request, response, redirectUrl);
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
