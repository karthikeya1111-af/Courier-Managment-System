package com.cms.dto.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String fullName;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String pincode;
}
