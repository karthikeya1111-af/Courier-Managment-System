package com.cms.dto.response;

import com.cms.entity.enums.IssueStatus;
import com.cms.entity.enums.IssueType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssueReportResponse {
    private Long id;
    private String trackingNumber;
    private String deliveryPersonName;
    private IssueType issueType;
    private String description;
    private IssueStatus status;
    private LocalDateTime createdAt;
}
