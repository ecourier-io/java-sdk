package io.ecourier.sdk;

import java.util.List;

/**
 * One page of results with the server's pagination totals.
 *
 * @param <T> the item type
 */
public final class Page<T> {
  enum Metadata {
    LAST_PAGE_ONLY,
    FULL
  }

  private final List<T> items;
  private final int currentPage, lastPage, perPage, total;

  Page(List<T> items, int currentPage, int lastPage, int perPage, int total) {
    this.items = List.copyOf(items);
    this.currentPage = currentPage;
    this.lastPage = lastPage;
    this.perPage = perPage;
    this.total = total;
  }

  /** {@return the items returned on this page} */
  public List<T> getItems() {
    return items;
  }

  /** {@return the current page number} */
  public int getCurrentPage() {
    return currentPage;
  }

  /** {@return the number of the final page} */
  public int getLastPage() {
    return lastPage;
  }

  /** {@return the configured page size} */
  public int getPerPage() {
    return perPage;
  }

  /** {@return the total number of matching records} */
  public int getTotal() {
    return total;
  }
}
