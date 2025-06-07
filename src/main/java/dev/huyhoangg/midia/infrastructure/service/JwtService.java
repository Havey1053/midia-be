package dev.huyhoangg.midia.infrastructure.service;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import dev.huyhoangg.midia.business.auth.UnauthenticatedException;
import dev.huyhoangg.midia.domain.model.user.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
@Slf4j
public class JwtService {
    @Value("${jwt.valid-duration}")
    private long VALID_DURATION;
    @Value("${jwt.refresh-duration}")
    private long REFRESH_DURATION;
    @Value("${jwt.signer-key}")
    private String SIGNER_KEY;

    public String generateToken(User user, boolean isRefresh) {
        var header = new JWSHeader(JWSAlgorithm.HS256);

        var jwsClaimSet = new JWTClaimsSet.Builder()
                .subject(user.getId())
                .issuer("midia.com")
                .issueTime(new Date())
                .claim("type", isRefresh ? "refresh_token" : "access_token")
                .claim("username", user.getUserName())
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

    public boolean validAccessToken(String token) {
        var isValid = true;
        try {
            verifyToken(token, false);
        } catch (UnauthenticatedException | JOSEException | ParseException e) {
            isValid = false;
        }
        return isValid;
    }

    public SignedJWT verifyToken(String token, boolean isRefresh) throws JOSEException, ParseException {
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

    public String getUsernameFromToken(String token) {
        try {
            var signedJWT = verifyToken(token, false);
            return signedJWT.getJWTClaimsSet().getStringClaim("username");
        } catch (UnauthenticatedException | JOSEException | ParseException e) {
            throw new RuntimeException(e);
        }
    }
}
