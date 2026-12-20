package com.tka.jdbc_6.daoimpl;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.InputMismatchException;
import java.util.Properties;
import java.util.Scanner;

import com.tka.jdbc_6.dao.BikeDao;
import com.tka.jdbc_6.dao.CarDao;
import com.tka.jdbc_6.pojo.Bike;
import com.tka.jdbc_6.pojo.Car;
import com.tka.jdbc_6.pojo.Vehicle;

// implements both CarDao and BikeDao
public class DatabaseOperation implements CarDao, BikeDao {

	private String driverClass;
	private String databaseUrl;
	private String databaseName;
	private String databseUsername;
	private String databasePassword;

	private Connection connection;
	private PreparedStatement preparedStatement;
	private ResultSet resultSet;

	private final Scanner sc = new Scanner(System.in);

	private void readDatabseFile() {
		Properties properties = new Properties();
		FileInputStream fileInputStream = null;
		try {
			fileInputStream = new FileInputStream("db_info.properties");
			properties.load(fileInputStream);

			driverClass = properties.getProperty("driverClass");
			System.out.println("driverClass: " + driverClass);

			databaseUrl = properties.getProperty("databaseUrl");
			System.out.println("databaseUrl: " + databaseUrl);

			databaseName = properties.getProperty("databaseName");
			System.out.println("databaseName: " + databaseName);

			databseUsername = properties.getProperty("databseUsername");
			System.out.println("databseUsername: " + databseUsername);

			// don't print password in console
			databasePassword = properties.getProperty("databasePassword");
		} catch (FileNotFoundException e) {
			System.out.println(e);
		} catch (IOException e) {
			System.out.println(e);
		} finally {
			if (fileInputStream != null) {
				try {
					fileInputStream.close();
				} catch (IOException e) {
					System.out.println(e);
				}
			}
		}
	}

	private void closeConnection() {
		try {
			if (resultSet != null) {
				resultSet.close();
				resultSet = null;
			}
			if (preparedStatement != null) {
				preparedStatement.close();
				preparedStatement = null;
			}
			if (connection != null) {
				connection.close();
				connection = null;
			}
		} catch (SQLException e) {
			System.out.println(e);
		} catch (NullPointerException e) {
			System.out.println(e);
		}
	}

	private void openConnection() {
		readDatabseFile();
		if (driverClass == null || databaseUrl == null || databaseName == null) {
			return;
		}
		try {
			Class.forName(driverClass);
			connection = DriverManager.getConnection(
					databaseUrl + databaseName, databseUsername, databasePassword);
		} catch (ClassNotFoundException e) {
			System.out.println(e);
		} catch (SQLException e) {
			System.out.println(e);
		}
	}

	private void bindVehicleFields(PreparedStatement ps, Vehicle vehicle, int startIndex) throws SQLException {
		ps.setString(startIndex, vehicle.getVehicleType());
		ps.setString(startIndex + 1, vehicle.getBrand());
		ps.setString(startIndex + 2, vehicle.getModel());
		ps.setInt(startIndex + 3, vehicle.getYear());
		ps.setDouble(startIndex + 4, vehicle.getPrice());
		ps.setString(startIndex + 5, vehicle.getFuelType());

		if (vehicle instanceof Car) {
			Car car = (Car) vehicle;
			ps.setInt(startIndex + 6, car.getSeatingCapacity());
			ps.setString(startIndex + 7, car.getTransmissionType());
			ps.setBoolean(startIndex + 8, car.isSunroof());
			ps.setNull(startIndex + 9, Types.INTEGER);
			ps.setNull(startIndex + 10, Types.VARCHAR);
			ps.setNull(startIndex + 11, Types.BOOLEAN);
		} else if (vehicle instanceof Bike) {
			Bike bike = (Bike) vehicle;
			ps.setNull(startIndex + 6, Types.INTEGER);
			ps.setNull(startIndex + 7, Types.VARCHAR);
			ps.setNull(startIndex + 8, Types.BOOLEAN);
			ps.setInt(startIndex + 9, bike.getEngineCC());
			ps.setString(startIndex + 10, bike.getBikeCategory());
			ps.setBoolean(startIndex + 11, bike.isAbs());
		} else {
			throw new SQLException("Unsupported vehicle type: " + vehicle.getClass().getSimpleName());
		}
	}

