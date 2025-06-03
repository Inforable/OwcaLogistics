package com.owca.logistics.model;

import java.time.LocalDateTime; // Pastikan import ini sesuai

import com.owca.logistics.enums.NotificationType;

/**
 * Represents a notification message to be displayed to the user.
 */
public class Notification {

  private final NotificationType type;
  private final String message;
  private final String title; // Opsional, bisa null
  private final LocalDateTime timestamp;

  /**
   * Constructor for Notification with a title.
   *
   * @param type    The type of the notification (e.g., SUCCESS, ERROR).
   * @param title   The title of the notification (can be null).
   * @param message The main message content of the notification.
   */
  public Notification(NotificationType type, String title, String message) {
    if (type == null) {
        throw new IllegalArgumentException("Notification type tidak boleh null.");
    }
    if (message == null || message.trim().isEmpty()) {
        throw new IllegalArgumentException("Notification message tidak boleh null atau kosong.");
    }
    this.type = type;
    this.title = title; // title bisa null atau string kosong
    this.message = message;
    this.timestamp = LocalDateTime.now(); // Timestamp dibuat saat notifikasi diinstansiasi
  }

  /**
   * Constructor for Notification without a title.
   *
   * @param type    The type of the notification.
   * @param message The main message content of the notification.
   */
  public Notification(NotificationType type, String message) {
    this(type, null, message); // Memanggil konstruktor utama dengan title null
  }

  // Getters
  public NotificationType getType() {
    return type;
  }

  public String getMessage() {
    return message;
  }

  public String getTitle() {
    return title;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  @Override
  public String toString() {
      return "Notification{" +
              "type=" + type +
              ", title='" + (title != null ? title : "") + '\'' +
              ", message='" + message + '\'' +
              ", timestamp=" + timestamp +
              '}';
  }
}
