package com.cms.service;

import com.cms.dto.request.IssueReportRequest;
import com.cms.dto.response.IssueReportResponse;

import java.util.List;

public interface IssueReportService {
    IssueReportResponse reportIssue(String agentUsername, IssueReportRequest request);
    List<IssueReportResponse> getAllIssues();
    IssueReportResponse markResolved(Long issueId);
    IssueReportResponse notifyCustomer(Long issueId);
    IssueReportResponse rejectReport(Long issueId);
}
