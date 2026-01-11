package com.ngovantai.example909.service;

import com.ngovantai.example909.dto.SettingsDTO;
import com.ngovantai.example909.entity.Settings;

public interface SettingsService {
    Settings getSettings();

    Settings updateSettings(SettingsDTO dto);
}