	private Vehicle mapRowToVehicle(ResultSet rs) throws SQLException {
		String type = rs.getString("vehicle_type");

		if ("Car".equalsIgnoreCase(type)) {
			Car car = new Car();
			car.setVehicleId(rs.getInt("vehicle_id"));
			car.setBrand(rs.getString("brand"));
			car.setModel(rs.getString("model"));
			car.setYear(rs.getInt("year"));
			car.setPrice(rs.getDouble("price"));
			car.setFuelType(rs.getString("fuel_type"));
			car.setSeatingCapacity(rs.getInt("seating_capacity"));
			car.setTransmissionType(rs.getString("transmission_type"));
			car.setSunroof(rs.getBoolean("sunroof"));
			return car;
		} else if ("Bike".equalsIgnoreCase(type)) {
			Bike bike = new Bike();
			bike.setVehicleId(rs.getInt("vehicle_id"));
			bike.setBrand(rs.getString("brand"));
			bike.setModel(rs.getString("model"));
			bike.setYear(rs.getInt("year"));
			bike.setPrice(rs.getDouble("price"));
			bike.setFuelType(rs.getString("fuel_type"));
			bike.setEngineCC(rs.getInt("engine_cc"));
			bike.setBikeCategory(rs.getString("bike_category"));
			bike.setAbs(rs.getBoolean("abs"));
			return bike;
		}

		throw new SQLException("Unknown vehicle_type in table: " + type);
	}

	private void insertVehicle(Vehicle vehicle) {
		openConnection();
		try {
			if (connection != null) {
				String query = "INSERT INTO vehicle (vehicle_id, vehicle_type, brand, model, year, price, fuel_type, "
						+ "seating_capacity, transmission_type, sunroof, engine_cc, bike_category, abs) "
						+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
				preparedStatement = connection.prepareStatement(query);
				preparedStatement.setInt(1, vehicle.getVehicleId());
				bindVehicleFields(preparedStatement, vehicle, 2);

				int rows = preparedStatement.executeUpdate();
				if (rows > 0) {
					System.out.println(vehicle.getVehicleType() + " added successfully.");
				} else {
					System.out.println("Failed to add " + vehicle.getVehicleType() + ".");
				}
			}
		} catch (SQLException e) {
			System.out.println(e);
		} finally {
			closeConnection();
		}
	}

	private Vehicle fetchVehicleById(int vehicleId, String type) {
		openConnection();
		try {
			if (connection != null) {
				String query = "SELECT * FROM vehicle WHERE vehicle_id = ? AND vehicle_type = ?";
				preparedStatement = connection.prepareStatement(query);
				preparedStatement.setInt(1, vehicleId);
				preparedStatement.setString(2, type);
				resultSet = preparedStatement.executeQuery();

				if (resultSet.next()) {
					return mapRowToVehicle(resultSet);
				}
			}
		} catch (SQLException e) {
			System.out.println(e);
		} finally {
			closeConnection();
		}
		return null;
	}

	private void showById(String type) {
		System.out.print("Enter " + type + " ID: ");
		int id = sc.nextInt();
		sc.nextLine();

		Vehicle vehicle = fetchVehicleById(id, type);
		if (vehicle != null) {
			vehicle.displayDetails(true);
			System.out.println();
		} else {
			System.out.println("No " + type + " found with ID -: " + id);
		}
	}

