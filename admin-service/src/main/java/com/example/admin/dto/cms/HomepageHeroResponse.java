package com.example.admin.dto.cms;

import com.example.admin.entity.cms.HomepageHero;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HomepageHeroResponse {

    private UUID id;
    private String campaignName;
    private String badgeText;
    private String secondaryBadgeText;
    private String verificationLabel;
    private String heading;
    private String headingEmphasis;
    private String description;

    private String primaryCtaText;
    private String primaryCtaUrl;
    private Boolean primaryCtaVisible;

    private String secondaryCtaText;
    private String secondaryCtaUrl;
    private Boolean secondaryCtaVisible;

    private CtaDto primaryCta;
    private CtaDto secondaryCta;

    private String desktopImageUrl;
    private String mobileImageUrl;
    private String backgroundImageUrl;

    private String searchPlaceholder;
    private Boolean searchVisible;
    private String textAlignment;
    private String stylingJson;

    private String status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer displayPriority;

    private Boolean isDeleted;
    private LocalDateTime deletedAt;
    private String deletedBy;

    private Integer version;
    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
    private String publishedBy;
    private LocalDateTime publishedAt;

    private Boolean sectionVisible;
    private Map<String, Object> badge;

    public static HomepageHeroResponse fromEntity(HomepageHero hero) {
        if (hero == null) return null;

        CtaDto pCta = CtaDto.builder()
                .label(hero.getPrimaryCtaText() != null ? hero.getPrimaryCtaText() : "Explore Courses")
                .destination(hero.getPrimaryCtaUrl() != null ? hero.getPrimaryCtaUrl() : "/courses")
                .visible(Boolean.TRUE.equals(hero.getPrimaryCtaVisible()))
                .build();

        CtaDto sCta = CtaDto.builder()
                .label(hero.getSecondaryCtaText() != null ? hero.getSecondaryCtaText() : "Platform Topology")
                .destination(hero.getSecondaryCtaUrl() != null ? hero.getSecondaryCtaUrl() : "/admin")
                .visible(Boolean.TRUE.equals(hero.getSecondaryCtaVisible()))
                .build();

        return HomepageHeroResponse.builder()
                .id(hero.getId())
                .campaignName(hero.getCampaignName())
                .badgeText(hero.getBadgeText())
                .secondaryBadgeText(hero.getSecondaryBadgeText())
                .verificationLabel(hero.getSecondaryBadgeText() != null ? hero.getSecondaryBadgeText() : "Verified Production Track")
                .heading(hero.getHeading())
                .headingEmphasis(hero.getHeadingEmphasis() != null ? hero.getHeadingEmphasis() : "On Real Architecture.")
                .description(hero.getDescription())
                .primaryCtaText(hero.getPrimaryCtaText())
                .primaryCtaUrl(hero.getPrimaryCtaUrl())
                .primaryCtaVisible(hero.getPrimaryCtaVisible())
                .secondaryCtaText(hero.getSecondaryCtaText())
                .secondaryCtaUrl(hero.getSecondaryCtaUrl())
                .secondaryCtaVisible(hero.getSecondaryCtaVisible())
                .primaryCta(pCta)
                .secondaryCta(sCta)
                .desktopImageUrl(hero.getDesktopImageUrl())
                .backgroundImageUrl(hero.getDesktopImageUrl())
                .mobileImageUrl(hero.getMobileImageUrl())
                .searchPlaceholder(hero.getSearchPlaceholder() != null ? hero.getSearchPlaceholder() : "Search verified topics, microservices, or architectures...")
                .searchVisible(hero.getSearchVisible())
                .textAlignment(hero.getTextAlignment() != null ? hero.getTextAlignment() : "center")
                .stylingJson(hero.getStylingJson())
                .status(hero.getStatus())
                .startDate(hero.getStartDate())
                .endDate(hero.getEndDate())
                .displayPriority(hero.getDisplayPriority())
                .isDeleted(hero.getIsDeleted())
                .deletedAt(hero.getDeletedAt())
                .deletedBy(hero.getDeletedBy())
                .version(hero.getVersion())
                .createdBy(hero.getCreatedBy())
                .createdAt(hero.getCreatedAt())
                .updatedBy(hero.getUpdatedBy())
                .updatedAt(hero.getUpdatedAt())
                .publishedBy(hero.getPublishedBy())
                .publishedAt(hero.getPublishedAt())
                .sectionVisible(!"ARCHIVED".equalsIgnoreCase(hero.getStatus()) && !Boolean.TRUE.equals(hero.getIsDeleted()))
                .badge(Map.of("text", hero.getBadgeText() != null ? hero.getBadgeText() : "", "isVisible", true))
                .build();
    }
}

