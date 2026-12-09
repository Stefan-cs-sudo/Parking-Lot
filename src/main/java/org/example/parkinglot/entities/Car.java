package org.example.parkinglot.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "cars")
public class Car {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotBlank(message = "License plate is required")
    @Pattern(
            regexp = "^[A-Z]{1,2}[ -]?[0-9]{2,3}[ -]?[A-Z]{3}$",
            message = "License plate must follow format like BV-12-ABC"
    )
    @Column(name = "license_plate", unique = true, nullable = false, length = 100)
    private String licensePlate;

    @NotBlank(message = "Parking spot is required")
    @Pattern(
            regexp = "^(Spot )?([A-Z]?[0-9]{1,3}|[0-9]{1,3}[A-Z])$",
            message = "Parking spot must be a code: 1, A1, 1A, or Spot 1"
    )
    @Column(name = "parking_spot", unique = true, nullable = false, length = 20)
    private String parkingSpot;

    @NotNull(message = "Owner is required")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;



    @OneToOne(mappedBy = "car", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private CarPhoto photo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getParkingSpot() {
        return parkingSpot;
    }

    public void setParkingSpot(String parkingSpot) {
        this.parkingSpot = parkingSpot;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public CarPhoto getPhoto() {
        return photo;
    }

    public void setPhoto(CarPhoto photo) {
        this.photo = photo;
    }



}