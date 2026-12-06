package com.cms.dto.response;

import com.cms.entity.enums.CourierStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingHistoryResponse {
    private CourierStatus status;
    private String location;
    private String remarks;
    private String updatedBy;
    private LocalDateTime createdAt;
}
