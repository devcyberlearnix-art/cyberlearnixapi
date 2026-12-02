package com.lms.courseservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscussionResponseDto {

    private Long id;
    private Long courseId;
    private Long sectionId;
    private Long lectureId;
    private String userId;
    private String userName;
    private String userAvatar;
    private String userRole;
    private String title;
    private String content;
    private String type; // "qa" or "stream"
    private Boolean isPinned;
    private Boolean isResolved;
    private Boolean isEdited;
    private Integer upvotes;
    private Boolean hasUpvoted;
    private Integer repliesCount;
    private List<DiscussionReplyDto> replies;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

