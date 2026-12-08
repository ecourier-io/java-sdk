package io.ecourier.sdk;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.BiFunction;

/**
 * Fetches pages on demand as the caller iterates.
 *
 * @param <T> the item type
 */
public final class EcourierPaginator<T> implements Iterable<T> {
  private final BiFunction<Integer, Page.Metadata, Page<T>> fetch;

  EcourierPaginator(BiFunction<Integer, Page.Metadata, Page<T>> fetch) {
    this.fetch = fetch;
  }

  /**
   * Fetches one page by number.
   *
   * @param number the page to retrieve, starting at one
   * @return the items and pagination totals
   */
  public Page<T> page(int number) {
    return fetch.apply(number, Page.Metadata.FULL);
  }

  /** {@return all matching items, fetching each page only as it is reached} */
  public Iterable<T> items() {
    return this;
  }

  @Override
  public Iterator<T> iterator() {
    return new Iterator<>() {
      private Iterator<T> items = List.<T>of().iterator();
      private int nextPage = 1;
      private int lastPage = 1;

      @Override
      public boolean hasNext() {
        while (!items.hasNext() && nextPage <= lastPage) {
          Page<T> page = fetch.apply(nextPage, Page.Metadata.LAST_PAGE_ONLY);
          lastPage = page.getLastPage();
          items = page.getItems().iterator();
          nextPage++;
        }
        return items.hasNext();
      }

      @Override
      public T next() {
        if (!hasNext()) {
          throw new NoSuchElementException();
        }
        return items.next();
      }
    };
  }
}