	private void showAllByType(String type) {
		openConnection();
		try {
			if (connection != null) {
				String query = "SELECT * FROM vehicle WHERE vehicle_type = ? ORDER BY vehicle_id";
				preparedStatement = connection.prepareStatement(query);
				preparedStatement.setString(1, type);
				resultSet = preparedStatement.executeQuery();

				boolean found = false;
				while (resultSet.next()) {
					found = true;
					Vehicle vehicle = mapRowToVehicle(resultSet);
					vehicle.displayDetails(true);
					System.out.println();
				}

				if (!found) {
					System.out.println("No " + type + " records found.");
				}
			}
		} catch (SQLException e) {
			System.out.println(e);
		} finally {
			closeConnection();
		}
	}

	private void updateByType(String type) {
		System.out.print("Enter " + type + " ID to update: ");
		int id = sc.nextInt();
		sc.nextLine();

		Vehicle existing = fetchVehicleById(id, type);
		if (existing == null) {
			System.out.println("No " + type + " found with ID -: " + id);
			return;
		}

		System.out.println("\nCurrent Details:");
		existing.displayDetails();
		System.out.println("\nEnter New Details:");

		// skip asking id again since we already fetched it
		Vehicle updated = "Car".equals(type) ? new Car() : new Bike();
		updated.setVehicleId(id);
		updated.acceptDetails(sc, false);

		openConnection();
		try {
			if (connection != null) {
				String query = "UPDATE vehicle SET vehicle_type = ?, brand = ?, model = ?, year = ?, price = ?, "
						+ "fuel_type = ?, seating_capacity = ?, transmission_type = ?, sunroof = ?, "
						+ "engine_cc = ?, bike_category = ?, abs = ? WHERE vehicle_id = ? AND vehicle_type = ?";
				preparedStatement = connection.prepareStatement(query);
				bindVehicleFields(preparedStatement, updated, 1);
				preparedStatement.setInt(13, id);
				preparedStatement.setString(14, type);

				int rows = preparedStatement.executeUpdate();
				if (rows > 0) {
					System.out.println(type + " updated successfully.");
				} else {
					System.out.println("Update failed.");
				}
			}
		} catch (SQLException e) {
			System.out.println(e);
		} finally {
			closeConnection();
		}
	}

	private void deleteByType(String type) {
		System.out.print("Enter " + type + " ID to delete: ");
		int id = sc.nextInt();
		sc.nextLine();

		openConnection();
		try {
			if (connection != null) {
				String query = "DELETE FROM vehicle WHERE vehicle_id = ? AND vehicle_type = ?";
				preparedStatement = connection.prepareStatement(query);
				preparedStatement.setInt(1, id);
				preparedStatement.setString(2, type);

				int rows = preparedStatement.executeUpdate();
				if (rows > 0) {
					System.out.println(type + " deleted successfully.");
				} else {
					System.out.println("No " + type + " found with ID -: " + id);
				}
			}
		} catch (SQLException e) {
			System.out.println(e);
		} finally {
			closeConnection();
		}
	}

	private void startAndCheckInsurance(String type) {
		System.out.print("Enter " + type + " ID: ");
		int id = sc.nextInt();
		sc.nextLine();

		Vehicle vehicle = fetchVehicleById(id, type);
		if (vehicle == null) {
			System.out.println("No " + type + " found with ID -: " + id);
			return;
		}

		System.out.print("Enter No-Claim Bonus % (0-50): ");
		double ncbPercent = sc.nextDouble();
		sc.nextLine();

		vehicle.startEngine();
		System.out.printf("Base Annual Insurance -: Rs. %.2f%n", vehicle.calculateAnnualInsurance());
		System.out.printf("Insurance after %.1f%% NCB -: Rs. %.2f%n",
				ncbPercent, vehicle.calculateAnnualInsurance(ncbPercent));
	}

