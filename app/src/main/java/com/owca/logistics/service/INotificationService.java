package com.owca.logistics.service;

import com.owca.logistics.model.Notification;

import javafx.beans.property.ObjectProperty;
import javafx.collections.ObservableList;

public interface INotificationService {
  /**
   * Displays or queues a notification to be shown to the user.
   *
   * @param notification The Notification object containing details.
   */
  void showNotification(Notification notification);

  /**
   * Provides the latest notification as a JavaFX Property.
   * UI components can bind to this property to display the latest notification.
   * This is one way to implement the Observer pattern with JavaFX.
   *
   * @return An ObjectProperty Notification.
   */
  ObjectProperty<Notification> latestNotificationProperty();

  /**
   * Provides a list of recent notifications.
   * UI components can observe this list for changes.
   *
   * @return An ObservableList Notification.
   */
  ObservableList<Notification> getNotificationHistory();

  /**
   * Clears all notifications from the history.
   */
  void clearNotificationHistory();
}
