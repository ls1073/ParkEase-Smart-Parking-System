package com.parkease.dto.request;

import com.parkease.entity.SlotStatus;
import com.parkease.entity.SlotType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for creating or updating a parking slot.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSlotRequest {

    @NotBlank(message = "Slot number is required")
    @Size(max = 20, message = "Slot number must not exceed 20 characters")
    private String slotNumber;

    @NotNull(message = "Floor is required")
    @Positive(message = "Floor must be a positive number")
    private Integer floor;

    @NotBlank(message = "Zone is required")
    @Size(max = 20, message = "Zone must not exceed 20 characters")
    private String zone;

    @NotNull(message = "Slot type is required")
    private SlotType slotType;

    private SlotStatus status;
}
