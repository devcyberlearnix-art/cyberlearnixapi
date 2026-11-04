package com.example.admin.service;

import com.example.admin.audit.AuditService;
import com.example.admin.dto.*;
import com.example.admin.entity.*;
import com.example.admin.repository.AdminRepository;
import com.example.admin.security.AdminPrincipal;
import com.example.admin.security.AdminSecurityContext;
import com.example.admin.security.JwtService;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
public class AdminAuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;
    private final EncryptionService encryptionService;
    private final EmailService emailService;
    private final AdminPermissionService adminPermissionService;
    private final OtpService otpService;
    private final GoogleDriveService googleDriveService;
    private String otp;

    public AdminLoginResponse login(AdminLoginRequest request,
                                    HttpServletRequest httpRequest) {

        String email = request.getEmail().trim().toLowerCase();
        log.debug("Admin login lookup email={}", email);

        Optional<Admin> adminOptional = adminRepository.findByEmail(email);
        log.debug("Admin found={}", adminOptional.isPresent());

        Admin admin = adminOptional
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid email or password"));

        log.debug("Admin record - id={}, email={}, adminType={}, approvalStatus={}, verified={}",
                admin.getId(), admin.getEmail(), admin.getAdminType(),
                admin.getApprovalStatus(), admin.isVerified());

        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), admin.getPassword());
        log.info("Password encoder matches result={}", passwordMatches);

        // Test encoding the request password to see if it produces a valid BCrypt hash
        String testEncode = passwordEncoder.encode(request.getPassword());
        log.info("Test encoding request password - starts with $2a: {}", testEncode.startsWith("$2a"));

        log.info(
            "ADMIN LOGIN DEBUG - email={}, passwordMatches={}, adminType={}, approvalStatus={}, verified={}",
            email,
            passwordMatches,
            admin.getAdminType(),
            admin.getApprovalStatus(),
            admin.isVerified()
        );

        if (!passwordMatches) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (admin.getAdminType() == com.example.admin.entity.AdminType.SUB_ADMIN) {
            log.debug("SUB_ADMIN check - approvalStatus={}, verified={}",
                    admin.getApprovalStatus(), admin.isVerified());
            if (admin.getApprovalStatus() != com.example.admin.entity.AdminApprovalStatus.APPROVED) {
                throw new BadCredentialsException("Sub Admin account is not approved yet");
            }
            if (!admin.isVerified()) {
                throw new BadCredentialsException("Sub Admin account is not active");
            }
        }

        // Generate JWT tokens for direct admin login
        String accessToken = jwtService.generateAccessToken(
                admin.getId().toString(),
                admin.getEmail(),
                admin.getRole(),
                admin.getAdminType() != null ? admin.getAdminType().name() : "MAIN_ADMIN",
                admin.getAssignedService() != null ? admin.getAssignedService().name() : "ALL"
        );

        String refreshToken = jwtService.generateRefreshToken(
                admin.getId().toString(),
                admin.getEmail(),
                admin.getRole()
        );

        String firstName = decryptSafely(admin.getFirstName(), "Admin");
        String lastName = decryptSafely(admin.getLastName(), "");
        String mobileNumber = decryptSafely(admin.getMobileNumber(), "");

        return AdminLoginResponse.builder()
                .admin(AdminLoginResponse.AdminInfo.builder()
                        .id(admin.getId())
                        .email(admin.getEmail())
                        .role(admin.getRole())
                        .assignedService(admin.getAssignedService() != null ? admin.getAssignedService().name() : "ALL")
                        .adminType(admin.getAdminType() != null ? admin.getAdminType().name() : "MAIN_ADMIN")
                        .firstName(firstName)
                        .lastName(lastName)
                        .mobileNumber(mobileNumber)
                        .build())
                .authentication(AdminLoginResponse.AuthenticationInfo.builder()
                        .accessToken(accessToken)
                        .accessTokenExpiresIn("15m")
                        .refreshToken(refreshToken)
                        .refreshTokenExpiresIn("30d")
                        .build())
                .sessionInfo(AdminLoginResponse.SessionInfo.builder()
                        .loginTime(LocalDateTime.now().toString())
                        .ipAddress(httpRequest.getRemoteAddr())
                        .device(httpRequest.getHeader("User-Agent"))
                        .build())
                .build();
    }

    public AdminLoginResponse loginWithOtp(AdminLoginRequest request,
                                            String otp,
                                            HttpServletRequest httpRequest) {
        // Admin login should now go through User Service
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Admin login should be performed through User Service at /api/v1/auth/login");
    }

    public AdminProfileResponse updateProfile(UUID adminId,
                                              UpdateAdminProfileRequest request,
                                              HttpServletRequest httpRequest) {

        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));

        java.util.List<String> updatedFields = new java.util.ArrayList<>();

        if (request.getFirstName() != null && !request.getFirstName().trim().isEmpty()) {
            admin.setFirstName(sanitizeInput(request.getFirstName()));
            updatedFields.add("firstName");
        }

        if (request.getLastName() != null && !request.getLastName().trim().isEmpty()) {
            admin.setLastName(sanitizeInput(request.getLastName()));
            updatedFields.add("lastName");
        }

        if (request.getProfilePhoto() != null) {
            admin.setProfilePhoto(request.getProfilePhoto().trim());
            updatedFields.add("profilePhoto");
        }

        if (request.getCoverPhoto() != null) {
            admin.setCoverPhoto(request.getCoverPhoto().trim());
            updatedFields.add("coverPhoto");
        }

        if (request.getMobileNumber() != null) {
            admin.setMobileNumber(sanitizeInput(request.getMobileNumber()));
            updatedFields.add("mobileNumber");
        }

        if (request.getPreferredLanguage() != null && !request.getPreferredLanguage().trim().isEmpty()) {
            admin.setPreferredLanguage(request.getPreferredLanguage().trim().toUpperCase());
            updatedFields.add("preferredLanguage");
        }

        if (request.getCity() != null) {
            admin.setCity(sanitizeInput(request.getCity()));
            updatedFields.add("city");
        }

        if (request.getState() != null) {
            admin.setState(sanitizeInput(request.getState()));
            updatedFields.add("state");
        }

        if (request.getCountry() != null) {
            admin.setCountry(sanitizeInput(request.getCountry()));
            updatedFields.add("country");
        }

        if (updatedFields.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "No valid fields provided for update");
        }

        Admin savedAdmin = adminRepository.save(admin);

        String ipAddress = extractClientIp(httpRequest);
        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null
                ? httpRequest.getHeader("User-Agent") : "Unknown Device";

        auditService.logAction(adminId, "ADMIN_PROFILE_UPDATED: " + String.join(", ", updatedFields)
                + " from IP: " + ipAddress + " Device: " + device);

        return AdminProfileResponse.builder()
                .success(true)
                .message("Admin profile updated successfully")
                .timestamp(LocalDateTime.now().toString())
                .data(AdminProfileResponse.DataInfo.builder()
                        .admin(mapToAdminInfo(savedAdmin))
                        .ipAddress(ipAddress)
                        .device(device)
                        .build())
                .build();
    }

    public AdminProfileResponse getProfile(UUID adminId,
                                           HttpServletRequest httpRequest) {

        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));

        String ipAddress = extractClientIp(httpRequest);
        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null
                ? httpRequest.getHeader("User-Agent") : "Unknown Device";

        return AdminProfileResponse.builder()
                .success(true)
                .message("Admin profile fetched successfully")
                .timestamp(LocalDateTime.now().toString())
                .data(AdminProfileResponse.DataInfo.builder()
                        .admin(mapToAdminInfo(admin))
                        .ipAddress(ipAddress)
                        .device(device)
                        .build())
                .build();
    }

    private AdminProfileResponse.AdminInfo mapToAdminInfo(Admin admin) {
        return AdminProfileResponse.AdminInfo.builder()
                .id(admin.getId())
                .email(admin.getEmail())
                .role(admin.getRole())
                .adminType(admin.getAdminType() != null ? admin.getAdminType().name() : null)
                .firstName(admin.getFirstName())
                .lastName(admin.getLastName())
                .profilePhoto(admin.getProfilePhoto())
                .coverPhoto(admin.getCoverPhoto())
                .mobileNumber(admin.getMobileNumber())
                .preferredLanguage(admin.getPreferredLanguage())
                .city(admin.getCity())
                .state(admin.getState())
                .country(admin.getCountry())
                .updatedAt(admin.getUpdatedAt() != null ? admin.getUpdatedAt().toString() : null)
                .build();
    }

    private String sanitizeInput(String input) {
        if (input == null) return null;
        return input.trim().replaceAll("<[^>]*>", "");
    }

    private String extractClientIp(HttpServletRequest httpRequest) {
        if (httpRequest == null) return "127.0.0.1";
        String ip = httpRequest.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = httpRequest.getRemoteAddr();
        } else {
            ip = ip.split(",")[0].trim();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip;
    }

    public LogoutResponse logout(UUID adminId, HttpServletRequest httpRequest) {

        // Fetch admin from database
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        String ipAddress = httpRequest.getRemoteAddr();

        if (ipAddress.equals("0:0:0:0:0:0:0:1")) {
            ipAddress = "127.0.0.1";
        }

        String device = httpRequest.getHeader("User-Agent");

        if (device == null) {
            device = "Unknown Device";
        }

        auditService.logAction(adminId,
                "ADMIN_LOGOUT from IP: " + ipAddress + " Device: " + device);

        return LogoutResponse.builder()
                .success(true)
                .message("Admin logged out successfully")
                .timestamp(java.time.LocalDateTime.now().toString())
                .data(LogoutResponse.LogoutData.builder()
                        .admin(LogoutResponse.Admin.builder()
                                .id(admin.getId())
                                .email(admin.getEmail())
                                .role(admin.getRole())
                                .build())
                        .logoutSession(LogoutResponse.LogoutSession.builder()
                                .ipAddress(ipAddress)
                                .device(device)
                                .logoutTime(java.time.LocalDateTime.now().toString())
                                .sessionStatus("TERMINATED")
                                .build())
                        .build())
                .build();
    }

    /**
     * Main Admin only — registers a Sub Admin for one service.
     * Requires Authorization: Bearer &lt;main_admin_access_token&gt;
     */
    public AdminRegisterResponse registerAdmin(AdminRegisterRequest request) {
        AdminPrincipal principal = AdminSecurityContext.getPrincipal();
        adminPermissionService.requireMainAdmin(principal);

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return failure("email is required");
        }
        if (request.getAssignedService() == null || request.getAssignedService().isBlank()) {
            return failure("assignedService is required (e.g. ORDER_SERVICE)");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            return failure("password is required for the new Sub Admin");
        }
        if (request.getConfirmPassword() != null
                && !request.getPassword().equals(request.getConfirmPassword())) {
            return failure("Password and confirm password do not match");
        }

        String passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        if (!request.getPassword().matches(passwordRegex)) {
            return failure("Password must be at least 8 characters with uppercase, lowercase, number, and special character");
        }

        AssignedService assignedService;
        try {
            assignedService = AssignedService.valueOf(request.getAssignedService().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return failure("Invalid assignedService. Use ORDER_SERVICE, CART_SERVICE, PAYMENT_SERVICE, "
                    + "USER_SERVICE, COURSE_SERVICE, INSTRUCTOR_SERVICE");
        }
        if (assignedService == AssignedService.ALL) {
            return failure("Sub Admin cannot be assigned ALL services");
        }

        String email = request.getEmail().trim().toLowerCase();
        if (adminRepository.findByEmail(email).isPresent()) {
            return failure("Email already registered");
        }

        String mobile = request.getMobileNumber() != null ? request.getMobileNumber() : "+911234567890";
        String altMobile = request.getAlternateMobileNumber() != null ? request.getAlternateMobileNumber() : mobile;
        String firstName = request.getFirstName() != null ? request.getFirstName() : "Sub";
        String lastName = request.getLastName() != null ? request.getLastName() : "Admin";

        Admin subAdmin = Admin.builder()
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .role("SUB_ADMIN")
                .adminType(AdminType.SUB_ADMIN)
                .assignedService(assignedService)
                .approvalStatus(AdminApprovalStatus.APPROVED)
                .verified(true)
                .approvedBy(principal.getAdminId())
                .firstName(encryptionService.encrypt(firstName))
                .lastName(encryptionService.encrypt(lastName))
                .mobileNumber(encryptionService.encrypt(mobile))
                .alternateMobileNumber(encryptionService.encrypt(altMobile))
                .build();

        adminRepository.save(subAdmin);
        auditService.logAction(principal.getAdminId(),
                "SUB_ADMIN_REGISTERED:" + subAdmin.getId() + ":" + assignedService.name());

        return AdminRegisterResponse.builder()
                .success(true)
                .message("Sub Admin registered for " + assignedService.name()
                        + ". They can login with POST /login/password using their email and password.")
                .timestamp(LocalDateTime.now().toString())
                .data(AdminRegisterResponse.AdminInfo.builder()
                        .id(subAdmin.getId())
                        .email(subAdmin.getEmail())
                        .role(subAdmin.getRole())
                        .adminType(subAdmin.getAdminType().name())
                        .assignedService(subAdmin.getAssignedService().name())
                        .approvalStatus(subAdmin.getApprovalStatus().name())
                        .firstName(firstName)
                        .lastName(lastName)
                        .mobileNumber(mobile)
                        .alternateMobileNumber(altMobile)
                        .build())
                .build();
    }

    private AdminRegisterResponse failure(String message) {
        return AdminRegisterResponse.builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    private String generateOtp() {
        int otp = (int) (Math.random() * 900000) + 100000; // 6-digit numeric OTP
        return String.valueOf(otp);
    }

    public VerifyOtpResponse verifyOtp(VerifyOtpRequest request) {

        Optional<Admin> adminOptional = adminRepository.findByEmail(request.getEmail());

        if (adminOptional.isEmpty()) {
            return buildFailureResponse("Admin with this email does not exist");
        }

        Admin admin = adminOptional.get();

        // Check if already verified
        if (admin.isVerified()) {
            return buildFailureResponse("Email is already verified");
        }

        // Check if OTP is blocked
        if (admin.isOtpBlocked()) {
            return buildFailureResponse("OTP is blocked due to multiple wrong attempts. Request a new OTP.");
        }

        // Check OTP expiry
        if (admin.getOtpExpiry().isBefore(LocalDateTime.now())) {
            return buildFailureResponse("OTP has expired");
        }

        // Check OTP match
        if (!admin.getOtp().equals(request.getOtp())) {
            // Decrease attempts
            int remaining = admin.getOtpAttempts() - 1;
            admin.setOtpAttempts(remaining);

            // Block OTP if attempts exhausted
            if (remaining <= 0) {
                admin.setOtpBlocked(true);
            }

            adminRepository.save(admin);

            return VerifyOtpResponse.builder()
                    .success(false)
                    .message("Invalid OTP. Remaining attempts: " + remaining)
                    .timestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
                    .build();
        }

        // ✅ OTP correct → reset attempts and unblock
        admin.setVerified(true);
        admin.setOtp(request.getOtp());
        admin.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        admin.setOtpAttempts(3); // reset for next OTP
        admin.setOtpBlocked(false);

        adminRepository.save(admin);

        auditService.logAction(admin.getId(), "EMAIL_VERIFIED");

        // ✅ Encrypt fields for the response
        return VerifyOtpResponse.builder()
                .success(true)
                .message("Email verified successfully")
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
                .data(VerifyOtpResponse.AdminInfo.builder()
                        .id(admin.getId())
                        .email(encryptionService.encrypt(admin.getEmail()))
                        .role(encryptionService.encrypt(admin.getRole()))
                        .firstName(encryptionService.encrypt(admin.getFirstName()))
                        .lastName(encryptionService.encrypt(admin.getLastName()))
                        .mobileNumber(encryptionService.encrypt(admin.getMobileNumber()))
                        .alternateMobileNumber(encryptionService.encrypt(admin.getAlternateMobileNumber()))
                        .build())
                .build();
    }

    // helper to reduce repetition
    private VerifyOtpResponse buildFailureResponse(String message) {
        return VerifyOtpResponse.builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
                .build();
    }

    public LoginOtpResponse requestLoginOtp(String email) {
        Optional<Admin> adminOptional = adminRepository.findByEmail(email);
        if (adminOptional.isEmpty()) {
            return LoginOtpResponse.builder()
                    .success(false)
                    .message("Admin with this email does not exist")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        Admin admin = adminOptional.get();

        if (!admin.isVerified()) {
            return LoginOtpResponse.builder()
                    .success(false)
                    .message("Email is not verified. Complete registration first.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Cooldown check using OtpService
        long cooldown = otpService.getCooldownSeconds(email, "login");
        if (cooldown > 0) {
            return LoginOtpResponse.builder()
                    .success(false)
                    .message("Please wait before requesting a new OTP.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Generate OTP using OtpService
        String otp = generateOtp();
        OtpService.OtpSession otpSession = otpService.createSession(email, "login", otp, 5, 5);
        otpService.markCooldown(email, "login", 30);

        try {
            emailService.sendOtp(admin.getEmail(), otp);
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to send OTP email right now. Please try again shortly."
            );
        }

        log.info("Login OTP sent to admin: {}", admin.getEmail());

        return LoginOtpResponse.builder()
                .success(true)
                .message("Login OTP sent successfully to registered email.")
                .data(LoginOtpResponse.OtpData.builder()
                        .validForMinutes(5)
                        .otpType("login")
                        .email(encryptionService.encrypt(admin.getEmail()))
                        .expiresAt(otpSession.expiresAt().toString())
                        .cooldownSeconds(30)
                        .otpSessionId(otpSession.sessionId())
                        .build())
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    public AdminLoginResponse verifyLoginOtp(LoginOtpVerifyRequest request, HttpServletRequest httpRequest) {
        String email = request.getEmail();
        String otp = request.getOtp();
        String otpSessionId = request.getOtpSessionId();

        if (otpSessionId == null || otpSessionId.isBlank()) {
            throw new BadCredentialsException("otpSessionId is required");
        }

        // Resolve email from session if not provided
        String resolvedEmail = (email != null && !email.isBlank())
            ? email.trim().toLowerCase()
            : otpService.resolveSessionEmail(otpSessionId, "login")
                .orElseThrow(() -> new BadCredentialsException(
                    "Valid otpSessionId is required when email is not provided"
                ));

        Admin admin = adminRepository.findByEmail(resolvedEmail)
                .orElseThrow(() -> new BadCredentialsException("Admin with this email does not exist"));

        if (!admin.isVerified()) {
            throw new BadCredentialsException("Email is not verified. Complete registration first.");
        }

        // Verify OTP using OtpService
        OtpService.OtpVerifyResult result = otpService.verifySession(
                otpSessionId,
                resolvedEmail,
                otp,
                "login",
                true
        );

        if (!result.valid()) {
            throw new BadCredentialsException(result.reason());
        }

        auditService.logAction(admin.getId(), "ADMIN_OTP_LOGIN");

        String accessToken = jwtService.generateAccessToken(
                admin.getId().toString(),
                admin.getEmail(),
                admin.getRole(),
                admin.getAdminType() != null ? admin.getAdminType().name() : "MAIN_ADMIN",
                admin.getAssignedService() != null ? admin.getAssignedService().name() : "ALL"
        );

        String refreshToken = jwtService.generateRefreshToken(
                admin.getId().toString(),
                admin.getEmail(),
                admin.getRole()
        );

        String firstName = decryptSafely(admin.getFirstName(), "Admin");
        String lastName = decryptSafely(admin.getLastName(), "");
        String mobileNumber = decryptSafely(admin.getMobileNumber(), "");

        return AdminLoginResponse.builder()
                .admin(AdminLoginResponse.AdminInfo.builder()
                        .id(admin.getId())
                        .email(admin.getEmail())
                        .role(admin.getRole())
                        .assignedService(admin.getAssignedService() != null ? admin.getAssignedService().name() : "ALL")
                        .adminType(admin.getAdminType() != null ? admin.getAdminType().name() : "MAIN_ADMIN")
                        .firstName(firstName)
                        .lastName(lastName)
                        .mobileNumber(mobileNumber)
                        .build())
                .authentication(AdminLoginResponse.AuthenticationInfo.builder()
                        .accessToken(accessToken)
                        .accessTokenExpiresIn("15m")
                        .refreshToken(refreshToken)
                        .refreshTokenExpiresIn("7d")
                        .build())
                .sessionInfo(AdminLoginResponse.SessionInfo.builder()
                        .loginTime(LocalDateTime.now().toString())
                        .ipAddress(httpRequest.getRemoteAddr())
                        .device(httpRequest.getHeader("User-Agent"))
                        .build())
                .build();
    }

    public ForgotPasswordResponse forgotPassword(String email) {
        if (email == null || email.isBlank()) {
            return ForgotPasswordResponse.builder()
                    .success(false)
                    .message("Email is required")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        Optional<Admin> adminOptional = adminRepository.findByEmail(email);
        if (adminOptional.isEmpty()) {
            return ForgotPasswordResponse.builder()
                    .success(false)
                    .message("Admin with this email does not exist")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        Admin admin = adminOptional.get();

        if (!admin.isVerified()) {
            return ForgotPasswordResponse.builder()
                    .success(false)
                    .message("Email is not verified. Complete registration first.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Cooldown check using OtpService
        long cooldown = otpService.getCooldownSeconds(email, "password_reset");
        if (cooldown > 0) {
            return ForgotPasswordResponse.builder()
                    .success(false)
                    .message("Please wait before requesting a new OTP.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Generate OTP using OtpService
        String otp = generateOtp();
        OtpService.OtpSession otpSession = otpService.createSession(email, "password_reset", otp, 5, 5);
        otpService.markCooldown(email, "password_reset", 30);

        try {
            emailService.sendPasswordResetOtp(admin.getEmail(), otp);
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to send OTP email right now. Please try again shortly."
            );
        }

        log.info("Password reset OTP sent to admin: {}", admin.getEmail());

        return ForgotPasswordResponse.builder()
                .success(true)
                .message("Password reset OTP sent successfully to registered email.")
                .data(ForgotPasswordResponse.ForgotPasswordData.builder()
                        .email(encryptionService.encrypt(admin.getEmail()))
                        .otpType("password_reset")
                        .validForMinutes(5)
                        .expiresAt(otpSession.expiresAt().toString())
                        .cooldownSeconds(30)
                        .otpSessionId(otpSession.sessionId())
                        .build())
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    public VerifyOtpResponse verifyPasswordOtp(VerifyOtpRequest request) {
        String email = request.getEmail();
        String otp = request.getOtp();
        String otpSessionId = request.getOtpSessionId();

        if (otpSessionId == null || otpSessionId.isBlank()) {
            return VerifyOtpResponse.builder()
                    .success(false)
                    .message("otpSessionId is required")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Resolve email from session if not provided
        String resolvedEmail = (email != null && !email.isBlank())
            ? email.trim().toLowerCase()
            : otpService.resolveSessionEmail(otpSessionId, "password_reset")
                .orElse(null);

        if (resolvedEmail == null) {
            return VerifyOtpResponse.builder()
                    .success(false)
                    .message("Valid otpSessionId is required when email is not provided")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        Optional<Admin> adminOptional = adminRepository.findByEmail(resolvedEmail);
        if (adminOptional.isEmpty()) {
            return VerifyOtpResponse.builder()
                    .success(false)
                    .message("Admin with this email does not exist")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        Admin admin = adminOptional.get();

        if (!admin.isVerified()) {
            return VerifyOtpResponse.builder()
                    .success(false)
                    .message("Email is not verified. Complete registration first.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Verify OTP using OtpService (don't consume on success - will be consumed on password reset)
        OtpService.OtpVerifyResult result = otpService.verifySession(
                otpSessionId,
                resolvedEmail,
                otp,
                "password_reset",
                false
        );

        if (!result.valid()) {
            return VerifyOtpResponse.builder()
                    .success(false)
                    .message(result.reason())
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        String firstName = decryptSafely(admin.getFirstName(), "Admin");
        String lastName = decryptSafely(admin.getLastName(), "");
        String mobileNumber = decryptSafely(admin.getMobileNumber(), "");

        return VerifyOtpResponse.builder()
                .success(true)
                .message("OTP verified successfully. You can now reset your password.")
                .timestamp(LocalDateTime.now().toString())
                .otpSessionId(otpSessionId)
                .data(VerifyOtpResponse.AdminInfo.builder()
                        .id(admin.getId())
                        .email(admin.getEmail())
                        .role(admin.getRole())
                        .firstName(firstName)
                        .lastName(lastName)
                        .mobileNumber(mobileNumber)
                        .alternateMobileNumber(admin.getAlternateMobileNumber())
                        .build())
                .build();
    }

    public PasswordResetResponse resetPassword(PasswordResetRequest request) {
        String email = request.getEmail();
        String otp = request.getOtp();
        String otpSessionId = request.getOtpSessionId();
        String newPassword = request.getNewPassword();
        String confirmPassword = request.getConfirmPassword();

        if (otpSessionId == null || otpSessionId.isBlank()) {
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("otpSessionId is required")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        if (newPassword == null || newPassword.isBlank()) {
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("New password is required")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        if (!newPassword.equals(confirmPassword)) {
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("Passwords do not match")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Password strength check
        String passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        if (!newPassword.matches(passwordRegex)) {
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("Password must be at least 8 characters, include uppercase, lowercase, number, and special character")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Resolve email from session if not provided
        String resolvedEmail = (email != null && !email.isBlank())
            ? email.trim().toLowerCase()
            : otpService.resolveSessionEmail(otpSessionId, "password_reset")
                .orElse(null);

        if (resolvedEmail == null) {
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("Valid otpSessionId is required when email is not provided")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        Optional<Admin> adminOptional = adminRepository.findByEmail(resolvedEmail);
        if (adminOptional.isEmpty()) {
            return PasswordResetResponse.builder()
                    .success(false)
                    .message("Admin with this email does not exist")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        Admin admin = adminOptional.get();

        // Verify OTP using OtpService (consume on success)
        OtpService.OtpVerifyResult result = otpService.verifySession(
                otpSessionId,
                resolvedEmail,
                otp,
                "password_reset",
                true
        );

        if (!result.valid()) {
            return PasswordResetResponse.builder()
                    .success(false)
                    .message(result.reason())
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Update password
        log.info("ADMIN PASSWORD RESET DEBUG - email={}, passwordLength={}",
                resolvedEmail,
                newPassword != null ? newPassword.length() : null);

        String encodedPassword = passwordEncoder.encode(newPassword);
        log.info("ADMIN PASSWORD RESET DEBUG - encoded hash length={}, prefix={}",
                encodedPassword.length(),
                encodedPassword.substring(0, 4));

        admin.setPassword(encodedPassword);
        adminRepository.save(admin);

        // Verify password was saved correctly
        Admin savedAdmin = adminRepository.findByEmail(resolvedEmail).orElseThrow();
        boolean resetPasswordMatches =
                passwordEncoder.matches(newPassword, savedAdmin.getPassword());
        log.info("ADMIN PASSWORD RESET DEBUG - passwordMatchesAfterSave={}",
                resetPasswordMatches);

        auditService.logAction(admin.getId(), "ADMIN_PASSWORD_RESET");

        String firstName = decryptSafely(admin.getFirstName(), "Admin");
        String lastName = decryptSafely(admin.getLastName(), "");

        return PasswordResetResponse.builder()
                .success(true)
                .message("Password reset successfully")
                .timestamp(LocalDateTime.now().toString())
                .data(PasswordResetResponse.AdminInfo.builder()
                        .id(admin.getId())
                        .email(admin.getEmail())
                        .firstName(firstName)
                        .lastName(lastName)
                        .role(admin.getRole())
                        .build())
                .build();
    }

    public ResendOtpResponse resendOtp(String email) {
        Optional<Admin> adminOptional = adminRepository.findByEmail(email);
        if (adminOptional.isEmpty()) {
            return ResendOtpResponse.builder()
                    .success(false)
                    .message("Admin with this email does not exist")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        Admin admin = adminOptional.get();

        // ✅ For registration OTP, block if already verified
        if (!admin.isVerified() && admin.getOtp() == null) {
            return ResendOtpResponse.builder()
                    .success(false)
                    .message("Email is already verified or registration not pending OTP")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Calculate cooldown based on resend attempt count
        int attemptsLeft = admin.getOtpAttempts(); // max 3
        long secondsSinceLastOtp = admin.getLastOtpSentAt() != null
                ? java.time.Duration.between(admin.getLastOtpSentAt(), LocalDateTime.now()).getSeconds()
                : Long.MAX_VALUE;

        long requiredCooldown;
        switch (3 - attemptsLeft + 1) {
            case 1 -> requiredCooldown = 30;      // 1st resend → 30 sec
            case 2 -> requiredCooldown = 120;     // 2nd resend → 2 min
            case 3 -> requiredCooldown = 3600;    // 3rd resend → 1 hr
            default -> requiredCooldown = 0;
        }

        if (secondsSinceLastOtp < requiredCooldown) {
            return ResendOtpResponse.builder()
                    .success(false)
                    .message("Please wait " + (requiredCooldown - secondsSinceLastOtp) + " seconds before requesting a new OTP.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        if (attemptsLeft <= 0) {
            return ResendOtpResponse.builder()
                    .success(false)
                    .message("Maximum OTP attempts reached. Please contact support.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Generate new OTP
        String otp = generateOtp();
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);

        admin.setOtp(otp);
        admin.setOtpExpiry(expiry);
        admin.setLastOtpSentAt(LocalDateTime.now());
        admin.setOtpAttempts(attemptsLeft - 1); // decrease remaining attempts
        admin.setOtpBlocked(false); // unblock OTP if it was blocked
        adminRepository.save(admin);

        emailService.sendOtp(admin.getEmail(), otp);

        log.info("OTP resent to admin: {}", admin.getEmail());

        return ResendOtpResponse.builder()
                .success(true)
                .message("OTP resent successfully")
                .data(ResendOtpResponse.OtpData.builder()
                        .validForMinutes(5)
                        .otpType("resend")
                        .email(encryptionService.encrypt(admin.getEmail()))
                        .expiresAt(expiry.toString())
                        .attemptsLeft(admin.getOtpAttempts())
                        .cooldownSeconds(requiredCooldown)
                        .build())
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    public LoginOtpResponse resendLoginOtp(ResendOtpRequest request) {
        String otpSessionId = request.getOtpSessionId();

        if (otpSessionId == null || otpSessionId.isBlank()) {
            return LoginOtpResponse.builder()
                    .success(false)
                    .message("otpSessionId is required")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Resolve email from S1 using OtpService
        Optional<String> emailOptional = otpService.resolveSessionEmail(otpSessionId, "login");
        if (emailOptional.isEmpty()) {
            return LoginOtpResponse.builder()
                    .success(false)
                    .message("Invalid or expired OTP session")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        String email = emailOptional.get();

        // Find the admin using resolved email
        Optional<Admin> adminOptional = adminRepository.findByEmail(email);
        if (adminOptional.isEmpty()) {
            return LoginOtpResponse.builder()
                    .success(false)
                    .message("Admin with this email does not exist")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        Admin admin = adminOptional.get();

        // Validate admin status/verification
        if (!admin.isVerified()) {
            return LoginOtpResponse.builder()
                    .success(false)
                    .message("Email is not verified. Complete registration first.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Check existing cooldown
        long cooldown = otpService.getCooldownSeconds(email, "login");
        if (cooldown > 0) {
            return LoginOtpResponse.builder()
                    .success(false)
                    .message("Please wait " + cooldown + " seconds before requesting a new OTP.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Generate new OTP
        String newOtp = generateOtp();

        // Send email FIRST
        try {
            emailService.sendOtp(admin.getEmail(), newOtp);
        } catch (RuntimeException ex) {
            // Email failed: keep S1, do not create S2, do not delete S1, do not apply new cooldown
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to send OTP email right now. Please try again shortly."
            );
        }

        // Email succeeded: create S2, delete S1, apply cooldown
        OtpService.OtpSession newOtpSession = otpService.createSession(email, "login", newOtp, 5, 5);
        otpService.deleteSession(otpSessionId); // Delete S1
        otpService.markCooldown(email, "login", 30);

        log.info("Login OTP resent to admin: {}", admin.getEmail());

        return LoginOtpResponse.builder()
                .success(true)
                .message("Login OTP resent successfully to registered email.")
                .data(LoginOtpResponse.OtpData.builder()
                        .validForMinutes(5)
                        .otpType("login")
                        .email(encryptionService.encrypt(admin.getEmail()))
                        .expiresAt(newOtpSession.expiresAt().toString())
                        .cooldownSeconds(30)
                        .otpSessionId(newOtpSession.sessionId())
                        .build())
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    public ForgotPasswordResponse sendResetOtp(String email) {
        Optional<Admin> adminOptional = adminRepository.findByEmail(email);

        if (adminOptional.isEmpty()) {
            return ForgotPasswordResponse.builder()
                    .success(false)
                    .message("Admin with this email does not exist")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        Admin admin = adminOptional.get();

        // Cooldown: 30 seconds before resending
        long secondsSinceLastOtp = admin.getLastOtpSentAt() != null
                ? Duration.between(admin.getLastOtpSentAt(), LocalDateTime.now()).getSeconds()
                : Long.MAX_VALUE;

        if (secondsSinceLastOtp < 30) {
            return ForgotPasswordResponse.builder()
                    .success(false)
                    .message("Please wait " + (30 - secondsSinceLastOtp) + " seconds before requesting a new OTP.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Generate 6-digit OTP
        String otp = generateOtp();
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);

        admin.setOtp(otp);
        admin.setOtpExpiry(expiry);
        admin.setLastOtpSentAt(LocalDateTime.now());
        admin.setOtpAttempts(3); // reset attempts for reset
        admin.setOtpBlocked(false);
        adminRepository.save(admin);

        // Send OTP via email
        emailService.sendPasswordResetOtp(admin.getEmail(), otp);

        log.info("Password reset OTP sent to admin: {}", admin.getEmail());

        return ForgotPasswordResponse.builder()
                .success(true)
                .message("OTP sent to email. Use it within 5 minutes")
                .data(ForgotPasswordResponse.ForgotPasswordData.builder()
                        .email(encryptionService.encrypt(admin.getEmail()))
                        .otpType("password_reset")
                        .validForMinutes(5)
                        .expiresAt(expiry.toString())
                        .cooldownSeconds(30)
                        .build())
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    public ForgotPasswordResponse resendPasswordOtp(ResendOtpRequest request) {
        String otpSessionId = request.getOtpSessionId();

        if (otpSessionId == null || otpSessionId.isBlank()) {
            return ForgotPasswordResponse.builder()
                    .success(false)
                    .message("otpSessionId is required")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Resolve email from S1 using OtpService
        Optional<String> emailOptional = otpService.resolveSessionEmail(otpSessionId, "password_reset");
        if (emailOptional.isEmpty()) {
            return ForgotPasswordResponse.builder()
                    .success(false)
                    .message("Invalid or expired OTP session")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        String email = emailOptional.get();

        // Find the admin using resolved email
        Optional<Admin> adminOptional = adminRepository.findByEmail(email);
        if (adminOptional.isEmpty()) {
            return ForgotPasswordResponse.builder()
                    .success(false)
                    .message("Admin with this email does not exist")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        Admin admin = adminOptional.get();

        // Validate admin status/verification
        if (!admin.isVerified()) {
            return ForgotPasswordResponse.builder()
                    .success(false)
                    .message("Email is not verified. Complete registration first.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Check existing cooldown
        long cooldown = otpService.getCooldownSeconds(email, "password_reset");
        if (cooldown > 0) {
            return ForgotPasswordResponse.builder()
                    .success(false)
                    .message("Please wait " + cooldown + " seconds before requesting a new OTP.")
                    .timestamp(LocalDateTime.now().toString())
                    .build();
        }

        // Generate new OTP
        String newOtp = generateOtp();

        // Send email FIRST
        try {
            emailService.sendPasswordResetOtp(admin.getEmail(), newOtp);
        } catch (RuntimeException ex) {
            // Email failed: keep S1, do not create S2, do not delete S1, do not apply new cooldown
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to send OTP email right now. Please try again shortly."
            );
        }

        // Email succeeded: create S2, delete S1, apply cooldown
        OtpService.OtpSession newOtpSession = otpService.createSession(email, "password_reset", newOtp, 5, 5);
        otpService.deleteSession(otpSessionId); // Delete S1
        otpService.markCooldown(email, "password_reset", 30);

        log.info("Password reset OTP resent to admin: {}", admin.getEmail());

        return ForgotPasswordResponse.builder()
                .success(true)
                .message("Password reset OTP resent successfully to registered email.")
                .data(ForgotPasswordResponse.ForgotPasswordData.builder()
                        .email(encryptionService.encrypt(admin.getEmail()))
                        .otpType("password_reset")
                        .validForMinutes(5)
                        .expiresAt(newOtpSession.expiresAt().toString())
                        .cooldownSeconds(30)
                        .otpSessionId(newOtpSession.sessionId())
                        .build())
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    private String decryptSafely(String value, String defaultValue) {
        if (value == null) return defaultValue;
        try {
            return encryptionService.decrypt(value);
        } catch (Exception e) {
            return value;
        }
    }

    public AdminProfileResponse uploadProfilePhoto(UUID adminId,
                                                   org.springframework.web.multipart.MultipartFile file,
                                                   HttpServletRequest httpRequest) {
        validateImageFile(file);
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));

        String photoUrl = googleDriveService.uploadFile(file);
        admin.setProfilePhoto(photoUrl);
        Admin savedAdmin = adminRepository.save(admin);

        String ipAddress = extractClientIp(httpRequest);
        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null
                ? httpRequest.getHeader("User-Agent") : "Unknown Device";
        auditService.logAction(adminId, "ADMIN_PROFILE_PHOTO_UPLOADED: " + photoUrl);

        return AdminProfileResponse.builder()
                .success(true)
                .message("Profile photo uploaded successfully")
                .timestamp(LocalDateTime.now().toString())
                .data(AdminProfileResponse.DataInfo.builder()
                        .admin(mapToAdminInfo(savedAdmin))
                        .ipAddress(ipAddress)
                        .device(device)
                        .build())
                .build();
    }

    public AdminProfileResponse deleteProfilePhoto(UUID adminId,
                                                   HttpServletRequest httpRequest) {
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));

        admin.setProfilePhoto(null);
        Admin savedAdmin = adminRepository.save(admin);

        String ipAddress = extractClientIp(httpRequest);
        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null
                ? httpRequest.getHeader("User-Agent") : "Unknown Device";
        auditService.logAction(adminId, "ADMIN_PROFILE_PHOTO_DELETED");

        return AdminProfileResponse.builder()
                .success(true)
                .message("Profile photo deleted successfully")
                .timestamp(LocalDateTime.now().toString())
                .data(AdminProfileResponse.DataInfo.builder()
                        .admin(mapToAdminInfo(savedAdmin))
                        .ipAddress(ipAddress)
                        .device(device)
                        .build())
                .build();
    }

    public AdminProfileResponse uploadCoverPhoto(UUID adminId,
                                                 org.springframework.web.multipart.MultipartFile file,
                                                 HttpServletRequest httpRequest) {
        validateImageFile(file);
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));

        String coverUrl = googleDriveService.uploadFile(file);
        admin.setCoverPhoto(coverUrl);
        Admin savedAdmin = adminRepository.save(admin);

        String ipAddress = extractClientIp(httpRequest);
        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null
                ? httpRequest.getHeader("User-Agent") : "Unknown Device";
        auditService.logAction(adminId, "ADMIN_COVER_PHOTO_UPLOADED: " + coverUrl);

        return AdminProfileResponse.builder()
                .success(true)
                .message("Cover photo uploaded successfully")
                .timestamp(LocalDateTime.now().toString())
                .data(AdminProfileResponse.DataInfo.builder()
                        .admin(mapToAdminInfo(savedAdmin))
                        .ipAddress(ipAddress)
                        .device(device)
                        .build())
                .build();
    }

    public AdminProfileResponse deleteCoverPhoto(UUID adminId,
                                                 HttpServletRequest httpRequest) {
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));

        admin.setCoverPhoto(null);
        Admin savedAdmin = adminRepository.save(admin);

        String ipAddress = extractClientIp(httpRequest);
        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null
                ? httpRequest.getHeader("User-Agent") : "Unknown Device";
        auditService.logAction(adminId, "ADMIN_COVER_PHOTO_DELETED");

        return AdminProfileResponse.builder()
                .success(true)
                .message("Cover photo deleted successfully")
                .timestamp(LocalDateTime.now().toString())
                .data(AdminProfileResponse.DataInfo.builder()
                        .admin(mapToAdminInfo(savedAdmin))
                        .ipAddress(ipAddress)
                        .device(device)
                        .build())
                .build();
    }

    private void validateImageFile(org.springframework.web.multipart.MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is required and cannot be empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || (!contentType.startsWith("image/") && !contentType.equals("application/octet-stream"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only image files (JPEG, PNG, WebP) are allowed");
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File size exceeds 10MB limit");
        }
    }

}
