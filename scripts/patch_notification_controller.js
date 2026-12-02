const fs = require('fs');
const filePath = 'notification-service/src/main/java/com/example/notification/controller/NotificationController.java';
let code = fs.readFileSync(filePath, 'utf8');

const target1 = `    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotificationsByUserId(
            @PathVariable String userId) {

        List<NotificationResponse> response =`;

const replacement1 = `    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotificationsByUserId(
            @PathVariable String userId) {
        validateAccessToUserNotifications(userId);

        List<NotificationResponse> response =`;

const target2 = `    @GetMapping("/user/{userId}/combined")
    public ResponseEntity<ApiResponse<CombinedUserNotificationsResponse>> getCombinedUserNotifications(
            @PathVariable String userId) {

        List<NotificationResponse> all =`;

const replacement2 = `    @GetMapping("/user/{userId}/combined")
    public ResponseEntity<ApiResponse<CombinedUserNotificationsResponse>> getCombinedUserNotifications(
            @PathVariable String userId) {
        validateAccessToUserNotifications(userId);

        List<NotificationResponse> all =`;

const validationMethod = `
    private void validateAccessToUserNotifications(String requestedUserId) {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().toUpperCase().contains("ADMIN"));
        if (isAdmin) {
            return;
        }
        String callerId = auth.getPrincipal() != null ? auth.getPrincipal().toString() : "";
        if (!callerId.equalsIgnoreCase(requestedUserId)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN, "Access denied: cannot view another user's notifications");
        }
    }
`;

// Normalize \r\n to \n for matching, then replace
let normalized = code.replace(/\r\n/g, '\n');
if (normalized.includes(target1)) {
    normalized = normalized.replace(target1, replacement1);
    console.log('Replaced target 1');
} else {
    console.log('Target 1 NOT found');
}

if (normalized.includes(target2)) {
    normalized = normalized.replace(target2, replacement2);
    console.log('Replaced target 2');
} else {
    console.log('Target 2 NOT found');
}

// Add validation method before the last closing brace
const lastBraceIdx = normalized.lastIndexOf('}');
if (lastBraceIdx !== -1) {
    normalized = normalized.slice(0, lastBraceIdx) + validationMethod + '\n}\n';
    console.log('Added validation method');
}

fs.writeFileSync(filePath, normalized, 'utf8');
console.log('Done patching NotificationController.java');

