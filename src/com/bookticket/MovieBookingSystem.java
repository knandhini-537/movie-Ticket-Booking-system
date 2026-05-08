package com.bookticket;
import java.sql.*;
import java.util.*;
public class MovieBookingSystem {
	private final Scanner sc = new Scanner(System.in);

    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String line = sc.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Value cannot be empty.");
        }
    }

    // ADMIN Class

    public void adminAddMovie() {
        try (Connection conn = DBConnection.getConnection()) {
            String title = readNonEmpty("Enter movie title: ");
            String genre = readNonEmpty("Enter genre: ");
            int duration = readInt("Enter duration (minutes): ");

            String sql = "INSERT INTO movies (title, genre, duration_minutes) VALUES (?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, title);
                ps.setString(2, genre);
                ps.setInt(3, duration);
                ps.executeUpdate();
            }
            System.out.println("✅ Movie added.");
        } catch (SQLException e) {
            System.out.println("Error adding movie: " + e.getMessage());
        }
    }

    public void adminAddShow() {
        viewMovies(); 
   // View movies method
        try (Connection conn = DBConnection.getConnection()) {
            int movieId = readInt("Enter movie ID for the show: ");
            String showTime = readNonEmpty("Enter show datetime (YYYY-MM-DD HH:MM:SS): ");
            int totalSeats = readInt("Enter total seats: ");

            String sql = "INSERT INTO shows (movie_id, show_time, total_seats, available_seats) VALUES (?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, movieId);
                ps.setString(2, showTime);
                ps.setInt(3, totalSeats);
                ps.setInt(4, totalSeats);
                ps.executeUpdate();
            }
            System.out.println("✅ Show added.");
        } catch (SQLException e) {
            System.out.println("Error in adding a show: " + e.getMessage());
        }
    }
//view bookings method
    public void adminViewBookings() {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {

            String sql = """
                SELECT b.booking_id, m.title, s.show_time, b.customer_name,
                       b.seats_booked, b.seat_numbers, b.booking_date
                FROM bookings b
                JOIN shows s ON b.show_id = s.show_id
                JOIN movies m ON s.movie_id = m.movie_id
                ORDER BY b.booking_id DESC
                """;
            try (ResultSet rs = st.executeQuery(sql)) {
                System.out.println("\n--- All Bookings ---");
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.printf(
                        "BookingID: %d | Movie: %s | Show: %s | Name: %s | Seats: %d | SeatNos: %s | At: %s%n",
                        rs.getInt("booking_id"),
                        rs.getString("title"),
                        rs.getTimestamp("show_time"),
                        rs.getString("customer_name"),
                        rs.getInt("seats_booked"),
                        rs.getString("seat_numbers"),
                        rs.getTimestamp("booking_date")
                    );
                }
                if (!any) System.out.println("(no bookings yet)");
            }
        } catch (SQLException e) {
            System.out.println("Error fetching bookings: " + e.getMessage());
        }
    }

    //user class
    //view movies method

    public void viewMovies() {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM movies ORDER BY movie_id")) {
            System.out.println("\n--- Movies ---");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("ID: %d | %s | %s | %d mins%n",
                        rs.getInt("movie_id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getInt("duration_minutes"));
            }
            if (!any) System.out.println("(no movies yet)");
        } catch (SQLException e) {
            System.out.println("Error fetching movies: " + e.getMessage());
        }
    }
    //search movies

    public void searchMovies() {
        String keyword = readNonEmpty("Enter movie title keyword: ");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM movies WHERE title LIKE ? ORDER BY movie_id")) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- Search Results ---");
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.printf("ID: %d | %s | %s | %d mins%n",
                            rs.getInt("movie_id"),
                            rs.getString("title"),
                            rs.getString("genre"),
                            rs.getInt("duration_minutes"));
                }
                if (!any) System.out.println("(no matches)");
            }
        } catch (SQLException e) {
            System.out.println("Error searching movies: " + e.getMessage());
        }
    }
