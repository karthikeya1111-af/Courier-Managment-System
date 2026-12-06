package com.cms.dto.request;

import com.cms.entity.enums.IssueType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IssueReportRequest {

    @NotNull(message = "Courier is required")
    private Long courierId;

    @NotNull(message = "Issue type is required")
    private IssueType issueType;

    @NotBlank(message = "Description is required")
    private String description;
}
