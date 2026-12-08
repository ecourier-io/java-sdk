package io.ecourier.sdk;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Objects;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Verifies the signature sent with a webhook delivery. */
public final class WebhookSignature {
  private WebhookSignature() {}

  /**
   * Verifies the exact bytes received by the HTTP handler.
   *
   * @param body raw request body
   * @param signature the Signature header, or null when absent
   * @param secret the configured webhook secret
   * @return whether the header authenticates the body
   */
  public static boolean verify(byte[] body, String signature, String secret) {
    Objects.requireNonNull(body);
    if (signature == null || signature.length() != 64 || secret == null || secret.isEmpty()) {
      return false;
    }
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      byte[] expected =
          HexFormat.of().formatHex(mac.doFinal(body)).getBytes(StandardCharsets.US_ASCII);
      return MessageDigest.isEqual(expected, signature.getBytes(StandardCharsets.UTF_8));
    } catch (GeneralSecurityException ex) {
      throw new IllegalStateException("HMAC-SHA256 unavailable", ex);
    }
  }
}
