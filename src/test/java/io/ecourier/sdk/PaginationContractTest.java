package io.ecourier.sdk;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PaginationContractTest {
  @ParameterizedTest
  @ValueSource(ints = {1, 2})
  void resumingAfterAnErrorFetchesTheFailedPage(int failingPage) throws Exception {
    var requests = new CopyOnWriteArrayList<Integer>();
    var failed = new AtomicBoolean();
    try (var api =
        new LocalApi(
            exchange -> {
              int page = pageNumber(exchange.getRequestURI().getQuery());
              requests.add(page);
              if (page == failingPage && !failed.getAndSet(true)) {
                LocalApi.reply(exchange, 503, "{}");
                return;
              }
              String body =
                  """
                  {"data":[{"id":"%d","name":"Company","company_no":"1",
                            "country":"DK","web_url":"/"}],
                   "meta":{"last_page":3}}
                  """
                      .formatted(page);
              LocalApi.reply(exchange, 200, body);
            })) {
      var iterator = api.client().companies().list().iterator();
      var ids = new ArrayList<String>();
      for (int page = 1; page < failingPage; page++) {
        ids.add(iterator.next().getId());
      }
      var error = assertThrows(EcourierException.class, iterator::hasNext);
      assertEquals(503, error.getStatus());
      iterator.forEachRemaining(company -> ids.add(company.getId()));
      assertEquals(List.of("1", "2", "3"), ids);
      assertEquals(failingPage == 1 ? List.of(1, 1, 2, 3) : List.of(1, 2, 2, 3), requests);
    }
  }

  private static int pageNumber(String query) {
    return Arrays.stream(query.split("&"))
        .filter(parameter -> parameter.startsWith("page="))
        .mapToInt(parameter -> Integer.parseInt(parameter.substring("page=".length())))
        .findFirst()
        .orElseThrow();
  }
}
