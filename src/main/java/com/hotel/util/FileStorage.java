package com.hotel.util;

import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.model.Room;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileStorage {

    private static final String DATA_DIR = System.getProperty("user.home") + File.separator + "HotelMS_Data";
    private static final String ROOMS_FILE = DATA_DIR + File.separator + "rooms.dat";
    private static final String BOOKINGS_FILE = DATA_DIR + File.separator + "bookings.dat";
    private static final String GUESTS_FILE = DATA_DIR + File.separator + "guests.dat";

    static {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Could not create data directory: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Room> loadRooms() {
        return (List<Room>) loadObject(ROOMS_FILE, new ArrayList<>());
    }

    public static void saveRooms(List<Room> rooms) {
        saveObject(ROOMS_FILE, rooms);
    }

    @SuppressWarnings("unchecked")
    public static List<Booking> loadBookings() {
        return (List<Booking>) loadObject(BOOKINGS_FILE, new ArrayList<>());
    }

    public static void saveBookings(List<Booking> bookings) {
        saveObject(BOOKINGS_FILE, bookings);
    }

    @SuppressWarnings("unchecked")
    public static List<Guest> loadGuests() {
        return (List<Guest>) loadObject(GUESTS_FILE, new ArrayList<>());
    }

    public static void saveGuests(List<Guest> guests) {
        saveObject(GUESTS_FILE, guests);
    }

    private static Object loadObject(String filePath, Object defaultValue) {
        File file = new File(filePath);
        if (!file.exists()) return defaultValue;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return ois.readObject();
        } catch (Exception e) {
            System.err.println("Load error [" + filePath + "]: " + e.getMessage());
            return defaultValue;
        }
    }

    private static void saveObject(String filePath, Object data) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.err.println("Save error [" + filePath + "]: " + e.getMessage());
        }
    }

    public static String getDataDirectory() { return DATA_DIR; }

    public static void exportBillToText(Booking booking) {
        String filename = DATA_DIR + File.separator + "Bill_" + booking.getBookingId() + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("========================================");
            pw.println("         GRAND AZURE HOTEL              ");
            pw.println("       123 Marina Drive, Coastal City   ");
            pw.println("         Tel: +91-9876543210            ");
            pw.println("========================================");
            pw.println("INVOICE");
            pw.println("Booking ID  : " + booking.getBookingId());
            pw.println("Guest Name  : " + booking.getGuest().getName());
            pw.println("Phone       : " + booking.getGuest().getPhone());
            pw.println("Email       : " + booking.getGuest().getEmail());
            pw.println("Room No     : " + booking.getRoom().getRoomNumber());
            pw.println("Room Type   : " + booking.getRoom().getType());
            pw.println("Check-In    : " + booking.getCheckInDate());
            pw.println("Check-Out   : " + booking.getCheckOutDate());
            pw.println("Nights      : " + booking.getNights());
            pw.println("----------------------------------------");
            pw.printf("Rate/Night  : Rs. %.2f%n", booking.getRoom().getPricePerNight());
            pw.printf("Sub-Total   : Rs. %.2f%n", booking.getTotalAmount());
            double tax = booking.getTotalAmount() * 0.12;
            pw.printf("GST (12%%)   : Rs. %.2f%n", tax);
            pw.printf("TOTAL       : Rs. %.2f%n", booking.getTotalAmount() + tax);
            pw.printf("Advance Pd  : Rs. %.2f%n", booking.getAdvancePaid());
            pw.printf("Balance Due : Rs. %.2f%n", (booking.getTotalAmount() + tax) - booking.getAdvancePaid());
            pw.println("========================================");
            pw.println("Thank you for staying with us!");
            pw.println("========================================");
        } catch (IOException e) {
            System.err.println("Bill export error: " + e.getMessage());
        }
    }
}
