package com.example.admin.service;

import com.example.admin.entity.cms.CmsSiteSetting;
import com.example.admin.repository.cms.CmsSiteSettingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminSettingsService {

    private final CmsSiteSettingRepository settingRepository;

    public Map<String, Object> getSettings(String category) {
        String cat = category != null ? category.toLowerCase().trim() : "";
        if ("platform".equals(cat)) {
            return getPlatformSettings();
        } else if ("payment".equals(cat)) {
            return getPaymentSettings();
        } else if ("notifications".equals(cat) || "notification".equals(cat)) {
            return getNotificationSettings();
        }

        // Generic category
        Map<String, Object> result = new LinkedHashMap<>();
        List<CmsSiteSetting> list = settingRepository.findBySettingGroup(cat.toUpperCase());
        for (CmsSiteSetting s : list) {
            result.put(s.getSettingKey(), parseValue(s.getSettingValue()));
        }
        return result;
    }

    private Map<String, Object> getPlatformSettings() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("siteName", "Asivo Learning Ecosystem");
        map.put("tagline", "High-Stakes Engineering & Distributed Systems Architecture");
        map.put("supportEmail", "governance@asivo.internal");
        map.put("maintenanceMode", false);
        map.put("maxUsers", 50000);
        map.put("allowRegistrations", true);
        map.put("sessionTimeout", 120);

        List<CmsSiteSetting> settings = settingRepository.findBySettingGroup("PLATFORM");
        for (CmsSiteSetting s : settings) {
            String k = s.getSettingKey();
            String v = s.getSettingValue();
            if (v == null) continue;

            if ("maintenanceMode".equals(k) || "allowRegistrations".equals(k)) {
                map.put(k, Boolean.parseBoolean(v));
            } else if ("maxUsers".equals(k) || "sessionTimeout".equals(k)) {
                try {
                    map.put(k, Integer.parseInt(v));
                } catch (NumberFormatException e) {
                    map.put(k, v);
                }
            } else {
                map.put(k, v);
            }
        }

        return map;
    }

    private Map<String, Object> getPaymentSettings() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("paymentGateway", "Stripe");
        map.put("currency", "INR");
        map.put("taxPercentage", 18);
        map.put("payoutSchedule", "biweekly");

        List<CmsSiteSetting> settings = settingRepository.findBySettingGroup("PAYMENT");
        for (CmsSiteSetting s : settings) {
            String k = s.getSettingKey();
            String v = s.getSettingValue();
            if (v == null) continue;

            if ("taxPercentage".equals(k)) {
                try {
                    map.put(k, Integer.parseInt(v));
                } catch (NumberFormatException e) {
                    try {
                        map.put(k, Double.parseDouble(v));
                    } catch (Exception ex) {
                        map.put(k, v);
                    }
                }
            } else {
                map.put(k, v);
            }
        }

        return map;
    }

    private Map<String, Object> getNotificationSettings() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("emailEnabled", true);
        map.put("smsEnabled", false);
        map.put("pushNotifications", true);
        map.put("digestFrequency", "weekly");

        List<CmsSiteSetting> settings = settingRepository.findBySettingGroup("NOTIFICATION");
        for (CmsSiteSetting s : settings) {
            String k = s.getSettingKey();
            String v = s.getSettingValue();
            if (v == null) continue;

            if ("emailEnabled".equals(k) || "smsEnabled".equals(k) || "pushNotifications".equals(k)) {
                map.put(k, Boolean.parseBoolean(v));
            } else {
                map.put(k, v);
            }
        }

        return map;
    }

    @Transactional
    public Map<String, Object> updateSettings(String category, Map<String, Object> newSettings, String updatedBy) {
        String cat = category != null ? category.toLowerCase().trim() : "";
        String group = "platform".equals(cat) ? "PLATFORM"
                : ("payment".equals(cat) ? "PAYMENT"
                : ("notifications".equals(cat) || "notification".equals(cat) ? "NOTIFICATION" : cat.toUpperCase()));

        if (newSettings != null) {
            for (Map.Entry<String, Object> entry : newSettings.entrySet()) {
                String key = entry.getKey();
                Object val = entry.getValue();
                if (key == null || key.isBlank()) continue;

                String valStr = val != null ? val.toString() : "";
                CmsSiteSetting setting = settingRepository.findBySettingKey(key)
                        .orElseGet(() -> CmsSiteSetting.builder()
                                .settingKey(key)
                                .settingGroup(group)
                                .build());

                setting.setSettingGroup(group);
                setting.setSettingValue(valStr);
                setting.setUpdatedBy(updatedBy != null ? updatedBy : "ADMIN");
                settingRepository.save(setting);
            }
        }

        return getSettings(category);
    }

    private Object parseValue(String val) {
        if (val == null) return "";
        if ("true".equalsIgnoreCase(val)) return true;
        if ("false".equalsIgnoreCase(val)) return false;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException ignored) {}
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException ignored) {}
        return val;
    }
}

