package com.cms.dto.request;

import lombok.Data;

@Data
public class UpdateAgentProfileRequest {
    private String fullName;
    private String phone;
    private String vehicleNumber;
    private String serviceArea;
}
