package com.lms.courseservice.dto;

import com.lms.courseservice.entity.Banner.BannerStatus;
import com.lms.courseservice.entity.Banner.BannerTargetType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BannerUpdateRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotBlank(message = "Image URL is required")
    @Pattern(regexp = "^((https?|ftp)://|/)[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]",
             message = "Image URL must be a valid URL")
    private String imageUrl;

    @Pattern(regexp = "^((https?|ftp)://|/)[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]",
             message = "Mobile image URL must be a valid URL")
    private String mobileImageUrl;

    @Size(max = 200, message = "Alt text must not exceed 200 characters")
    private String altText;

    @NotBlank(message = "CTA text is required")
    @Size(max = 100, message = "CTA text must not exceed 100 characters")
    private String ctaText;

    @NotBlank(message = "CTA URL is required")
    @Size(max = 500, message = "CTA URL must not exceed 500 characters")
    private String ctaUrl;

    private Long courseId;

    @NotNull(message = "Display order is required")
    @Min(value = 1, message = "Display order must be at least 1")
    private Integer displayOrder;

    @NotNull(message = "Status is required")
    private BannerStatus status;

    private BannerTargetType targetType;

    private Instant startDate;

    private Instant endDate;

    @Pattern(regexp = "^(?i)(NONE|SOLID|GRADIENT)$", message = "Overlay type must be NONE, SOLID, or GRADIENT")
    private String overlayType;

    @Pattern(regexp = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3}|[A-Fa-f0-9]{8})$", message = "Overlay color must be a valid hex color code")
    private String overlayColor;

    @Min(value = 0, message = "Overlay opacity must be between 0 and 90")
    @Max(value = 90, message = "Overlay opacity must be between 0 and 90")
    private Integer overlayOpacity;

    @Pattern(regexp = "^(?i)(LEFT_TO_RIGHT|RIGHT_TO_LEFT|TOP_TO_BOTTOM|BOTTOM_TO_TOP)$", message = "Gradient direction must be LEFT_TO_RIGHT, RIGHT_TO_LEFT, TOP_TO_BOTTOM, or BOTTOM_TO_TOP")
    private String gradientDirection;

    @Pattern(regexp = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3}|[A-Fa-f0-9]{8})$", message = "Heading color must be a valid hex color code")
    private String headingColor;

    @Pattern(regexp = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3}|[A-Fa-f0-9]{8})$", message = "Description color must be a valid hex color code")
    private String descriptionColor;

    private Boolean textShadowEnabled;

    @Pattern(regexp = "^(?i)(LEFT|CENTER|RIGHT)$", message = "Content alignment must be LEFT, CENTER, or RIGHT")
    private String contentAlignment;

    @Pattern(regexp = "^(?i)(TOP|CENTER|BOTTOM)$", message = "Vertical alignment must be TOP, CENTER, or BOTTOM")
    private String verticalAlignment;
}
