package com.parkease.dto.response;

import com.parkease.entity.SlotStatus;
import com.parkease.entity.SlotType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response payload representing a parking slot.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSlotResponse {

    private Long id;
    private String slotNumber;
    private Integer floor;
    private String zone;
    private SlotType slotType;
    private SlotStatus status;
}
