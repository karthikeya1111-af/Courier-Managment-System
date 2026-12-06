package com.cms.dto.request;

import com.cms.entity.enums.CourierStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusRequest {

    @NotNull(message = "Status is required")
    private CourierStatus status;

    private String location;

    private String remarks;
}
