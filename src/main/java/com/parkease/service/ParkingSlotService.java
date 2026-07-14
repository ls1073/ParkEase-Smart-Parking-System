package com.parkease.service;

import com.parkease.dto.request.ParkingSlotRequest;
import com.parkease.dto.response.ParkingSlotResponse;

import java.util.List;

/**
 * Handles CRUD operations and queries for parking slots.
 */
public interface ParkingSlotService {

    ParkingSlotResponse createSlot(ParkingSlotRequest request);

    ParkingSlotResponse updateSlot(Long slotId, ParkingSlotRequest request);

    void deleteSlot(Long slotId);

    List<ParkingSlotResponse> getAllSlots();

    List<ParkingSlotResponse> getAvailableSlots();

    ParkingSlotResponse getSlotById(Long slotId);
}
