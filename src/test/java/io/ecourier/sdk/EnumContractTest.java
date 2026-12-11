package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class EnumContractTest {
  static List<Class<?>> enums() throws IOException {
    return SourceTypes.in("enums");
  }

  @ParameterizedTest
  @MethodSource("enums")
  void printsWireValue(Class<?> type) throws Exception {
    Object later = type.getMethod("of", String.class).invoke(null, "AddedLater");
    assertEquals("AddedLater", later.toString());
  }

  @ParameterizedTest
  @MethodSource("enums")
  void preservesAnUnknownValue(Class<?> type) throws Exception {
    Object later = type.getMethod("of", String.class).invoke(null, "AddedLater");
    assertEquals("AddedLater", type.getMethod("value").invoke(later));
  }

  @ParameterizedTest
  @MethodSource("enums")
  void preservesAnEmptyString(Class<?> type) throws Exception {
    Object empty = type.getMethod("of", String.class).invoke(null, "");
    assertEquals("", type.getMethod("value").invoke(empty));
  }

  @ParameterizedTest
  @MethodSource("enums")
  void refusesNullWithTheNullArgumentError(Class<?> type) throws Exception {
    var of = type.getMethod("of", String.class);
    var error = assertThrows(InvocationTargetException.class, () -> of.invoke(null, (Object) null));
    assertInstanceOf(NullPointerException.class, error.getCause());
  }
}
