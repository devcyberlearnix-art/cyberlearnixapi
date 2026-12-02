package com.lms.courseservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpvoteToggleResponse {

    private Boolean upvoted;
    private Integer upvotesCount;
    private String targetType;
    private Long targetId;
}

