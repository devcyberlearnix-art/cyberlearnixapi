package com.example.admin.controller;

import com.example.admin.service.AdminSettingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/settings")
@RequiredArgsConstructor
@Slf4j
public class AdminSettingsController {

    private final AdminSettingsService settingsService;

    @GetMapping({"", "/platform"})
    public ResponseEntity<Map<String, Object>> getPlatformSettings() {
        return ResponseEntity.ok(settingsService.getSettings("platform"));
    }

    @PutMapping("/platform")
    public ResponseEntity<Map<String, Object>> updatePlatformSettings(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        return ResponseEntity.ok(settingsService.updateSettings("platform", request, adminEmail));
    }

    @GetMapping("/payment")
    public ResponseEntity<Map<String, Object>> getPaymentSettings() {
        return ResponseEntity.ok(settingsService.getSettings("payment"));
    }

    @PutMapping("/payment")
    public ResponseEntity<Map<String, Object>> updatePaymentSettings(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        return ResponseEntity.ok(settingsService.updateSettings("payment", request, adminEmail));
    }

    @GetMapping("/notifications")
    public ResponseEntity<Map<String, Object>> getNotificationSettings() {
        return ResponseEntity.ok(settingsService.getSettings("notifications"));
    }

    @PutMapping("/notifications")
    public ResponseEntity<Map<String, Object>> updateNotificationSettings(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        return ResponseEntity.ok(settingsService.updateSettings("notifications", request, adminEmail));
    }

    @GetMapping("/{category}")
    public ResponseEntity<Map<String, Object>> getSettingsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(settingsService.getSettings(category));
    }

    @PutMapping("/{category}")
    public ResponseEntity<Map<String, Object>> updateSettingsByCategory(
            @PathVariable String category,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        return ResponseEntity.ok(settingsService.updateSettings(category, request, adminEmail));
    }
}
