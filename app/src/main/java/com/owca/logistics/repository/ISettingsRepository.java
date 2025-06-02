package com.owca.logistics.repository;

import com.owca.logistics.model.AppSettings;

public interface ISettingsRepository {
  void saveSettings(AppSettings settings);
  AppSettings getSettings();
  void refreshSettings();
}
