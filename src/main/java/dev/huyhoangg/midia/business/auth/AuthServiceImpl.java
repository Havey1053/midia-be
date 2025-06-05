package dev.huyhoangg.midia.business.auth;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import dev.huyhoangg.midia.codegen.types.LoginInput;
import dev.huyhoangg.midia.codegen.types.LoginResp;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.valid-duration}")
    private long VALID_DURATION;
    @Value("${jwt.refresh-duration}")
    private long REFRESH_DURATION;
    @Value("${jwt.signer-key}")
    private String SIGNER_KEY;

    @Override
    public LoginResp login(LoginInput input) {
//        var user = userRepository.findByEmail(input.getEmailOrUsername())
//                .orElseGet(() -> userRepository.findByUsername(input.getEmailOrUsername())
//                        .orElseThrow(() -> new RuntimeException("User not found")));
//        user.setCredential(userRepository.findUserCredential(user.getId()));
//        if (!passwordEncoder.matches(input.getPassword(), user.getCredential().getPassword())) {
//            throw new UnauthenticatedException();
//        }
        var authenticationToken = new UsernamePasswordAuthenticationToken(
                input.getEmailOrUsername(),
                input.getPassword()
        );

        var authentication = authenticationManager.authenticate(authenticationToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        var user = (User) authentication.getPrincipal();

        return LoginResp.newBuilder()
                .accessToken(generateToken(user, false))
                .refreshToken(generateToken(user, true))
                .build();
    }

    private String generateToken(User user, boolean isRefresh) {
        var header = new JWSHeader(JWSAlgorithm.HS256);

        var jwsClaimSet = new JWTClaimsSet.Builder()
                .subject(user.getId())
                .issuer("midia.com")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(isRefresh ? REFRESH_DURATION : VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli()
                ))
                .jwtID(UUID.randomUUID().toString())
                .build();
        var payload = new Payload(jwsClaimSet.toJSONObject());
        var jwsObj = new JWSObject(header, payload);
        try {
            jwsObj.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObj.serialize();
        } catch (JOSEException e) {
            log.error("Error generating token", e);
            throw new RuntimeException(e);
        }
    }

    private SignedJWT verifyToken(String token, boolean isRefresh) throws JOSEException, ParseException {
        var verifier = new MACVerifier(SIGNER_KEY.getBytes());
        var signedJWT = SignedJWT.parse(token);

        var expirationTime = isRefresh ?
                new Date(signedJWT
                        .getJWTClaimsSet()
                        .getIssueTime()
                        .toInstant()
                        .plus(REFRESH_DURATION, ChronoUnit.SECONDS)
                        .toEpochMilli())
                : signedJWT.getJWTClaimsSet().getExpirationTime();
        var verified = signedJWT.verify(verifier);

        if (!verified || new Date().after(expirationTime)) {
            throw new UnauthenticatedException();
        }
        return signedJWT;
    }
}