	// main menu to pick car or bike crud
	public void showMenu() {
		int choice = -1;

		do {
			System.out.println("\n===== VEHICLE MANAGEMENT =====");
			System.out.println("1. Car Operations");
			System.out.println("2. Bike Operations");
			System.out.println("0. Exit");
			System.out.print("Enter your choice: ");

			try {
				choice = sc.nextInt();
				sc.nextLine();

				switch (choice) {
				case 1:
					showCarMenu();
					break;
				case 2:
					showBikeMenu();
					break;
				case 0:
					System.out.println("Exiting...");
					break;
				default:
					System.out.println("Invalid choice. Enter 0 to 2.");
				}
			} catch (InputMismatchException e) {
				System.out.println("Invalid input. Enter a valid number.");
				sc.nextLine(); // clear bad input so loop doesn't hang
				choice = -1;
			}
		} while (choice != 0);

		sc.close();
	}

	// --- CarDao methods ---

	@Override
	public void showCarMenu() {
		int choice = -1;

		do {
			System.out.println("\n----- CAR MANAGEMENT -----");
			System.out.println("1. Add Car");
			System.out.println("2. Show Car By ID");
			System.out.println("3. Show All Cars");
			System.out.println("4. Update Car");
			System.out.println("5. Delete Car");
			System.out.println("6. Start Car & Check Insurance");
			System.out.println("0. Back");
			System.out.print("Enter your choice: ");

			try {
				choice = sc.nextInt();
				sc.nextLine();

				switch (choice) {
				case 1:
					addCar();
					break;
				case 2:
					getCarById();
					break;
				case 3:
					getAllCars();
					break;
				case 4:
					updateCar();
					break;
				case 5:
					deleteCar();
					break;
				case 6:
					startAndCalculateCarInsurance();
					break;
				case 0:
					break;
				default:
					System.out.println("Invalid choice. Enter 0 to 6.");
				}
			} catch (InputMismatchException e) {
				System.out.println("Invalid input type. Try again.");
				sc.nextLine();
				choice = -1;
			}
		} while (choice != 0);
	}

	@Override
	public void addCar() {
		Vehicle car = new Car();
		car.acceptDetails(sc);
		insertVehicle(car);
	}

	@Override
	public void getCarById() {
		showById("Car");
	}

	@Override
	public void getAllCars() {
		showAllByType("Car");
	}

	@Override
	public void updateCar() {
		updateByType("Car");
	}

	@Override
	public void deleteCar() {
		deleteByType("Car");
	}

	@Override
	public void startAndCalculateCarInsurance() {
		startAndCheckInsurance("Car");
	}

	// --- BikeDao methods ---

	@Override
	public void showBikeMenu() {
		int choice = -1;

		do {
			System.out.println("\n----- BIKE MANAGEMENT -----");
			System.out.println("1. Add Bike");
			System.out.println("2. Show Bike By ID");
			System.out.println("3. Show All Bikes");
			System.out.println("4. Update Bike");
			System.out.println("5. Delete Bike");
			System.out.println("6. Start Bike & Check Insurance");
			System.out.println("0. Back");
			System.out.print("Enter your choice: ");

			try {
				choice = sc.nextInt();
				sc.nextLine();

				switch (choice) {
				case 1:
					addBike();
					break;
				case 2:
					getBikeById();
					break;
				case 3:
					getAllBikes();
					break;
				case 4:
					updateBike();
					break;
				case 5:
					deleteBike();
					break;
				case 6:
					startAndCalculateBikeInsurance();
					break;
				case 0:
					break;
				default:
					System.out.println("Invalid choice. Enter 0 to 6.");
				}
			} catch (InputMismatchException e) {
				System.out.println("Invalid input type. Try again.");
				sc.nextLine();
				choice = -1;
			}
		} while (choice != 0);
	}

	@Override
	public void addBike() {
		Vehicle bike = new Bike();
		bike.acceptDetails(sc);
		insertVehicle(bike);
	}

	@Override
	public void getBikeById() {
		showById("Bike");
	}

	@Override
	public void getAllBikes() {
		showAllByType("Bike");
	}

	@Override
	public void updateBike() {
		updateByType("Bike");
	}

	@Override
	public void deleteBike() {
		deleteByType("Bike");
	}

	@Override
	public void startAndCalculateBikeInsurance() {
		startAndCheckInsurance("Bike");
	}
}