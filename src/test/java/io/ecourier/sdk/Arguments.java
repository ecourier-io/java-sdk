package io.ecourier.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class Arguments {
  private final Path root;

  Arguments(Path root) {
    this.root = root;
  }

  Object builder(Class<?> type, JsonNode args, String path) throws IOException {
    Object builder = invoke(method(type, "builder", 0), null);
    for (var entry : args.properties()) {
      String name = ResultComparison.pascal(entry.getKey());
      name = Character.toLowerCase(name.charAt(0)) + name.substring(1);
      Method setter = setter(builder.getClass(), name, path + "." + entry.getKey());
      Object value =
          read(entry.getValue(), setter.getGenericParameterTypes()[0], path + "." + entry.getKey());
      invoke(setter, builder, value);
    }
    return invoke(method(builder.getClass(), "build", 0), builder);
  }

  private static Method setter(Class<?> builder, String name, String path) {
    return Arrays.stream(builder.getMethods())
        .filter(
            m ->
                m.getName().equals(name)
                    && m.getDeclaringClass() == builder
                    && m.getParameterCount() == 1)
        .findFirst()
        .orElseThrow(() -> FixtureData.failure(path));
  }

  Object read(JsonNode node, Type type, String path) throws IOException {
    if (node.isNull()) {
      return null;
    }
    if (type instanceof ParameterizedType list) {
      return list(node, list.getActualTypeArguments()[0], path);
    }
    if (type == String.class) {
      return node.asText();
    }
    if (type == byte[].class) {
      return FixtureData.file(root, node);
    }
    if (type == boolean.class || type == Boolean.class) {
      return node.booleanValue();
    }
    if (type == int.class || type == Integer.class) {
      return node.intValue();
    }
    return complex(node, type, path);
  }

  private List<Object> list(JsonNode node, Type item, String path) throws IOException {
    var values = new ArrayList<Object>();
    if (node.isArray()) {
      for (JsonNode entry : node) {
        values.add(read(entry, item, path));
      }
    } else {
      values.add(read(node, item, path));
    }
    return values;
  }

  private Object complex(JsonNode node, Type type, String path) throws IOException {
    if (type == Instant.class) {
      return Instant.parse(node.asText());
    }
    if (type == LocalDate.class) {
      return LocalDate.parse(node.asText());
    }
    if (type instanceof Class<?> cls) {
      if (node.isTextual()) {
        return invoke(method(cls, "of", 1), null, node.asText());
      }
      return builder(cls, node, path);
    }
    throw new AssertionError("Unsupported argument type " + type);
  }

  static Method method(Class<?> cls, String name, int count) {
    return Arrays.stream(cls.getMethods())
        .filter(m -> m.getName().equals(name) && m.getParameterCount() == count)
        .findFirst()
        .orElseThrow();
  }

  static Object invoke(Method method, Object target, Object... args) {
    try {
      return method.invoke(target, args);
    } catch (IllegalAccessException ex) {
      throw new LinkageError(ex.getMessage(), ex);
    } catch (InvocationTargetException ex) {
      if (ex.getCause() instanceof RuntimeException err) {
        throw err;
      }
      throw new AssertionError(ex.getCause());
    }
  }

  Object call(Object resource, String name, JsonNode call, String... params) throws IOException {
    return callWithOptions(resource, name, call, null, params);
  }

  Object callWithOptions(
      Object resource, String name, JsonNode call, Class<?> options, String... params)
      throws IOException {
    JsonNode args = call.path("args");
    var extra = FixtureData.JSON.createObjectNode();
    if (options == null) {
      FixtureData.keys(args, "call.args", params);
    } else {
      extra.setAll((com.fasterxml.jackson.databind.node.ObjectNode) args);
      extra.remove(Arrays.asList(params));
    }
    var values = new Object[params.length + (extra.isEmpty() ? 0 : 1)];
    Method method = method(resource.getClass(), name, values.length);
    if (!extra.isEmpty()) {
      values[params.length] = builder(options, extra, "call.args");
    }
    for (int index = 0; index < params.length; index++) {
      String param = params[index];
      values[index] =
          read(
              args.required(param), method.getGenericParameterTypes()[index], "call.args." + param);
    }
    return invoke(method, resource, values);
  }

  Object list(Object resource, JsonNode call, Class<?> options) throws IOException {
    var args = call.path("args");
    Object value =
        args.isEmpty()
            ? invoke(method(resource.getClass(), "list", 0), resource)
            : invoke(
                method(resource.getClass(), "list", 1),
                resource,
                builder(options, args, "call.args"));
    // Each list method returns a public paginator.
    var paginator = (EcourierPaginator<?>) value;
    if (call.has("page")) {
      return paginator.page(call.get("page").intValue());
    }
    int limit = call.path("take").asInt(Integer.MAX_VALUE);
    var items = new ArrayList<>();
    var iterator = paginator.items().iterator();
    while (items.size() < limit && iterator.hasNext()) {
      items.add(iterator.next());
    }
    return items;
  }

  Object withOptions(Object resource, String name, JsonNode call, Class<?> type, String option)
      throws IOException {
    JsonNode args = call.required("args");
    FixtureData.keys(args, "call.args", "document", option);
    if (!args.has(option)) {
      return call(resource, name, call, "document");
    }
    var values = FixtureData.JSON.createObjectNode();
    values.set(option, args.get(option));
    return invoke(
        method(resource.getClass(), name, 2),
        resource,
        args.required("document").asText(),
        builder(type, values, "call.args"));
  }
}
