package com.cms.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignAgentRequest {
    @NotNull(message = "Agent ID is required")
    private Long agentId;

    // Optional: when set, this becomes the "Two Delivery Persons" workflow -
    // pickupAgentId picks up from the sender, agentId (final) delivers to the receiver.
    // When left null, agentId alone is responsible for both pickup and final delivery.
    private Long pickupAgentId;
}
