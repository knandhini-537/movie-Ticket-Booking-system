package com.bookticket;
import java.util.Scanner;
public class Main {

	public static void main(String[] args) {
		MovieBookingSystem mbs = new MovieBookingSystem();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Movie Ticket Booking ===");
            System.out.println("1. Admin");
            System.out.println("2. User");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");
            String roleIn = sc.nextLine().trim();

            switch (roleIn) {
                case "1" ->{
                    // admin  menu
                    boolean back = false;
                    while (!back) {
                        System.out.println("\n--- Admin Menu ---");
                        System.out.println("1. Add Movie");
                        System.out.println("2. Add Show");
                        System.out.println("3. View All Bookings");
                        System.out.println("4. Back");
                        System.out.print("Choose: ");
                        String a = sc.nextLine().trim();
                        switch (a) {
                            case "1" -> mbs.adminAddMovie();
                            case "2" -> mbs.adminAddShow();
                            case "3" -> mbs.adminViewBookings();
                            case "4" -> back = true;
                            default -> System.out.println("Invalid choice!");
                        }
                    }
                }
                case "2" -> {
                    // User  menu 
                    boolean back = false;
                    while (!back) {
                        System.out.println("\n--- User Menu ---");
                        System.out.println("1. View Movies");
                        System.out.println("2. Search Movies");
                        System.out.println("3. View Shows");
                        System.out.println("4. Book Ticket");
                        System.out.println("5. Cancel Booking");
                        System.out.println("6. Back");
                        System.out.print("Choose: ");
                        String u = sc.nextLine().trim();
                        switch (u) {
                            case "1" -> mbs.viewMovies();
                            case "2" -> mbs.searchMovies();
                            case "3" -> mbs.viewShows();
                            case "4" -> mbs.bookTicket();
                            case "5" -> mbs.cancelBooking();
                            case "6" -> back = true;
                            default -> System.out.println("Invalid choice!");
                        }
                    }
                }
                case "3" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid option!");
            }
        }
    }
}

	