package com.tka.jdbc_6.pojo;

import java.util.Scanner;

public abstract class Vehicle {

	private int vehicleId;
	private String brand;
	private String model;
	private int year;
	private double price;
	private String fuelType;

	public Vehicle() {
	}

	public Vehicle(int vehicleId, String brand, String model, int year, double price, String fuelType) {
		this.vehicleId = vehicleId;
		this.brand = brand;
		this.model = model;
		this.year = year;
		this.price = price;
		this.fuelType = fuelType;
	}

	public int getVehicleId() {
		return vehicleId;
	}

	public void setVehicleId(int vehicleId) {
		this.vehicleId = vehicleId;
	}

	public String getBrand() {
		return brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public int getYear() {
		return year;
	}

	public void setYear(int year) {
		this.year = year;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public String getFuelType() {
		return fuelType;
	}

	public void setFuelType(String fuelType) {
		this.fuelType = fuelType;
	}

	public void acceptDetails(Scanner sc) {
		acceptDetails(sc, true);
	}

	// skip id on update
	public void acceptDetails(Scanner sc, boolean askId) {
		if (askId) {
			System.out.print("Enter " + getVehicleType() + " ID: ");
			this.vehicleId = sc.nextInt();
			sc.nextLine();
		}
		System.out.print("Enter Brand: ");
		this.brand = sc.nextLine();
		System.out.print("Enter Model: ");
		this.model = sc.nextLine();
		System.out.print("Enter Year: ");
		this.year = sc.nextInt();
		sc.nextLine();
		System.out.print("Enter Price: ");
		this.price = sc.nextDouble();
		sc.nextLine();
		System.out.print("Enter Fuel Type: ");
		this.fuelType = sc.nextLine();
	}

	public abstract String getVehicleType();

	public abstract void startEngine();

	public abstract double calculateAnnualInsurance();

	// with NCB discount
	public double calculateAnnualInsurance(double noClaimBonusPercent) {
		double base = calculateAnnualInsurance();
		if (noClaimBonusPercent < 0 || noClaimBonusPercent > 50) {
			System.out.println("NCB must be between 0 and 50. Applying 0%.");
			return base;
		}
		return base - (base * (noClaimBonusPercent / 100.0));
	}

	public void displayDetails() {
		System.out.println("Type -: " + getVehicleType());
		System.out.println("ID -: " + vehicleId);
		System.out.println("Brand -: " + brand);
		System.out.println("Model -: " + model);
		System.out.println("Year -: " + year);
		System.out.printf("Price -: Rs. %.2f%n", price);
		System.out.println("Fuel Type -: " + fuelType);
	}

	public void displayDetails(boolean includeInsurance) {
		displayDetails();
		if (includeInsurance) {
			System.out.printf("Annual Insurance -: Rs. %.2f%n", calculateAnnualInsurance());
		}
	}

	@Override
	public String toString() {
		return "Vehicle [vehicleId=" + vehicleId + ", brand=" + brand + ", model=" + model
				+ ", year=" + year + ", price=" + price + ", fuelType=" + fuelType + "]";
	}
}