//view shows method
    public void viewShows() {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT s.show_id, m.title, s.show_time, s.available_seats " +
                 "FROM shows s JOIN movies m ON s.movie_id = m.movie_id " +
                 "ORDER BY s.show_time")) {
            System.out.println("\n--- Shows ---");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("ShowID: %d | %-20s | %s | Avail: %d%n",
                        rs.getInt("show_id"),
                        rs.getString("title"),
                        rs.getTimestamp("show_time"),
                        rs.getInt("available_seats"));
            }
            if (!any) System.out.println("(no shows yet)");
        } catch (SQLException e) {
            System.out.println("Error fetching shows: " + e.getMessage());
        }
    }
//book tickets method
    public void bookTicket() {
        viewShows();
        int showId = readInt("Enter Show ID to book: ");
        String name = readNonEmpty("Enter your name: ");
        int seats = readInt("Enter number of seats: ");

        String select = "SELECT total_seats, available_seats FROM shows WHERE show_id = ?";
        String insert = "INSERT INTO bookings (show_id, customer_name, seats_booked, seat_numbers) VALUES (?,?,?,?)";
        String update = "UPDATE shows SET available_seats = available_seats - ? WHERE show_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); 

            int total, available;

            try (PreparedStatement ps = conn.prepareStatement(select)) {
                ps.setInt(1, showId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("❌ Invalid Show ID.");
                        conn.rollback();
                        return;
                    }
                    total = rs.getInt("total_seats");
                    available = rs.getInt("available_seats");
                }
            }

            if (seats <= 0) {
                System.out.println("❌ Seats must be greater than 0.");
                conn.rollback();
                return;
            }
            if (seats > available) {
                System.out.println("❌ Not enough seats available.");
                conn.rollback();
                return;
            }
            int alreadyBooked = total - available;
            List<String> seatNos = new ArrayList<>(seats);
            for (int i = 1; i <= seats; i++) {
                seatNos.add("A" + (alreadyBooked + i)); // e.g., A1, A2, ...
            }
            String seatStr = String.join(",", seatNos);

            try (PreparedStatement psIns = conn.prepareStatement(insert)) {
                psIns.setInt(1, showId);
                psIns.setString(2, name);
                psIns.setInt(3, seats);
                psIns.setString(4, seatStr);
                psIns.executeUpdate();
            }
            try (PreparedStatement psUpd = conn.prepareStatement(update)) {
                psUpd.setInt(1, seats);
                psUpd.setInt(2, showId);
                psUpd.executeUpdate();
            }

            conn.commit();
            System.out.println("✅ Booking Successful! Seats: " + seatStr);
        } catch (SQLException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }

    public void cancelBooking() {
        int bookingId = readInt("Enter Booking ID to cancel: ");

        String getBooking = "SELECT show_id, seats_booked FROM bookings WHERE booking_id = ?";
        String delete = "DELETE FROM bookings WHERE booking_id = ?";
        String restore = "UPDATE shows SET available_seats = available_seats + ? WHERE show_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            int showId, seatsBooked;

            try (PreparedStatement ps = conn.prepareStatement(getBooking)) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("❌ Booking ID not found.");
                        conn.rollback();
                        return;
                    }
                    showId = rs.getInt("show_id");
                    seatsBooked = rs.getInt("seats_booked");
                }
            }

            try (PreparedStatement psDel = conn.prepareStatement(delete)) {
                psDel.setInt(1, bookingId);
                psDel.executeUpdate();
            }
            try (PreparedStatement psRes = conn.prepareStatement(restore)) {
                psRes.setInt(1, seatsBooked);
                psRes.setInt(2, showId);
                psRes.executeUpdate();
            }

            conn.commit();
            System.out.println("✅ Booking cancelled and seats restored.");
        } catch (SQLException e) {
            System.out.println("Cancellation failed: " + e.getMessage());
        }
    }
}
