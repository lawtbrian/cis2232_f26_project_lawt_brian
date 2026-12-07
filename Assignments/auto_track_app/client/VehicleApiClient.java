/*
 * Project: Auto Track - Vehicle Cost & Maintenance Manager
 * Course: CIS-2232
 * Sprint: 4 - Web Service API
 * File: VehicleApiClient.java
 * Author: Brian Lawt
 * Date: December 3, 2026
 *
 * Purpose:
 * Standalone console client that communicates with
 * the Auto Track REST API using Java HttpClient.
 * Supports retrieving, adding, updating and deleting vehicles.
 */

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.io.IOException;
import java.util.Scanner;

public class VehicleApiClient {

    private static final String BASE_URL =
            "http://localhost:8080/auto-track/api/VehicleService/v1/vehicles";

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            boolean running = true;

            while (running) {

                displayMenu();

                String choice = scanner.nextLine().trim();

                try {

                    switch (choice) {

                        case "1":
                            sendRequest("GET", BASE_URL, null);
                            break;

                        case "2":
                            int getId = readId(scanner);

                            sendRequest("GET",
                                    BASE_URL + "/" + getId, null);
                            break;

                        case "3":
                            String newVehicle = readJson(scanner);

                            sendRequest("POST",
                                    BASE_URL, newVehicle);
                            break;

                        case "4":
                            int updateId = readId(scanner);
                            String updatedVehicle = readJson(scanner);

                            sendRequest("PUT",
                                    BASE_URL + "/" + updateId,
                                    updatedVehicle);
                            break;

                        case "5":
                            int deleteId = readId(scanner);

                            System.out.print("Confirm deletion (y/n): ");

                            if (scanner.nextLine().equalsIgnoreCase("y")) {

                                sendRequest("DELETE",
                                        BASE_URL + "/" + deleteId, null);

                            } else {
                                System.out.println("Deletion cancelled.");
                            }

                            break;

                        case "0":
                            running = false;
                            System.out.println("Exiting Auto Track Client.");
                            break;

                        default:
                            System.out.println("Invalid menu option.");
                    }

                } catch (IllegalArgumentException e) {

                    System.out.println("Invalid input: " + e.getMessage());

                } catch (IOException e) {

                    System.out.println("Connection error: " + e.getMessage());
                    System.out.println("Ensure Auto Track is running.");

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();
                    System.out.println("Request interrupted.");
                    running = false;
                }
            }
        }
    }

    /**
     * Displays available REST API operations.
     */
    private static void displayMenu() {

        System.out.println();
        System.out.println("================================");
        System.out.println(" AUTO TRACK - REST API CLIENT");
        System.out.println("================================");
        System.out.println("1. View all vehicles");
        System.out.println("2. Find vehicle by ID");
        System.out.println("3. Add vehicle");
        System.out.println("4. Update vehicle");
        System.out.println("5. Delete vehicle");
        System.out.println("0. Exit");
        System.out.println("================================");
        System.out.print("Enter your choice: ");
    }

    /**
     * Reads and validates a vehicle ID.
     */
    private static int readId(Scanner scanner) {

        System.out.print("Enter vehicle ID: ");

        int id = Integer.parseInt(scanner.nextLine().trim());

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Vehicle ID must be positive.");
        }

        return id;
    }

    /**
     * Reads a JSON request body from the user.
     */
    private static String readJson(Scanner scanner) {

        System.out.println("Paste vehicle JSON below.");
        System.out.println("Press Enter on an empty line to submit:");

        StringBuilder json = new StringBuilder();

        while (scanner.hasNextLine()) {

            String line = scanner.nextLine();

            if (line.isBlank()) {
                break;
            }

            json.append(line).append("\n");
        }

        return json.toString();
    }

    /**
     * Sends an HTTP request and displays the server response.
     */
    private static void sendRequest(
            String method, String url, String json)
            throws IOException, InterruptedException {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");

        if (json != null) {

            builder.header("Content-Type", "application/json");

            builder.method(method,
                    HttpRequest.BodyPublishers.ofString(json));

        } else {

            builder.method(method,
                    HttpRequest.BodyPublishers.noBody());
        }

        HttpResponse<String> response = client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString());

        System.out.println();
        System.out.println("---------- SERVER RESPONSE ----------");
        System.out.println("HTTP Method: " + method);
        System.out.println("URL: " + url);
        System.out.println("Status Code: " + response.statusCode());

        response.headers().firstValue("Location")
                .ifPresent(location ->
                        System.out.println("Location: " + location));

        if (!response.body().isBlank()) {
            System.out.println("Response Body:");
            System.out.println(response.body());
        } else {
            System.out.println("No response body.");
        }

        System.out.println("-------------------------------------");
    }
}