package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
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
}
