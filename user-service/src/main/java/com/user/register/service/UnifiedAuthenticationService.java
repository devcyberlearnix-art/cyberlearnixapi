package com.user.register.service;







import com.user.register.dto.unified.*;
import com.cyberlearnix.commonlibs.dto.UserLoginEvent;
import com.user.register.util.DynamicDeviceAndLocationResolver;
import com.user.register.util.DynamicDeviceAndLocationResolver.ClientContext;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;




import com.user.register.entity.User;






import com.user.register.repository.UserRepository;



import com.user.register.security.UnifiedJwtService;



import lombok.RequiredArgsConstructor;



import lombok.extern.slf4j.Slf4j;
import com.user.register.service.SessionService;







import org.springframework.http.HttpStatus;



import org.springframework.http.ResponseEntity;



import org.springframework.security.crypto.password.PasswordEncoder;



import org.springframework.stereotype.Service;



import org.springframework.web.client.RestTemplate;


import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

import org.springframework.web.server.ResponseStatusException;







import jakarta.servlet.http.HttpServletRequest;



import java.time.LocalDateTime;



import java.util.*;







@Service



@RequiredArgsConstructor



@Slf4j



public class UnifiedAuthenticationService {







    private final UserRepository userRepository;
    private final KafkaTemplate<String, UserLoginEvent> kafkaTemplate;
    @Value("${app.kafka.topic.user-login:user-login-topic}")
    private String userLoginTopic;



    private final PasswordEncoder passwordEncoder;



    private final UnifiedJwtService unifiedJwtService;



    private final RestTemplate restTemplate;



    private final TokenBlacklistService tokenBlacklistService;



    private final OtpService otpService;



    private final EmailService emailService;
    private final SessionService sessionService;
    private final DynamicDeviceAndLocationResolver deviceResolver;







    @Value("${admin.service.url:http://localhost:8087}")



    private String adminServiceUrl;







    public String extractEmailFromToken(String token) {



        return unifiedJwtService.extractEmail(token);



    }







    public ResponseEntity<LoginResponse> login(LoginRequest request, HttpServletRequest httpRequest) {



        String email = request.getEmail();



        String password = request.getPassword();







        // Try to find user in user database first



        Optional<User> userOptional = userRepository.findByEmail(email);







        if (userOptional.isPresent()) {



            return handleUserLogin(userOptional.get(), password, httpRequest);



        }







        // If not found in user database, try admin login



        return tryAdminLogin(email, password, httpRequest);



    }







    private ResponseEntity<LoginResponse> handleUserLogin(User user, String password, HttpServletRequest httpRequest) {



        // Validate password



        if (password != null && !passwordEncoder.matches(password, user.getPassword())) {



            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");



        }







        // Check account status



        if (user.getStatus() == User.Status.PENDING_VERIFICATION) {



            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Email not verified");



        }



        if (user.getStatus() == User.Status.LOCKED) {



            throw new ResponseStatusException(HttpStatus.LOCKED, "Account locked due to too many failed login attempts");



        }



        if (user.getStatus() == User.Status.SUSPENDED) {



            // Reactivate suspended account on login
            user.setStatus(User.Status.ACTIVE);
            userRepository.save(user);
            log.info("User {} reactivated from SUSPENDED status on login", user.getId());



        }







        // Check instructor approval



        if (user.getRole() == User.Role.INSTRUCTOR && !user.getIsInstructorApproved()) {



            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Instructor account not approved yet");



        }







        // Generate tokens



        String accessToken = unifiedJwtService.generateAccessToken(



                user.getId().toString(),



                user.getEmail(),



                user.getRole().name(),



                null,



                null



        );







        String refreshToken = unifiedJwtService.generateRefreshToken(



                user.getId().toString(),



                user.getEmail(),



                user.getRole().name()



        );
        // Persist session in DB for user-service endpoint
        sessionService.createSession(user, httpRequest, accessToken, refreshToken);







        // Build response



        LoginResponse.UserData userData = LoginResponse.UserData.builder()



                .id(user.getId())



                .email(user.getEmail())



                .firstName(decryptField(user.getFirstName()))



                .lastName(decryptField(user.getLastName()))



                .mobileNumber(decryptField(user.getMobile()))



                .role(user.getRole().name())



                .adminType("NONE")



                .assignedService("NONE")



                .permissions(getPermissionsForRole(user.getRole().name()))



                .verified(user.getStatus() != User.Status.PENDING_VERIFICATION)



                .approved(user.getIsInstructorApproved() != null ? user.getIsInstructorApproved() : true)



                .build();







        LoginResponse.AuthenticationInfo authInfo = LoginResponse.AuthenticationInfo.builder()



                .accessToken(accessToken)



                .accessTokenExpiresIn("15 minutes")



                .refreshToken(refreshToken)



                .refreshTokenExpiresIn("30 days")



                .build();







        LoginResponse.SessionInfo sessionInfo = buildSessionInfo(httpRequest);







        LoginResponse response = LoginResponse.builder()



                .success(true)



                .message("Login successful")



                .user(userData)



                .authentication(authInfo)



                .sessionInfo(sessionInfo)



                .timestamp(LocalDateTime.now())



                .build();



        // Publish login event to Kafka (non-blocking, decrypted names)
        try {
            String firstName = decryptField(user.getFirstName());
            String lastName  = decryptField(user.getLastName());
            String fullName  = (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
            UserLoginEvent event = new UserLoginEvent(
                    UUID.randomUUID(),
                    "USER_LOGIN",
                    user.getId(),
                    user.getEmail(),
                    fullName.trim(),
                    LocalDateTime.now(),
                    user.getIpAddress(),
                    user.getDevice(),
                    user.getBrowser(),
                    user.getOs(),
                    "UNKNOWN",
                    isNewDevice(user)
            );
            kafkaTemplate.send(userLoginTopic, user.getId().toString(), event);
            log.info("UserLoginEvent published for user {} (newDevice={})", user.getId(), event.isNewDevice());
        } catch (Exception e) {
            log.error("Failed to publish UserLoginEvent for user {}", user.getId(), e);
        }







        return ResponseEntity.ok(response);
    }

    /**
     * Social Login / Continue with OAuth provider (Google, GitHub, LinkedIn)
     * Authenticates existing user or registers new student user
     */
    public ResponseEntity<LoginResponse> socialLogin(SocialLoginRequest request, HttpServletRequest httpRequest) {
        if (request == null || request.getProvider() == null || request.getProvider().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provider is required (google, github, linkedin)");
        }

        String provider = request.getProvider().trim().toLowerCase();
        if (!List.of("google", "github", "linkedin").contains(provider)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported OAuth provider: '" + request.getProvider() + "'. Supported providers are: google, github, linkedin");
        }

        String email = request.getEmail();
        if (email == null || email.isBlank()) {
            if ("github".equals(provider) && request.getProviderId() != null && !request.getProviderId().isBlank()) {
                email = request.getProviderId() + "@github-user.local";
            } else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required for social login with " + provider);
            }
        }
        email = email.trim().toLowerCase();

        Optional<User> userOptional = userRepository.findByEmail(email);
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();

            if (user.getStatus() == User.Status.LOCKED) {
                throw new ResponseStatusException(HttpStatus.LOCKED, "Account locked due to too many failed login attempts");
            }

            if (user.getStatus() == User.Status.SUSPENDED || user.getStatus() == User.Status.PENDING_VERIFICATION) {
                user.setStatus(User.Status.ACTIVE);
            }

            if (user.getProvider() == null || user.getProvider().isBlank()) {
                user.setProvider(provider);
            }
            if (request.getProviderId() != null && !request.getProviderId().isBlank() && (user.getProviderId() == null || user.getProviderId().isBlank())) {
                user.setProviderId(request.getProviderId());
            }
            if (request.getProfilePhoto() != null && !request.getProfilePhoto().isBlank() && (user.getProfilePhoto() == null || user.getProfilePhoto().isBlank())) {
                user.setProfilePhoto(request.getProfilePhoto());
            }
            if (request.getFirstName() != null && !request.getFirstName().isBlank() && (user.getFirstName() == null || user.getFirstName().isBlank())) {
                user.setFirstName(encryptField(request.getFirstName()));
            }
            if (request.getLastName() != null && !request.getLastName().isBlank() && (user.getLastName() == null || user.getLastName().isBlank())) {
                user.setLastName(encryptField(request.getLastName()));
            }

            user.setLastLogin(LocalDateTime.now());
            user = userRepository.save(user);
        } else {
            // Register new social user
            user = User.builder()
                    .email(email)
                    .role(User.Role.STUDENT)
                    .status(User.Status.ACTIVE)
                    .provider(provider)
                    .providerId(request.getProviderId())
                    .profilePhoto(request.getProfilePhoto())
                    .firstName(request.getFirstName() != null ? encryptField(request.getFirstName()) : "")
                    .lastName(request.getLastName() != null ? encryptField(request.getLastName()) : "")
                    .createdAt(LocalDateTime.now())
                    .lastLogin(LocalDateTime.now())
                    .build();
            user = userRepository.save(user);
            log.info("Registered new user {} via social login provider {}", user.getId(), provider);
        }

