package com.edumanage.model;

import java.util.List;

/**
 * Generic pagination container returned by service and DAO list queries.
 *
 * @param <T> the item type contained in the page
 */
public class PageResult<T> {
    private final List<T> items;
    private final int currentPage;
    private final int pageSize;
    private final int totalItems;
    private final int totalPages;

    public PageResult(List<T> items, int currentPage, int pageSize, int totalItems) {
        this.items = items;
        this.pageSize = Math.max(1, pageSize);
        this.totalItems = Math.max(0, totalItems);
        this.totalPages = Math.max(1, (int) Math.ceil((double) this.totalItems / this.pageSize));
        this.currentPage = Math.min(Math.max(1, currentPage), this.totalPages);
    }

    public List<T> getItems() {
        return items;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isHasPrevious() {
        return currentPage > 1;
    }

    public boolean isHasNext() {
        return currentPage < totalPages;
    }
}
