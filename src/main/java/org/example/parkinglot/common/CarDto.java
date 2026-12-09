package org.example.parkinglot.common;

public class CarDto {
    Long id;
    String LicensePlate;
    String parkingSpot;
    String ownerName;
    Boolean hasPhoto;

    public CarDto(Long id, String LicensePlate,String parkingSpot,String ownerName,Boolean hasPhoto) {

        this.id = id;
        this.LicensePlate = LicensePlate;
        this.parkingSpot = parkingSpot;
        this.ownerName = ownerName;
        this.hasPhoto = hasPhoto;

    }

    public Long getId()
    {
        return id;
    }
    public String getLicensePlate()
    {
        return LicensePlate;
    }

    public String getParkingSpot() {
        return parkingSpot;
    }

    public String getOwnerName() {
        return ownerName;
    }
    public Boolean getHasPhoto() {
        return hasPhoto;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public void setLicensePlate(String LicensePlate) {
        this.LicensePlate = LicensePlate;
    }
    public void setParkingSpot(String parkingSpot) {
        this.parkingSpot = parkingSpot;
    }
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }
    public void setHasPhoto(Boolean hasPhoto) {
        this.hasPhoto = hasPhoto;
    }

}