        // Generate tokens
        String accessToken = unifiedJwtService.generateAccessToken(
                user.getId().toString(),
                user.getEmail(),
                user.getRole().name(),
                null,
                null
        );

        String refreshToken = unifiedJwtService.generateRefreshToken(
                user.getId().toString(),
                user.getEmail(),
                user.getRole().name()
        );

        // Persist session
        sessionService.createSession(user, httpRequest, accessToken, refreshToken);

        // Build user data
        LoginResponse.UserData userData = LoginResponse.UserData.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(decryptField(user.getFirstName()))
                .lastName(decryptField(user.getLastName()))
                .mobileNumber(decryptField(user.getMobile()))
                .role(user.getRole().name())
                .adminType("NONE")
                .assignedService("NONE")
                .permissions(getPermissionsForRole(user.getRole().name()))
                .verified(true)
                .approved(user.getIsInstructorApproved() != null ? user.getIsInstructorApproved() : true)
                .build();

        LoginResponse.AuthenticationInfo authInfo = LoginResponse.AuthenticationInfo.builder()
                .accessToken(accessToken)
                .accessTokenExpiresIn("15 minutes")
                .refreshToken(refreshToken)
                .refreshTokenExpiresIn("30 days")
                .build();

        LoginResponse.SessionInfo sessionInfo = buildSessionInfo(httpRequest);

        LoginResponse response = LoginResponse.builder()
                .success(true)
                .message("Social login successful with " + provider)
                .user(userData)
                .authentication(authInfo)
                .sessionInfo(sessionInfo)
                .timestamp(LocalDateTime.now())
                .build();

