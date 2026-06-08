package com.hitachi.exam.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "parking_lots")
public class ParkingLot {

    @Id
    @Column(name = "lot_id", length = 50, nullable = false)
    private String lotId;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "occupied_spaces", nullable = false)
    private int occupiedSpaces;

    protected ParkingLot() {
    }

    public ParkingLot(String lotId, String location, int capacity) {
        this.lotId = lotId;
        this.location = location;
        this.capacity = capacity;
        this.occupiedSpaces = 0;
    }

    public String getLotId() {
        return lotId;
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getOccupiedSpaces() {
        return occupiedSpaces;
    }

    public int getAvailableSpaces() {
        return capacity - occupiedSpaces;
    }

    public boolean isFull() {
        return occupiedSpaces >= capacity;
    }

    public void occupySpace() {
        occupiedSpaces++;
    }

    public void releaseSpace() {
        if (occupiedSpaces > 0) {
            occupiedSpaces--;
        }
    }
}
