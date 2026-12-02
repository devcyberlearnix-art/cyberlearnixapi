package com.example.admin.dto.cms;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class HomepageHeroRequest {

    @NotBlank(message = "Internal campaign name is required")
    @Size(max = 150, message = "Campaign name cannot exceed 150 characters")
    private String campaignName;

    @Size(max = 100, message = "Badge text cannot exceed 100 characters")
    private String badgeText;

    @Size(max = 100, message = "Secondary badge text cannot exceed 100 characters")
    private String secondaryBadgeText;

    @NotBlank(message = "Main heading is required")
    @Size(max = 250, message = "Heading cannot exceed 250 characters")
    private String heading;

    @Size(max = 150, message = "Heading emphasis cannot exceed 150 characters")
    private String headingEmphasis;

    private String description;

    @Size(max = 100, message = "Primary CTA text cannot exceed 100 characters")
    private String primaryCtaText;

    @Size(max = 500, message = "Primary CTA URL cannot exceed 500 characters")
    private String primaryCtaUrl;

    @Builder.Default
    private Boolean primaryCtaVisible = true;

    @Size(max = 100, message = "Secondary CTA text cannot exceed 100 characters")
    private String secondaryCtaText;

    @Size(max = 500, message = "Secondary CTA URL cannot exceed 500 characters")
    private String secondaryCtaUrl;

    @Builder.Default
    private Boolean secondaryCtaVisible = true;

    private String desktopImageUrl;
    private String mobileImageUrl;

    @Size(max = 200, message = "Search placeholder cannot exceed 200 characters")
    private String searchPlaceholder;

    @Builder.Default
    private Boolean searchVisible = true;

    @Builder.Default
    private String textAlignment = "center";

    private String stylingJson;

    @Builder.Default
    private String status = "DRAFT";

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    @Builder.Default
    private Integer displayPriority = 0;
}

