package com.demo.bookingservice.dto;

public class BookingRequestDto {

    private Long bookingId;

    private String pickupAddress;
    private double pickupLatitude;
    private double pickupLongitude;

    private String dropAddress;
    private double dropLatitude;
    private double dropLongitude;

    private double tripDistance;
    private int estimatedTime;
    private double fare;
    private String vehicleType;

    public BookingRequestDto() {
        super();
    }

    public BookingRequestDto(Long bookingId, String pickupAddress, double pickupLatitude,
            double pickupLongitude, String dropAddress, double dropLatitude,
            double dropLongitude, double tripDistance, int estimatedTime,
            double fare, String vehicleType) {
        super();
        this.bookingId = bookingId;
        this.pickupAddress = pickupAddress;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.dropAddress = dropAddress;
        this.dropLatitude = dropLatitude;
        this.dropLongitude = dropLongitude;
        this.tripDistance = tripDistance;
        this.estimatedTime = estimatedTime;
        this.fare = fare;
        this.vehicleType = vehicleType;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public double getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(double pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public double getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(double pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }

    public String getDropAddress() {
        return dropAddress;
    }

    public void setDropAddress(String dropAddress) {
        this.dropAddress = dropAddress;
    }

    public double getDropLatitude() {
        return dropLatitude;
    }

    public void setDropLatitude(double dropLatitude) {
        this.dropLatitude = dropLatitude;
    }

    public double getDropLongitude() {
        return dropLongitude;
    }

    public void setDropLongitude(double dropLongitude) {
        this.dropLongitude = dropLongitude;
    }

    public double getTripDistance() {
        return tripDistance;
    }

    public void setTripDistance(double tripDistance) {
        this.tripDistance = tripDistance;
    }

    public int getEstimatedTime() {
        return estimatedTime;
    }

    public void setEstimatedTime(int estimatedTime) {
        this.estimatedTime = estimatedTime;
    }

    public double getFare() {
        return fare;
    }

    public void setFare(double fare) {
        this.fare = fare;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }
}