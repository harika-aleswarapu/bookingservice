package com.demo.bookingservice.dto;

public class RiderRequestDto {
	private long bookingId;
	private String pickupAddress;
	private double pickupLatitude;
	private double pickupLongitude;
	private double tripdistance;
	private long estimateTime;
	private double fare;
	private String vehicleType;
	public RiderRequestDto(long bookingId, String pickupAddress, double pickupLatitude, double pickupLongitude,
			double tripdistance, long estimateTime, double fare, String vehicleType) {
		super();
		this.bookingId = bookingId;
		this.pickupAddress = pickupAddress;
		this.pickupLatitude = pickupLatitude;
		this.pickupLongitude = pickupLongitude;
		this.tripdistance = tripdistance;
		this.estimateTime = estimateTime;
		this.fare = fare;
		this.vehicleType = vehicleType;
	}
	public RiderRequestDto() {
		super();
	}
	public long getBookingId() {
		return bookingId;
	}
	public void setBookingId(long bookingId) {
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
	public double getTripdistance() {
		return tripdistance;
	}
	public void setTripdistance(double tripdistance) {
		this.tripdistance = tripdistance;
	}
	public long getEstimateTime() {
		return estimateTime;
	}
	public void setEstimateTime(long estimateTime) {
		this.estimateTime = estimateTime;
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