        // Publish login event to Kafka
        try {
            String firstName = decryptField(user.getFirstName());
            String lastName = decryptField(user.getLastName());
            String fullName = (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
            UserLoginEvent event = new UserLoginEvent(
                    UUID.randomUUID(),
                    "USER_LOGIN",
                    user.getId(),
                    user.getEmail(),
                    fullName.trim(),
                    LocalDateTime.now(),
                    user.getIpAddress(),
                    user.getDevice(),
                    user.getBrowser(),
                    user.getOs(),
                    provider.toUpperCase(),
                    isNewDevice(user)
            );
            kafkaTemplate.send(userLoginTopic, user.getId().toString(), event);
            log.info("UserLoginEvent published for social login user {} via {}", user.getId(), provider);
        } catch (Exception e) {
            log.error("Failed to publish UserLoginEvent for social login user {}", user.getId(), e);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get list of supported OAuth providers and authorization metadata
     */
    public ResponseEntity<OAuthProviderResponse> getOAuthProviders() {
        List<OAuthProviderResponse.ProviderInfo> list = List.of(
                OAuthProviderResponse.ProviderInfo.builder()
                        .id("google")
                        .name("Google")
                        .authorizationUrl("/oauth2/authorization/google")
                        .icon("https://auth.cyberlearnix.com/icons/google.svg")
                        .scope("email,profile")
                        .enabled(true)
                        .build(),
                OAuthProviderResponse.ProviderInfo.builder()
                        .id("github")
                        .name("GitHub")
                        .authorizationUrl("/oauth2/authorization/github")
                        .icon("https://auth.cyberlearnix.com/icons/github.svg")
                        .scope("read:user,user:email")
                        .enabled(true)
                        .build(),
                OAuthProviderResponse.ProviderInfo.builder()
                        .id("linkedin")
                        .name("LinkedIn")
                        .authorizationUrl("/oauth2/authorization/linkedin")
                        .icon("https://auth.cyberlearnix.com/icons/linkedin.svg")
                        .scope("openid,profile,email")
                        .enabled(true)
                        .build()
        );

        return ResponseEntity.ok(OAuthProviderResponse.builder()
                .success(true)
                .message("OAuth providers retrieved successfully")
                .providers(list)
                .build());
    }

    private String encryptField(String value) {
        if (value == null || value.isBlank()) return "";
        try {
            return com.user.register.util.SecurityUtils.encrypt(value, "1234567890123456");
        } catch (Exception e) {
            return value;
        }
    }







    private ResponseEntity<LoginResponse> tryAdminLogin(String email, String password, HttpServletRequest httpRequest) {



        try {
            Map<String, Object> adminRequest = new HashMap<>();



            adminRequest.put("email", email);



            adminRequest.put("password", password);







            String adminLoginUrl = adminServiceUrl + "/api/v1/admin/login";



            ResponseEntity<Map> adminResponse = restTemplate.postForEntity(adminLoginUrl, adminRequest, Map.class);







            if (adminResponse.getStatusCode() == HttpStatus.OK && adminResponse.getBody() != null) {



                Map<String, Object> adminBody = adminResponse.getBody();



                return convertAdminResponseToUnified(adminBody, httpRequest);



            }



        } catch (Exception e) {



            log.error("Admin login failed for email: {}", email, e);



        }







        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");



    }







    private ResponseEntity<LoginResponse> convertAdminResponseToUnified(Map<String, Object> adminBody, HttpServletRequest httpRequest) {



        Map<String, Object> adminData = (Map<String, Object>) adminBody.get("admin");



        Map<String, Object> sessionData = (Map<String, Object>) adminBody.get("sessionInfo");







        if (adminData == null) {



            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Invalid admin response format");



        }







        String adminId = (String) adminData.get("id");



        String email = (String) adminData.get("email");



        String role = (String) adminData.get("role");



        String adminType = (String) adminData.get("adminType");



        String assignedService = (String) adminData.get("assignedService");







        // Generate JWT tokens using User Service's unified JWT service



        String accessToken = unifiedJwtService.generateAccessToken(



                adminId,



                email,



                role,



                adminType,



                assignedService



        );







        String refreshToken = unifiedJwtService.generateRefreshToken(



                adminId,



                email,



                role



        );







        LoginResponse.UserData userData = LoginResponse.UserData.builder()



                .id(UUID.fromString(adminId))



                .email(email)



                .firstName((String) adminData.get("firstName"))



                .lastName((String) adminData.get("lastName"))



                .mobileNumber((String) adminData.get("mobileNumber"))



                .role(role)



                .adminType(adminType)



                .assignedService(assignedService)



                .permissions(getPermissionsForRole(role, adminType))



                .verified(true)



                .approved(true)



                .build();







        LoginResponse.AuthenticationInfo authInfo = LoginResponse.AuthenticationInfo.builder()



                .accessToken(accessToken)



                .accessTokenExpiresIn("15m")



                .refreshToken(refreshToken)



                .refreshTokenExpiresIn("30d")



                .build();







        LoginResponse.SessionInfo sessionInfo = LoginResponse.SessionInfo.builder()



                .loginTime((String) sessionData.get("loginTime"))



                .ipAddress((String) sessionData.get("ipAddress"))



                .device((String) sessionData.get("device"))



                .build();







        LoginResponse response = LoginResponse.builder()



                .success(true)



                .message("Admin login successful")



                .user(userData)



                .authentication(authInfo)



                .sessionInfo(sessionInfo)



                .timestamp(LocalDateTime.now())



                .build();







        return ResponseEntity.ok(response);



    }







    public ResponseEntity<RefreshTokenResponse> refreshToken(String refreshToken) {







        if (!unifiedJwtService.validateToken(refreshToken) || tokenBlacklistService.isBlacklisted(refreshToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }







        if (unifiedJwtService.isTokenExpired(refreshToken)) {



            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token expired");



        }







        String userId = unifiedJwtService.extractUserId(refreshToken);



        String email = unifiedJwtService.extractEmail(refreshToken);



        String role = unifiedJwtService.extractRole(refreshToken);







        // Generate new tokens



        String newAccessToken = unifiedJwtService.generateAccessToken(userId, email, role, null, null);



        String newRefreshToken = unifiedJwtService.generateRefreshToken(userId, email, role);







        // Blacklist old refresh token



        tokenBlacklistService.blacklistToken(refreshToken);







        RefreshTokenResponse.AuthenticationInfo authInfo = RefreshTokenResponse.AuthenticationInfo.builder()



                .accessToken(newAccessToken)



                .accessTokenExpiresIn("15 minutes")



                .refreshToken(newRefreshToken)



                .refreshTokenExpiresIn("30 days")



                .build();







        RefreshTokenResponse response = RefreshTokenResponse.builder()



                .success(true)



                .message("Token refreshed successfully")



                .authentication(authInfo)



                .timestamp(LocalDateTime.now())



                .build();







        return ResponseEntity.ok(response);



    }







    public ResponseEntity<Map<String, Object>> logout(String accessToken, String refreshToken) {



        // Blacklist both tokens



        if (accessToken != null) {



            tokenBlacklistService.blacklistToken(accessToken);



        }



        if (refreshToken != null) {



            tokenBlacklistService.blacklistToken(refreshToken);



        }







        Map<String, Object> response = new HashMap<>();



        response.put("success", true);



        response.put("message", "Logout successful");



        response.put("timestamp", LocalDateTime.now());







        return ResponseEntity.ok(response);



    }







    private LoginResponse.SessionInfo buildSessionInfo(HttpServletRequest httpRequest) {
        ClientContext client = deviceResolver != null ? deviceResolver.resolve(httpRequest) : null;
        String ipAddress = client != null ? client.getIpAddress() : (httpRequest != null ? httpRequest.getRemoteAddr() : "127.0.0.1");
        String device = client != null ? client.getDeviceName() : detectDevice(httpRequest != null ? httpRequest.getHeader("User-Agent") : null);

        return LoginResponse.SessionInfo.builder()
                .loginTime(LocalDateTime.now().toString())
                .ipAddress(ipAddress)
                .device(device)
                .deviceId(client != null ? client.getDeviceId() : null)
                .deviceName(client != null ? client.getDeviceName() : null)
                .deviceType(client != null ? client.getDeviceType() : "WEB")
                .browser(client != null ? client.getBrowser() : null)
                .operatingSystem(client != null ? client.getOperatingSystem() : null)
                .latitude(client != null ? client.getLatitude() : 0.0)
                .longitude(client != null ? client.getLongitude() : 0.0)
                .city(client != null ? client.getCity() : null)
                .country(client != null ? client.getCountry() : null)
                .build();
    }







    private String detectDevice(String userAgent) {
        // Dynamically detect device based on configurable patterns
        if (userAgent == null) return "Unknown Device";
        String lower = userAgent.toLowerCase();
        java.util.LinkedHashMap<String, String> patterns = new java.util.LinkedHashMap<>();
        patterns.put("postman", "Postman");
        patterns.put("android", "Android Mobile");
        patterns.put("iphone", "iPhone");
        patterns.put("ipad", "iPad");
        patterns.put("windows", "Windows Desktop");
        patterns.put("mac", "Mac Desktop");
        patterns.put("linux", "Linux Desktop");
        patterns.put("curl", "Curl");
        patterns.put("insomnia", "Insomnia");
        for (java.util.Map.Entry<String, String> entry : patterns.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return "Unknown Device";
    }







    private List<String> getPermissionsForRole(String role) {



        List<String> permissions = new ArrayList<>();



        switch (role) {



            case "STUDENT":



                permissions.addAll(Arrays.asList("course:read", "enrollment:create", "review:create"));



                break;



            case "INSTRUCTOR":



                permissions.addAll(Arrays.asList("course:create", "course:update", "course:delete", "lecture:create", "lecture:update", "lecture:delete"));



                break;



            case "MAIN_ADMIN":



                permissions.addAll(Arrays.asList("admin:all", "user:manage", "course:manage", "payment:manage", "report:view"));



                break;



            case "SUB_ADMIN":



                permissions.addAll(Arrays.asList("user:view", "course:view", "payment:view"));



                break;



        }



        return permissions;



    }







    private List<String> getPermissionsForRole(String role, String adminType) {



        if ("MAIN_ADMIN".equals(adminType)) {



            return Arrays.asList("admin:all", "user:manage", "course:manage", "payment:manage", "report:view");



        } else if ("SUB_ADMIN".equals(adminType)) {



            return Arrays.asList("user:view", "course:view", "payment:view");



        }



        return getPermissionsForRole(role);



    }







    private String decryptField(String encrypted) {



        if (encrypted == null) return "";



        try {



            return com.user.register.util.SecurityUtils.decrypt(encrypted, "1234567890123456");



        } catch (Exception e) {



            return encrypted;



        }



    }







    public ResponseEntity<Map<String, Object>> forgotPassword(ForgotPasswordRequest request) {



        if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {



            Map<String, Object> response = new HashMap<>();



            response.put("success", false);



            response.put("message", "Email is required");



            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.badRequest().body(response);



        }







        String email = request.getEmail();

        // Check if user exists in user database
        Optional<User> userOptional = userRepository.findByEmail(email);
        String otpSessionId = null;
        LocalDateTime otpSessionExpiresAt = null;
        boolean userFound = false;

        if (userOptional.isPresent()) {
            userFound = true;
            long cooldown = otpService.getCooldownSeconds(email, "password_reset");
            if (cooldown > 0) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Please wait before requesting a new OTP");
                response.put("cooldownSeconds", cooldown);
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
            }

            // Generate OTP for password reset
            String otp = generateOTP();
            OtpService.OtpSession otpSession = otpService.createSession(email, "password_reset", otp, 5, 5);
            otpService.markCooldown(email, "password_reset", 30);
            otpSessionId = otpSession.sessionId();
            otpSessionExpiresAt = otpSession.expiresAt();

            // Send OTP via email
            try {
                emailService.sendPasswordResetOtp(email, otp);
            } catch (Exception e) {
                log.error("Failed to send password reset OTP email to: {}", email, e);
            }

            log.info("Password reset OTP sent to user: {}", email);

        } else {
            // Try admin service if user is not in local user repository
            try {
                if (adminServiceUrl != null && !adminServiceUrl.isBlank() && restTemplate != null) {
                    Map<String, Object> adminRequest = new HashMap<>();
                    adminRequest.put("email", email);

                    String adminUrl = adminServiceUrl + "/api/v1/admin/password/forgot";
                    ResponseEntity<Map> adminResponse = restTemplate.postForEntity(adminUrl, adminRequest, Map.class);

                    if (adminResponse.getBody() != null) {
                        Object successValue = adminResponse.getBody().get("success");
                        boolean adminSuccess = Boolean.parseBoolean(String.valueOf(successValue));
                        if (adminSuccess) {
                            userFound = true;
                            Map<String, Object> adminData = (Map<String, Object>) adminResponse.getBody().get("data");
                            if (adminData != null) {
                                Object adminOtpSessionId = adminData.get("otpSessionId");
                                if (adminOtpSessionId != null) {
                                    otpSessionId = adminOtpSessionId.toString();
                                    Object adminExpiresAt = adminData.get("expiresAt");
                                    if (adminExpiresAt != null) {
                                        otpSessionExpiresAt = LocalDateTime.parse(adminExpiresAt.toString());
                                    }
                                }
                            }
                            log.info("Password reset OTP sent to admin: {}", email);
                        } else {
                            Object adminMessage = adminResponse.getBody().get("message");
                            String safeMessage = adminMessage != null ? adminMessage.toString().toLowerCase(Locale.ROOT) : "";
                            if (safeMessage.contains("does not exist") || safeMessage.contains("not found") || safeMessage.contains("not registered")) {
                                userFound = false;
                            }
                        }
                    }
                }
            } catch (RestClientResponseException e) {
                log.warn("Admin password reset request failed for email: {} with status {}", email, e.getStatusCode());
                userFound = false;
            } catch (ResourceAccessException e) {
                log.warn("Admin OTP service unreachable for email: {}. Assuming user not found.", email);
                userFound = false;
            } catch (Exception e) {
                log.error("Failed to send password reset OTP to admin: {}", email, e);
                userFound = false;
            }
        }

        if (!userFound) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Email is not registered. Please register.");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Password reset OTP has been sent");
        response.put("timestamp", LocalDateTime.now());

        if (otpSessionId != null) {
            response.put("otpSessionId", otpSessionId);
            response.put("otpType", "password_reset");
            response.put("expiresAt", otpSessionExpiresAt);
            response.put("validForMinutes", 5);
            response.put("cooldownSeconds", 30);
            response.put("sessionStartedAt", LocalDateTime.now());
        }

        return ResponseEntity.ok(response);



    }







    public ResponseEntity<Map<String, Object>> verifyPasswordOtp(VerifyOtpRequest request) {
        String email = request.getEmail();
        String otp = request.getOtp();
        String otpSessionId = request.getOtpSessionId();
        if (otpSessionId == null || otpSessionId.isBlank()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "otpSessionId is required");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }

        // Resolve email from session if not provided
        String resolvedEmail = (email != null && !email.isBlank())
            ? email.trim()
            : otpService.resolveSessionEmail(otpSessionId, "password_reset")
                .orElse(null);

        if (resolvedEmail == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Valid otpSessionId is required when email is not provided");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }

        // Check if user exists in user database
        Optional<User> userOptional = userRepository.findByEmail(resolvedEmail);

        if (userOptional.isPresent()) {
            OtpService.OtpVerifyResult result = otpService.verifySession(
                otpSessionId,
                resolvedEmail,
                otp,
                "password_reset",
                false
            );

            boolean isValid = result.valid();

            if (!isValid) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", result.reason());
                response.put("remainingAttempts", result.remainingAttempts());
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "OTP verified successfully");
            response.put("otpSessionId", otpSessionId);
            response.put("sessionValidatedAt", LocalDateTime.now());
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.ok(response);
        }

        // Not a user-service account; delegate to admin service
        return tryAdminVerifyPasswordOtp(resolvedEmail, otp, otpSessionId);
    }

    private ResponseEntity<Map<String, Object>> tryAdminVerifyPasswordOtp(String email, String otp, String otpSessionId) {
        try {
            Map<String, Object> adminRequest = new HashMap<>();
            adminRequest.put("email", email);
            adminRequest.put("otp", otp);
            adminRequest.put("otpSessionId", otpSessionId);

            String adminUrl = adminServiceUrl + "/api/v1/admin/password/verify-otp";
            ResponseEntity<Map> adminResponse = restTemplate.postForEntity(adminUrl, adminRequest, Map.class);

            if (adminResponse.getStatusCode() == HttpStatus.OK && adminResponse.getBody() != null) {
                return ResponseEntity.ok(adminResponse.getBody());
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Admin OTP verification failed");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            log.warn("Admin service returned HTTP {} for password OTP verification: {}", e.getStatusCode(), email);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getStatusCode() == HttpStatus.NOT_FOUND
                    ? "User not found with email: " + email
                    : "Invalid OTP or session expired");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.status(e.getStatusCode()).body(response);
        } catch (Exception e) {
            log.error("Failed to verify admin password OTP: {}", email, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Authentication service temporarily unavailable");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        }
    }









    public ResponseEntity<Map<String, Object>> changePassword(ChangePasswordRequest request, String email) {



        if (request == null) {



            Map<String, Object> response = new HashMap<>();



            response.put("success", false);



            response.put("message", "Request body is required");



            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.badRequest().body(response);



        }







        String currentPassword = request.getCurrentPassword();



        String newPassword = request.getNewPassword();



        String confirmPassword = request.getConfirmPassword();







        if (currentPassword == null || newPassword == null || confirmPassword == null) {



            Map<String, Object> response = new HashMap<>();



            response.put("success", false);



            response.put("message", "Current password, new password, and confirm password are required");



            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.badRequest().body(response);



        }







        if (!newPassword.equals(confirmPassword)) {



            Map<String, Object> response = new HashMap<>();



            response.put("success", false);



            response.put("message", "New password and confirm password do not match");



            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);



        }







        if (email == null || email.isEmpty()) {



            Map<String, Object> response = new HashMap<>();



            response.put("success", false);



            response.put("message", "Email is required");



            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.badRequest().body(response);



        }







        // Check if user exists in user database



        Optional<User> userOptional = userRepository.findByEmail(email);







        if (userOptional.isPresent()) {



            User user = userOptional.get();



            



            // Verify current password



            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {



                Map<String, Object> response = new HashMap<>();



                response.put("success", false);



                response.put("message", "Current password is incorrect");



                response.put("timestamp", LocalDateTime.now());



                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);



            }







            // Update password



            user.setPassword(passwordEncoder.encode(newPassword));



            userRepository.save(user);



            log.info("Password changed for user: {}", email);



        } else {



            // Try admin service



            try {



                if (adminServiceUrl != null && restTemplate != null) {



                    Map<String, Object> adminRequest = new HashMap<>();



                    adminRequest.put("email", email);



                    adminRequest.put("currentPassword", currentPassword);



                    adminRequest.put("newPassword", newPassword);



                    adminRequest.put("confirmPassword", confirmPassword);



                    String adminUrl = adminServiceUrl + "/api/v1/admins/change-password";



                    ResponseEntity<Map> adminResponse = restTemplate.postForEntity(adminUrl, adminRequest, Map.class);




                    log.info("Password changed for admin: {}", email);



                }



            } catch (Exception e) {



                log.error("Failed to change password for admin: {}", email, e);



                Map<String, Object> response = new HashMap<>();



                response.put("success", false);



                response.put("message", "Failed to change password");



                response.put("timestamp", LocalDateTime.now());



                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);



            }



        }







        Map<String, Object> response = new HashMap<>();



        response.put("success", true);



        response.put("message", "Password changed successfully");



        response.put("timestamp", LocalDateTime.now());







        return ResponseEntity.ok(response);



    }







