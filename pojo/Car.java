package com.tka.jdbc_6.pojo;

import java.util.Scanner;

public class Car extends Vehicle {

	private int seatingCapacity;
	private String transmissionType;
	private boolean sunroof;

	public Car() {
		super();
	}

	public Car(int vehicleId, String brand, String model, int year, double price,
			String fuelType, int seatingCapacity, String transmissionType, boolean sunroof) {
		super(vehicleId, brand, model, year, price, fuelType);
		this.seatingCapacity = seatingCapacity;
		this.transmissionType = transmissionType;
		this.sunroof = sunroof;
	}

	public int getSeatingCapacity() {
		return seatingCapacity;
	}

	public void setSeatingCapacity(int seatingCapacity) {
		this.seatingCapacity = seatingCapacity;
	}

	public String getTransmissionType() {
		return transmissionType;
	}

	public void setTransmissionType(String transmissionType) {
		this.transmissionType = transmissionType;
	}

	public boolean isSunroof() {
		return sunroof;
	}

	public void setSunroof(boolean sunroof) {
		this.sunroof = sunroof;
	}

	@Override
	public void acceptDetails(Scanner sc, boolean askId) {
		super.acceptDetails(sc, askId);
		System.out.print("Enter Seating Capacity: ");
		this.seatingCapacity = sc.nextInt();
		sc.nextLine();
		System.out.print("Enter Transmission (Manual/Automatic): ");
		this.transmissionType = sc.nextLine();
		System.out.print("Has Sunroof? (true/false): ");
		this.sunroof = sc.nextBoolean();
		sc.nextLine();
	}

	@Override
	public String getVehicleType() {
		return "Car";
	}

	@Override
	public void startEngine() {
		System.out.println("Car [" + getBrand() + " " + getModel()
				+ "] started via push-button (" + transmissionType + ").");
	}

	@Override
	public double calculateAnnualInsurance() {
		double rate = "Electric".equalsIgnoreCase(getFuelType()) ? 0.025 : 0.035;
		if (sunroof) {
			rate += 0.003; // extra for sunroof
		}
		return getPrice() * rate;
	}

	@Override
	public void displayDetails() {
		super.displayDetails();
		System.out.println("Seats -: " + seatingCapacity);
		System.out.println("Transmission -: " + transmissionType);
		System.out.println("Sunroof -: " + (sunroof ? "Yes" : "No"));
	}

	@Override
	public String toString() {
		return "Car [vehicleId=" + getVehicleId() + ", brand=" + getBrand() + ", model=" + getModel()
				+ ", year=" + getYear() + ", price=" + getPrice() + ", fuelType=" + getFuelType()
				+ ", seatingCapacity=" + seatingCapacity + ", transmissionType=" + transmissionType
				+ ", sunroof=" + sunroof + "]";
	}
}