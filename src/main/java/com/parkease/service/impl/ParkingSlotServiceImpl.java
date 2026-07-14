package com.parkease.service.impl;

import com.parkease.dto.request.ParkingSlotRequest;
import com.parkease.dto.response.ParkingSlotResponse;
import com.parkease.entity.ParkingSlot;
import com.parkease.entity.SlotStatus;
import com.parkease.exception.ParkingSlotNotFoundException;
import com.parkease.exception.SlotAlreadyExistsException;
import com.parkease.exception.SlotUnavailableException;
import com.parkease.repository.ParkingSlotRepository;
import com.parkease.service.ParkingSlotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link ParkingSlotService} handling parking slot CRUD operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ParkingSlotServiceImpl implements ParkingSlotService {

    private final ParkingSlotRepository parkingSlotRepository;

    @Override
    @Transactional
    public ParkingSlotResponse createSlot(ParkingSlotRequest request) {
        if (parkingSlotRepository.existsBySlotNumber(request.getSlotNumber())) {
            throw new SlotAlreadyExistsException(
                    "A slot with number " + request.getSlotNumber() + " already exists");
        }

        ParkingSlot slot = ParkingSlot.builder()
                .slotNumber(request.getSlotNumber())
                .floor(request.getFloor())
                .zone(request.getZone())
                .slotType(request.getSlotType())
                .status(request.getStatus() != null ? request.getStatus() : SlotStatus.AVAILABLE)
                .build();

        ParkingSlot savedSlot = parkingSlotRepository.save(slot);
        log.info("Parking slot created: {}", savedSlot.getSlotNumber());
        return mapToSlotResponse(savedSlot);
    }

    @Override
    @Transactional
    public ParkingSlotResponse updateSlot(Long slotId, ParkingSlotRequest request) {
        ParkingSlot slot = findSlotById(slotId);

        if (!slot.getSlotNumber().equals(request.getSlotNumber())
                && parkingSlotRepository.existsBySlotNumber(request.getSlotNumber())) {
            throw new SlotAlreadyExistsException(
                    "A slot with number " + request.getSlotNumber() + " already exists");
        }

        slot.setSlotNumber(request.getSlotNumber());
        slot.setFloor(request.getFloor());
        slot.setZone(request.getZone());
        slot.setSlotType(request.getSlotType());
        if (request.getStatus() != null) {
            slot.setStatus(request.getStatus());
        }

        ParkingSlot updatedSlot = parkingSlotRepository.save(slot);
        log.info("Parking slot updated, id: {}", slotId);
        return mapToSlotResponse(updatedSlot);
    }

    @Override
    @Transactional
    public void deleteSlot(Long slotId) {
        ParkingSlot slot = findSlotById(slotId);

        if (slot.getStatus() == SlotStatus.BOOKED || slot.getStatus() == SlotStatus.OCCUPIED) {
            throw new SlotUnavailableException("Cannot delete a slot that is currently booked or occupied");
        }

        parkingSlotRepository.delete(slot);
        log.info("Parking slot deleted, id: {}", slotId);
    }

    @Override
    public List<ParkingSlotResponse> getAllSlots() {
        return parkingSlotRepository.findAll().stream()
                .map(this::mapToSlotResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ParkingSlotResponse> getAvailableSlots() {
        return parkingSlotRepository.findAvailableSlots().stream()
                .map(this::mapToSlotResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ParkingSlotResponse getSlotById(Long slotId) {
        return mapToSlotResponse(findSlotById(slotId));
    }

    private ParkingSlot findSlotById(Long slotId) {
        return parkingSlotRepository.findById(slotId)
                .orElseThrow(() -> new ParkingSlotNotFoundException("Parking slot not found with id: " + slotId));
    }

    private ParkingSlotResponse mapToSlotResponse(ParkingSlot slot) {
        return ParkingSlotResponse.builder()
                .id(slot.getId())
                .slotNumber(slot.getSlotNumber())
                .floor(slot.getFloor())
                .zone(slot.getZone())
                .slotType(slot.getSlotType())
                .status(slot.getStatus())
                .build();
    }
}