    public ResponseEntity<Map<String, Object>> resetPassword(ResetPasswordRequest request, String email) {



        if (request == null) {



            Map<String, Object> response = new HashMap<>();



            response.put("success", false);



            response.put("message", "Request body is required");



            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.badRequest().body(response);



        }







        String newPassword = request.getNewPassword();



        String confirmPassword = request.getConfirmPassword();



        String otpSessionId = request.getOtpSessionId();



        String otp = request.getOtp();







        if (newPassword == null || confirmPassword == null) {



            Map<String, Object> response = new HashMap<>();



            response.put("success", false);



            response.put("message", "New password and confirm password are required");



            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.badRequest().body(response);



        }







        if (!newPassword.equals(confirmPassword)) {



            Map<String, Object> response = new HashMap<>();



            response.put("success", false);



            response.put("message", "Passwords do not match");



            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);



        }







        if (email == null || email.isEmpty()) {



            Map<String, Object> response = new HashMap<>();



            response.put("success", false);



            response.put("message", "Email is required");



            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.badRequest().body(response);



        }







        // Check if user exists in user database



        Optional<User> userOptional = userRepository.findByEmail(email);







        if (userOptional.isPresent()) {



            User user = userOptional.get();



            if (otpSessionId == null || otpSessionId.isBlank()) {



                Map<String, Object> response = new HashMap<>();



                response.put("success", false);



                response.put("message", "otpSessionId is required");



                response.put("timestamp", LocalDateTime.now());



                return ResponseEntity.badRequest().body(response);



            }



            if (!otpService.isSessionVerified(otpSessionId, email, "password_reset")) {



                Map<String, Object> response = new HashMap<>();



                response.put("success", false);



                response.put("message", "OTP session not verified or expired");



                response.put("timestamp", LocalDateTime.now());



                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);



            }



