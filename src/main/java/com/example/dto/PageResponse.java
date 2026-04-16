package com.example.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 统一分页响应体
 */
public class PageResponse<T> {

  private List<T> items;
  private int page;
  private int size;
  private long totalElements;
  private int totalPages;
  private boolean first;
  private boolean last;
  private boolean empty;

  public static <T> PageResponse<T> from(Page<T> pageData) {
    PageResponse<T> response = new PageResponse<>();
    response.setItems(pageData.getContent());
    response.setPage(pageData.getNumber());
    response.setSize(pageData.getSize());
    response.setTotalElements(pageData.getTotalElements());
    response.setTotalPages(pageData.getTotalPages());
    response.setFirst(pageData.isFirst());
    response.setLast(pageData.isLast());
    response.setEmpty(pageData.isEmpty());
    return response;
  }

  public List<T> getItems() {
    return items;
  }

  public void setItems(List<T> items) {
    this.items = items;
  }

  public int getPage() {
    return page;
  }

  public void setPage(int page) {
    this.page = page;
  }

  public int getSize() {
    return size;
  }

  public void setSize(int size) {
    this.size = size;
  }

  public long getTotalElements() {
    return totalElements;
  }

  public void setTotalElements(long totalElements) {
    this.totalElements = totalElements;
  }

  public int getTotalPages() {
    return totalPages;
  }

  public void setTotalPages(int totalPages) {
    this.totalPages = totalPages;
  }

  public boolean isFirst() {
    return first;
  }

  public void setFirst(boolean first) {
    this.first = first;
  }

  public boolean isLast() {
    return last;
  }

  public void setLast(boolean last) {
    this.last = last;
  }

  public boolean isEmpty() {
    return empty;
  }

  public void setEmpty(boolean empty) {
    this.empty = empty;
  }
}
