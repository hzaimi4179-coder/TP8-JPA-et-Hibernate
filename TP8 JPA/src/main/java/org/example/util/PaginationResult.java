package org.example.util;

import java.util.List;

public class PaginationResult<T> {
    private List<T> content;
    private int totalPages;
    private int currentPage;
    private int pageSize;
    private long totalElements;

    public PaginationResult(List<T> content, int totalPages, int currentPage, int pageSize, long totalElements) {
        this.content = content;
        this.totalPages = totalPages;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalElements = totalElements;
    }

    public List<T> getContent() {
        return content;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalElements() {
        return totalElements;
    }
}
