package com.lms.courseservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscussionReplyDto {

    private Long id;
    private Long discussionId;
    private String userId;
    private String userName;
    private String userAvatar;
    private String userRole;
    private String content;
    private Boolean isInstructorAnswer;
    private Boolean isEdited;
    private Integer upvotes;
    private Boolean hasUpvoted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

