package com.kyrpark.questionnaire.facade;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import tools.jackson.databind.ObjectMapper;

/** Computes a stable content ETag for a serializable payload. */
final class EtagUtil {

    private EtagUtil() {
    }

    static String contentHash(ObjectMapper mapper, Object payload) {
        try {
            byte[] json = mapper.writeValueAsBytes(payload);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(json);
            // short, unquoted ETag value; the controller wraps it via ResponseEntity.eTag(..)
            return HexFormat.of().formatHex(hash).substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Failed to compute etag", e);
        }
    }
}
