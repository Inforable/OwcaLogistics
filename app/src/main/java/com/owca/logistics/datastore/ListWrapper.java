package com.owca.logistics.datastore;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAnyElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "list-wrapper") // Nama elemen root XML
public class ListWrapper<T> {
  private List<T> items;

  public ListWrapper() {
    this.items = new ArrayList<>();
  }

  public ListWrapper(List<T> items) {
    this.items = items;
  }

  @XmlAnyElement(lax = true) // Memungkinkan elemen apa pun di dalam list
  public List<T> getItems() {
    return items;
  }

  public void setItems(List<T> items) {
    this.items = items;
  }
}
