package com.tka.jdbc_6.pojo;

import java.util.Scanner;

public class Bike extends Vehicle {

	private int engineCC;
	private String bikeCategory;
	private boolean abs;

	public Bike() {
		super();
	}

	public Bike(int vehicleId, String brand, String model, int year, double price,
			String fuelType, int engineCC, String bikeCategory, boolean abs) {
		super(vehicleId, brand, model, year, price, fuelType);
		this.engineCC = engineCC;
		this.bikeCategory = bikeCategory;
		this.abs = abs;
	}

	public int getEngineCC() {
		return engineCC;
	}

	public void setEngineCC(int engineCC) {
		this.engineCC = engineCC;
	}

	public String getBikeCategory() {
		return bikeCategory;
	}

	public void setBikeCategory(String bikeCategory) {
		this.bikeCategory = bikeCategory;
	}

	public boolean isAbs() {
		return abs;
	}

	public void setAbs(boolean abs) {
		this.abs = abs;
	}

	@Override
	public void acceptDetails(Scanner sc, boolean askId) {
		super.acceptDetails(sc, askId);
		System.out.print("Enter Engine CC (0 for Electric): ");
		this.engineCC = sc.nextInt();
		sc.nextLine();
		System.out.print("Enter Category (Commuter/Cruiser/Sports/Electric): ");
		this.bikeCategory = sc.nextLine();
		System.out.print("Has ABS? (true/false): ");
		this.abs = sc.nextBoolean();
		sc.nextLine();
	}

	@Override
	public String getVehicleType() {
		return "Bike";
	}

	@Override
	public void startEngine() {
		String startMethod = "Electric".equalsIgnoreCase(getFuelType())
				? "silent motor switch" : "self/kick start";
		System.out.println("Bike [" + getBrand() + " " + getModel()
				+ "] started via " + startMethod + " (" + bikeCategory + ").");
	}

	@Override
	public double calculateAnnualInsurance() {
		double rate;
		if ("Electric".equalsIgnoreCase(getFuelType())) {
			rate = 0.02;
		} else {
			rate = (engineCC >= 300) ? 0.04 : 0.025;
		}
		if (abs) {
			rate -= 0.003; // discount for abs
		}
		return getPrice() * rate;
	}

	@Override
	public void displayDetails() {
		super.displayDetails();
		System.out.println("Engine -: " + (engineCC == 0 ? "Electric Motor" : engineCC + " cc"));
		System.out.println("Category -: " + bikeCategory);
		System.out.println("ABS -: " + (abs ? "Yes" : "No"));
	}

	@Override
	public String toString() {
		return "Bike [vehicleId=" + getVehicleId() + ", brand=" + getBrand() + ", model=" + getModel()
				+ ", year=" + getYear() + ", price=" + getPrice() + ", fuelType=" + getFuelType()
				+ ", engineCC=" + engineCC + ", bikeCategory=" + bikeCategory + ", abs=" + abs + "]";
	}
}