            user.setPassword(passwordEncoder.encode(newPassword));



            userRepository.save(user);



            otpService.deleteSessionByTypeAndEmail(otpSessionId, email, "password_reset");



            log.info("Password reset for user: {}", email);



        } else {



            // Try admin service



            try {



                if (adminServiceUrl != null && restTemplate != null) {



                    Map<String, Object> adminRequest = new HashMap<>();



                    adminRequest.put("email", email);



                    adminRequest.put("otp", request.getOtp());

                    adminRequest.put("otpSessionId", otpSessionId);



                    adminRequest.put("newPassword", newPassword);



                    adminRequest.put("confirmPassword", confirmPassword);



                    String adminUrl = adminServiceUrl + "/api/v1/admin/password/reset";



                    ResponseEntity<Map> adminResponse = restTemplate.postForEntity(adminUrl, adminRequest, Map.class);



                    if (adminResponse.getStatusCode() != HttpStatus.OK || adminResponse.getBody() == null) {



                        log.error("Admin password reset failed for email: {}", email);



                        Map<String, Object> response = new HashMap<>();



                        response.put("success", false);



                        response.put("message", "Failed to reset password");



                        response.put("timestamp", LocalDateTime.now());



                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);



                    }



                    log.info("Password reset for admin: {}", email);



                }



            } catch (Exception e) {



                log.error("Failed to reset password for admin: {}", email, e);



                Map<String, Object> response = new HashMap<>();



                response.put("success", false);



                response.put("message", "Failed to reset password");



                response.put("timestamp", LocalDateTime.now());



                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);



            }



        }







        Map<String, Object> response = new HashMap<>();



        response.put("success", true);



        response.put("message", "Password reset successfully");



        response.put("timestamp", LocalDateTime.now());







        return ResponseEntity.ok(response);



    }







    public ResponseEntity<Map<String, Object>> requestLoginOtp(RequestOtpRequest request) {



        if (request == null || request.getEmail() == null || request.getEmail().isEmpty()) {



            Map<String, Object> response = new HashMap<>();



            response.put("success", false);



            response.put("message", "Email is required");



            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.badRequest().body(response);



        }







        String email = request.getEmail().trim();
        if (!email.contains("@") || email.startsWith("@") || email.endsWith("@")) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Please provide a valid email address");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }
        String otpSessionId = null;
        LocalDateTime otpSessionExpiresAt = null;







        // Check if user exists in user database



        Optional<User> userOptional = userRepository.findByEmail(email);







        if (userOptional.isPresent()) {

            long cooldown = otpService.getCooldownSeconds(email, "login");
            if (cooldown > 0) {
                Map<String, Object> cooldownResponse = new HashMap<>();
                cooldownResponse.put("success", false);
                cooldownResponse.put("message", "Please wait before requesting a new OTP");
                cooldownResponse.put("cooldownSeconds", cooldown);
                cooldownResponse.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(cooldownResponse);
            }



            // Generate OTP for login



            String otp = generateOTP();



                OtpService.OtpSession otpSession = otpService.createSession(email, "login", otp, 5, 5);
                otpService.markCooldown(email, "login", 30);
                otpSessionId = otpSession.sessionId();
                otpSessionExpiresAt = otpSession.expiresAt();



            // Send OTP via email
            try {
                emailService.sendLoginOtp(email, otp);
            } catch (Exception e) {

                log.error("Failed to send login OTP email to: {}", email, e);

                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to send OTP email right now. Please try again later."
                );

            }



            log.info("Login OTP sent to user: {}", email);



        } else {



            // Try admin service



            try {



                if (adminServiceUrl != null && !adminServiceUrl.isBlank() && restTemplate != null) {



                    Map<String, Object> adminRequest = new HashMap<>();



                    adminRequest.put("email", email);



                    String adminUrl = adminServiceUrl + "/api/v1/admin/login/otp/request";



                    ResponseEntity<Map> adminResponse = restTemplate.postForEntity(adminUrl, adminRequest, Map.class);

                    if (adminResponse.getBody() != null) {
                        Object successValue = adminResponse.getBody().get("success");
                        boolean adminSuccess = Boolean.parseBoolean(String.valueOf(successValue));
                        if (!adminSuccess) {
                            Object adminMessage = adminResponse.getBody().get("message");
                            log.warn("Admin OTP request returned unsuccessful response for email {}: {}",
                                email,
                                adminMessage != null ? adminMessage : "No message");

                            String safeMessage = adminMessage != null
                                ? adminMessage.toString().toLowerCase(Locale.ROOT)
                                : "";

                            Map<String, Object> notFoundResponse = new HashMap<>();
                            notFoundResponse.put("success", false);
                            notFoundResponse.put("message", "User not found or not registered");
                            notFoundResponse.put("timestamp", LocalDateTime.now());

                            if (safeMessage.contains("does not exist")
                                || safeMessage.contains("not found")
                                || safeMessage.contains("not registered")) {
                                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse);
                            }

                            Map<String, Object> downstreamErrorResponse = new HashMap<>();
                            downstreamErrorResponse.put("success", false);
                            downstreamErrorResponse.put("message", adminMessage != null
                                ? adminMessage.toString()
                                : "Admin OTP service returned an error. Please try again later.");
                            downstreamErrorResponse.put("timestamp", LocalDateTime.now());
                            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(downstreamErrorResponse);
                        }

                        // Extract otpSessionId from admin response
                        Map<String, Object> adminData = (Map<String, Object>) adminResponse.getBody().get("data");
                        if (adminData != null) {
                            Object adminOtpSessionId = adminData.get("otpSessionId");
                            if (adminOtpSessionId != null) {
                                otpSessionId = adminOtpSessionId.toString();
                                Object adminExpiresAt = adminData.get("expiresAt");
                                if (adminExpiresAt != null) {
                                    otpSessionExpiresAt = LocalDateTime.parse(adminExpiresAt.toString());
                                }
                            }
                        }
                    }

                    log.info("Login OTP sent to admin: {}", email);



                } else {
                    throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Admin OTP service is not configured"
                    );
                }



            } catch (RestClientResponseException e) {

                String adminMessage = e.getResponseBodyAsString();

                log.error("Admin OTP request failed for email: {} with status {} and body {}",
                    email, e.getStatusCode(), adminMessage);

                if (e.getStatusCode() == HttpStatus.NOT_FOUND || e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("message", "User not found or not registered");
                    response.put("timestamp", LocalDateTime.now());
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }

                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Admin OTP service returned an error. Please try again later.");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(response);

            } catch (ResourceAccessException e) {

                log.error("Admin OTP service unreachable for email: {}", email, e);

                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Admin service is unavailable right now. Please try again later.");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);

            } catch (ResponseStatusException e) {

                throw e;

            } catch (Exception e) {

                log.error("Failed to send login OTP to admin: {}", email, e);

                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Unable to process OTP request right now. Please try again later.");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);

            }



        }







        // Always return success to prevent email enumeration



        Map<String, Object> response = new HashMap<>();



        response.put("success", true);



        response.put("message", "If the email exists, a login OTP has been sent");



        response.put("timestamp", LocalDateTime.now());

        if (otpSessionId != null) {
            response.put("otpSessionId", otpSessionId);
            response.put("otpType", "login");
            response.put("expiresAt", otpSessionExpiresAt);
            response.put("validForMinutes", 5);
            response.put("cooldownSeconds", 30);
            response.put("sessionStartedAt", LocalDateTime.now());
        }







        return ResponseEntity.ok(response);



    }







    public ResponseEntity<LoginResponse> verifyLoginOtp(VerifyOtpRequest request, HttpServletRequest httpRequest) {



        String email = request.getEmail();



        String otp = request.getOtp();



        String otpSessionId = request.getOtpSessionId();

        if (otpSessionId == null || otpSessionId.isBlank()) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "otpSessionId is required");

        }

        String resolvedEmail = (email != null && !email.isBlank())
            ? email.trim()
            : otpService.resolveSessionEmail(otpSessionId, "login")
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid otpSessionId is required when email is not provided"
                ));







        // Admin accounts don't have a row in user-service's own users table,
        // so local Redis OTP validation only applies to known user accounts.



        Optional<User> userOptional = userRepository.findByEmail(resolvedEmail);







        if (userOptional.isPresent()) {



            OtpService.OtpVerifyResult result = otpService.verifySession(
                    otpSessionId,
                    resolvedEmail,
                    otp,
                    "login",
                    true
            );







            if (!result.valid()) {



                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, result.reason());



            }







            return handleUserLogin(userOptional.get(), null, httpRequest); // Password not needed for OTP login



        }







        // Not a user-service account; delegate OTP validation to admin-service



        return tryAdminOtpLogin(resolvedEmail, otp, otpSessionId, httpRequest);



    }







    private ResponseEntity<LoginResponse> tryAdminOtpLogin(String email, String otp, String otpSessionId, HttpServletRequest httpRequest) {



        try {



            Map<String, Object> adminRequest = new HashMap<>();



            adminRequest.put("email", email);



            adminRequest.put("otp", otp);

            adminRequest.put("otpSessionId", otpSessionId);



            String adminUrl = adminServiceUrl + "/api/v1/admin/login/otp/verify";



            ResponseEntity<Map> adminResponse = restTemplate.postForEntity(adminUrl, adminRequest, Map.class);







            if (adminResponse.getStatusCode() == HttpStatus.OK && adminResponse.getBody() != null) {



                return convertAdminResponseToUnified(adminResponse.getBody(), httpRequest);



            }



        } catch (Exception e) {



            log.error("Admin OTP login failed for email: {}", email, e);



        }







        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid OTP or email");



    }






    public ResponseEntity<Map<String, Object>> resendLoginOtp(ResendOtpRequest request) {
        String otpSessionId = request.getOtpSessionId();

        if (otpSessionId == null || otpSessionId.isBlank()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "otpSessionId is required");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }

        // Resolve email from session using OtpService
        Optional<String> emailOptional = otpService.resolveSessionEmail(otpSessionId, "login");
        if (emailOptional.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Invalid or expired OTP session");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }

        String email = emailOptional.get();

        // Check if user exists in user-service
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            // Handle user OTP resend locally
            User user = userOptional.get();

            // Check existing cooldown
            long cooldown = otpService.getCooldownSeconds(email, "login");
            if (cooldown > 0) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Please wait " + cooldown + " seconds before requesting a new OTP.");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.badRequest().body(response);
            }

            // Generate new OTP
            String newOtp = generateOTP();

            // Send email FIRST
            try {
                emailService.sendLoginOtp(email, newOtp);
            } catch (Exception ex) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Unable to send OTP email right now. Please try again shortly.");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
            }

            // Email succeeded: create new session, delete old session, apply cooldown
            OtpService.OtpSession newOtpSession = otpService.createSession(email, "login", newOtp, 5, 5);
            otpService.deleteSession(otpSessionId);
            otpService.markCooldown(email, "login", 30);

            log.info("Login OTP resent to user: {}", email);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("validForMinutes", 5);
            responseData.put("otpType", "login");
            responseData.put("email", email);
            responseData.put("expiresAt", newOtpSession.expiresAt().toString());
            responseData.put("cooldownSeconds", 30);
            responseData.put("otpSessionId", newOtpSession.sessionId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Login OTP resent successfully to registered email.");
            response.put("data", responseData);
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.ok(response);

        } else {
            // Forward to admin service for admin accounts
            try {
                Map<String, Object> adminRequest = new HashMap<>();
                adminRequest.put("otpSessionId", otpSessionId);

                String adminUrl = adminServiceUrl + "/api/v1/admin/login/otp/resend";
                ResponseEntity<Map> adminResponse = restTemplate.postForEntity(adminUrl, adminRequest, Map.class);

                if (adminResponse.getStatusCode() == HttpStatus.OK && adminResponse.getBody() != null) {
                    return ResponseEntity.ok(adminResponse.getBody());
                } else {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("message", "Failed to resend OTP");
                    response.put("timestamp", LocalDateTime.now());
                    return ResponseEntity.status(adminResponse.getStatusCode()).body(response);
                }
            } catch (Exception e) {
                log.error("Admin OTP resend failed for email: {}", email, e);
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Failed to resend OTP. Please try again.");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        }
    }

    public ResponseEntity<Map<String, Object>> resendPasswordOtp(ResendOtpRequest request) {
        String otpSessionId = request.getOtpSessionId();

        if (otpSessionId == null || otpSessionId.isBlank()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "otpSessionId is required");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }

        // Resolve email from session using OtpService
        Optional<String> emailOptional = otpService.resolveSessionEmail(otpSessionId, "password_reset");
        if (emailOptional.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Invalid or expired OTP session");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }

        String email = emailOptional.get();

        // Check if user exists in user-service
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            // Handle user OTP resend locally
            User user = userOptional.get();

            // Check existing cooldown
            long cooldown = otpService.getCooldownSeconds(email, "password_reset");
            if (cooldown > 0) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Please wait " + cooldown + " seconds before requesting a new OTP.");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.badRequest().body(response);
            }

            // Generate new OTP
            String newOtp = generateOTP();

            // Send email FIRST
            try {
                emailService.sendPasswordResetOtp(email, newOtp);
            } catch (Exception ex) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Unable to send OTP email right now. Please try again shortly.");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
            }

            // Email succeeded: create new session, delete old session, apply cooldown
            OtpService.OtpSession newOtpSession = otpService.createSession(email, "password_reset", newOtp, 5, 5);
            otpService.deleteSession(otpSessionId);
            otpService.markCooldown(email, "password_reset", 30);

            log.info("Password reset OTP resent to user: {}", email);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("validForMinutes", 5);
            responseData.put("otpType", "password_reset");
            responseData.put("email", email);
            responseData.put("expiresAt", newOtpSession.expiresAt().toString());
            responseData.put("cooldownSeconds", 30);
            responseData.put("otpSessionId", newOtpSession.sessionId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Password reset OTP resent successfully to registered email.");
            response.put("data", responseData);
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.ok(response);

        } else {
            // Forward to admin service for admin accounts
            try {
                Map<String, Object> adminRequest = new HashMap<>();
                adminRequest.put("otpSessionId", otpSessionId);

                String adminUrl = adminServiceUrl + "/api/v1/admin/password/otp/resend";
                ResponseEntity<Map> adminResponse = restTemplate.postForEntity(adminUrl, adminRequest, Map.class);

                if (adminResponse.getStatusCode() == HttpStatus.OK && adminResponse.getBody() != null) {
                    return ResponseEntity.ok(adminResponse.getBody());
                } else {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("message", "Failed to resend OTP");
                    response.put("timestamp", LocalDateTime.now());
                    return ResponseEntity.status(adminResponse.getStatusCode()).body(response);
                }
            } catch (Exception e) {
                log.error("Admin password OTP resend failed for email: {}", email, e);
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Failed to resend OTP. Please try again.");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        }
    }

    private String generateOTP() {



        java.security.SecureRandom random = new java.security.SecureRandom();



        return String.format("%06d", random.nextInt(1000000));



    }

    public ResponseEntity<Map<String, Object>> resendOtpCommon(ResendOtpRequest request) {
        String otpSessionId = request.getOtpSessionId();

        if (otpSessionId == null || otpSessionId.isBlank()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "otpSessionId is required");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }

        // Resolve session info (email, otpType, accountType) from Redis
        OtpService.SessionInfo sessionInfo = otpService.resolveSessionInfo(otpSessionId)
                .orElse(null);

        if (sessionInfo == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Invalid or expired OTP session");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }

        String email = sessionInfo.email();
        String otpType = sessionInfo.otpType();
        String accountType = sessionInfo.accountType();

        log.info("Common OTP resend - email: {}, otpType: {}, accountType: {}", email, otpType, accountType);

        // Handle based on account type and OTP type
        if ("USER".equals(accountType)) {
            return handleUserOtpResend(otpSessionId, email, otpType);
        } else if ("ADMIN".equals(accountType)) {
            return handleAdminOtpResend(otpSessionId, email, otpType);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unknown account type");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }
    }

    private ResponseEntity<Map<String, Object>> handleUserOtpResend(String otpSessionId, String email, String otpType) {
        // Check if user exists
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "User not found");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }

        User user = userOptional.get();

        // Validate account status based on OTP type
        if ("registration".equals(otpType)) {
            if (user.getStatus() != User.Status.PENDING_VERIFICATION) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Email is already verified");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
        }

        // Check existing cooldown
        long cooldown = otpService.getCooldownSeconds(email, otpType);
        if (cooldown > 0) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Please wait " + cooldown + " seconds before requesting a new OTP.");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.badRequest().body(response);
        }

        // Generate new OTP
        String newOtp = generateOTP();

        // Send email FIRST
        try {
            if ("login".equalsIgnoreCase(otpType)) {
                emailService.sendLoginOtp(email, newOtp);
            } else if ("password_reset".equalsIgnoreCase(otpType)) {
                emailService.sendPasswordResetOtp(email, newOtp);
            } else {
                emailService.sendOtpEmail(email, newOtp);
            }
        } catch (Exception ex) {
            log.error("Failed to resend OTP email to: {}", email, ex);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unable to send OTP email right now. Please try again shortly.");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        }

        // Email succeeded: create new session, delete old session, apply cooldown
        OtpService.OtpSession newOtpSession = otpService.createSession(email, otpType, newOtp, 5, 5);
        otpService.deleteSession(otpSessionId);
        otpService.markCooldown(email, otpType, 30);

        log.info("{} OTP resent to user: {}", otpType, email);

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("validForMinutes", 5);
        responseData.put("otpType", otpType);
        responseData.put("email", email);
        responseData.put("expiresAt", newOtpSession.expiresAt().toString());
        responseData.put("cooldownSeconds", 30);
        responseData.put("otpSessionId", newOtpSession.sessionId());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", otpType.substring(0, 1).toUpperCase() + otpType.substring(1).replace("_", " ") + " OTP resent successfully to registered email.");
        response.put("data", responseData);
        response.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(response);
    }

    private ResponseEntity<Map<String, Object>> handleAdminOtpResend(String otpSessionId, String email, String otpType) {
        // Forward to admin service
        try {
            Map<String, Object> adminRequest = new HashMap<>();
            adminRequest.put("otpSessionId", otpSessionId);

            String adminEndpoint;
            if ("login".equals(otpType)) {
                adminEndpoint = "/api/v1/admin/login/otp/resend";
            } else if ("password_reset".equals(otpType)) {
                adminEndpoint = "/api/v1/admin/password/otp/resend";
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Unsupported OTP type for admin");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.badRequest().body(response);
            }

            String adminUrl = adminServiceUrl + adminEndpoint;
            ResponseEntity<Map> adminResponse = restTemplate.postForEntity(adminUrl, adminRequest, Map.class);

            if (adminResponse.getStatusCode() == HttpStatus.OK && adminResponse.getBody() != null) {
                return ResponseEntity.ok(adminResponse.getBody());
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Failed to resend OTP");
                response.put("timestamp", LocalDateTime.now());
                return ResponseEntity.status(adminResponse.getStatusCode()).body(response);
            }
        } catch (Exception e) {
            log.error("Admin OTP resend failed for email: {}", email, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to resend OTP. Please try again.");
            response.put("timestamp", LocalDateTime.now());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }














    public ResponseEntity<Map<String, Object>> switchRole(com.user.register.dto.SwitchRoleRequest request, String email) {

        if (request == null || request.getSwitchRole() == null || request.getSwitchRole().isEmpty()) {

            Map<String, Object> response = new HashMap<>();

            response.put("success", false);

            response.put("message", "Role to switch to is required");

            response.put("timestamp", LocalDateTime.now());

            return ResponseEntity.badRequest().body(response);

        }



        String targetRole = request.getSwitchRole();



        // Validate target role

        if (!targetRole.equals("STUDENT") && !targetRole.equals("INSTRUCTOR")) {

            Map<String, Object> response = new HashMap<>();

            response.put("success", false);

            response.put("message", "Invalid role. Valid roles are: STUDENT, INSTRUCTOR");

            response.put("timestamp", LocalDateTime.now());

            return ResponseEntity.badRequest().body(response);

        }



        // Check if user exists in user database

        Optional<User> userOptional = userRepository.findByEmail(email);



        if (userOptional.isPresent()) {

            User user = userOptional.get();



            // Check if user can switch to the target role

            if (targetRole.equals("INSTRUCTOR")) {

                // User can only switch to INSTRUCTOR if they have applied and been approved

                if (user.getAppliedRole() != User.Role.INSTRUCTOR || !Boolean.TRUE.equals(user.getIsInstructorApproved())) {

                    Map<String, Object> response = new HashMap<>();

                    response.put("success", false);

                    response.put("message", "You must apply and be approved as an instructor before switching to this role");

                    response.put("timestamp", LocalDateTime.now());

                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);

                }

            }



            // Update user's role

            user.setRole(User.Role.valueOf(targetRole));

            userRepository.save(user);



            log.info("User {} switched role to {}", email, targetRole);



            Map<String, Object> response = new HashMap<>();

            response.put("success", true);

            response.put("message", "Role switched successfully to " + targetRole);

            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.ok(response);

        } else {

            // Try admin service

            try {

                if (adminServiceUrl != null && restTemplate != null) {

                    Map<String, Object> adminRequest = new HashMap<>();

                    adminRequest.put("email", email);

                    adminRequest.put("switchRole", targetRole);



                    String adminUrl = adminServiceUrl + "/api/v1/admins/switch-role";

                    ResponseEntity<Map> adminResponse = restTemplate.postForEntity(adminUrl, adminRequest, Map.class);



                    if (adminResponse.getStatusCode() == HttpStatus.OK) {

                        log.info("Admin {} switched role to {}", email, targetRole);



                        Map<String, Object> response = new HashMap<>();

                        response.put("success", true);

                        response.put("message", "Role switched successfully to " + targetRole);

                        response.put("timestamp", LocalDateTime.now());



                        return ResponseEntity.ok(response);

                    }

                }

            } catch (Exception e) {

                log.error("Failed to switch role for admin: {}", email, e);

            }



            Map<String, Object> response = new HashMap<>();

            response.put("success", false);

            response.put("message", "User not found");

            response.put("timestamp", LocalDateTime.now());



            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);

        }

    }




    /**
     * Determines if the login originated from a new device.
     * Updates the user's lastDevice for future logins.
     */
    private boolean isNewDevice(com.user.register.entity.User user) {
        String currentDevice = user.getDevice();
        if (currentDevice == null) {
            return false;
        }
        String previousDevice = user.getLastDevice();
        boolean isNew = previousDevice == null || !previousDevice.equals(currentDevice);
        if (isNew) {
            user.setLastDevice(currentDevice);
        }
        return isNew;
    }
}




