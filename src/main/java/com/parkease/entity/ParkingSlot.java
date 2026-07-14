package com.parkease.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a parking slot within the facility.
 */
@Entity
@Table(name = "parking_slots", uniqueConstraints = {
        @UniqueConstraint(name = "uk_slots_slot_number", columnNames = "slot_number")
}, indexes = {
        @Index(name = "idx_slots_status", columnList = "status"),
        @Index(name = "idx_slots_slot_type", columnList = "slot_type")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slot_number", nullable = false, unique = true, length = 20)
    private String slotNumber;

    @Column(name = "floor", nullable = false)
    private Integer floor;

    @Column(name = "zone", length = 20)
    private String zone;

    @Enumerated(EnumType.STRING)
    @Column(name = "slot_type", nullable = false, length = 20)
    private SlotType slotType;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "status", nullable = false, length = 20)
    private SlotStatus status = SlotStatus.AVAILABLE;

    @Builder.Default
    @OneToMany(mappedBy = "parkingSlot", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Booking> bookings = new ArrayList<>();
}
