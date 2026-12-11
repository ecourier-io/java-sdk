package io.ecourier.sdk;

import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class ApiErrors {
  private ApiErrors() {}

  static EcourierException forResponse(HttpResponse<byte[]> response, String key) {
    Map<?, ?> object = object(response.body());
    String code = redact(object.get("code"), key);
    String message = redact(object.get("message"), key);
    if (message == null) {
      message = "Request failed with status " + response.statusCode() + ".";
    }
    return create(response, message, code, object.get("errors"), key);
  }

  private static EcourierException create(
      HttpResponse<byte[]> response, String message, String code, Object fields, String key) {
    return switch (response.statusCode()) {
      case 400 -> new BadRequestException(message, response, code);
      case 401 -> new AuthenticationException(message, response, code);
      case 402 -> new PaymentRequiredException(message, response, code);
      case 403 -> new ForbiddenException(message, response, code);
      case 404 -> new NotFoundException(message, response, code);
      case 410 -> new GoneException(message, response, code);
      case 422 -> new ValidationException(message, response, code, errors(fields, key));
      case 424 -> new FailedDependencyException(message, response, code);
      case 429 -> new RateLimitExceededException(message, response, code);
      default -> new EcourierException(message, response, code);
    };
  }

  private static Map<?, ?> object(byte[] body) {
    try {
      if (JsonReader.parse(body) instanceof Map<?, ?> map) {
        return map;
      }
    } catch (
        IllegalArgumentException ignored) { // Proxies can return HTML or a truncated JSON document.
    }
    return Map.of();
  }

  private static String redact(Object value, String key) {
    return value instanceof String text ? text.replace(key, "[redacted]") : null;
  }

  private static Map<String, List<String>> errors(Object value, String key) {
    var result = new LinkedHashMap<String, List<String>>();
    if (value instanceof Map<?, ?> fields) {
      fields.forEach(
          (name, messages) -> {
            if (name instanceof String field
                && messages instanceof List<?> list
                && list.stream().allMatch(String.class::isInstance)) {
              // Distinct server field names may become the same name after redaction.
              var safeMessages =
                  result.computeIfAbsent(redact(field, key), unused -> new ArrayList<>());
              list.forEach(item -> safeMessages.add(redact(item, key)));
            }
          });
    }
    return result;
  }
}
