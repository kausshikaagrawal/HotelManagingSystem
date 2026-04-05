package com.hotel.service;

import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.model.Room;
import com.hotel.util.FileStorage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class HotelService {

    private List<Room> rooms;
    private List<Booking> bookings;
    private List<Guest> guests;

    public HotelService() {
        rooms = FileStorage.loadRooms();
        bookings = FileStorage.loadBookings();
        guests = FileStorage.loadGuests();
        if (rooms.isEmpty()) initializeSampleRooms();
    }

    // =================== ROOM OPERATIONS ===================

    public void addRoom(Room room) {
        rooms.add(room);
        FileStorage.saveRooms(rooms);
    }

    public void updateRoom(Room room) {
        for (int i = 0; i < rooms.size(); i++) {
            if (rooms.get(i).getRoomNumber() == room.getRoomNumber()) {
                rooms.set(i, room);
                break;
            }
        }
        FileStorage.saveRooms(rooms);
    }

    public void deleteRoom(int roomNumber) {
        rooms.removeIf(r -> r.getRoomNumber() == roomNumber);
        FileStorage.saveRooms(rooms);
    }

    public Optional<Room> findRoom(int roomNumber) {
        return rooms.stream().filter(r -> r.getRoomNumber() == roomNumber).findFirst();
    }

    public List<Room> getAllRooms() { return new ArrayList<>(rooms); }

    public List<Room> getAvailableRooms() {
        return rooms.stream()
                .filter(r -> r.getStatus() == Room.RoomStatus.AVAILABLE)
                .collect(Collectors.toList());
    }

    public List<Room> getRoomsByType(Room.RoomType type) {
        return rooms.stream().filter(r -> r.getType() == type).collect(Collectors.toList());
    }

    // =================== GUEST OPERATIONS ===================

    public void addGuest(Guest guest) {
        guests.add(guest);
        FileStorage.saveGuests(guests);
    }

    public List<Guest> getAllGuests() { return new ArrayList<>(guests); }

    public Optional<Guest> findGuestById(String guestId) {
        return guests.stream().filter(g -> g.getGuestId().equals(guestId)).findFirst();
    }

    public String generateGuestId() {
        return "G" + String.format("%04d", guests.size() + 1);
    }

    // =================== BOOKING OPERATIONS ===================

    public Booking createBooking(Guest guest, Room room, LocalDate checkIn,
                                  LocalDate checkOut, double advance, String requests) {
        if (!guests.contains(guest)) {
            guests.add(guest);
            FileStorage.saveGuests(guests);
        }
        String bookingId = "BK" + String.format("%05d", bookings.size() + 1);
        Booking booking = new Booking(bookingId, guest, room, checkIn, checkOut, requests);
        booking.setAdvancePaid(advance);
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        room.setStatus(Room.RoomStatus.OCCUPIED);
        bookings.add(booking);
        FileStorage.saveBookings(bookings);
        FileStorage.saveRooms(rooms);
        return booking;
    }

    public void checkIn(String bookingId) {
        findBooking(bookingId).ifPresent(b -> {
            b.setStatus(Booking.BookingStatus.CHECKED_IN);
            FileStorage.saveBookings(bookings);
        });
    }

    public void checkOut(String bookingId) {
        findBooking(bookingId).ifPresent(b -> {
            b.setStatus(Booking.BookingStatus.CHECKED_OUT);
            if (b.getRoom() != null) {
                b.getRoom().setStatus(Room.RoomStatus.AVAILABLE);
            }
            FileStorage.saveBookings(bookings);
            FileStorage.saveRooms(rooms);
            FileStorage.exportBillToText(b);
        });
    }

    public void cancelBooking(String bookingId) {
        findBooking(bookingId).ifPresent(b -> {
            b.setStatus(Booking.BookingStatus.CANCELLED);
            if (b.getRoom() != null) {
                b.getRoom().setStatus(Room.RoomStatus.AVAILABLE);
            }
            FileStorage.saveBookings(bookings);
            FileStorage.saveRooms(rooms);
        });
    }

    public Optional<Booking> findBooking(String bookingId) {
        return bookings.stream().filter(b -> b.getBookingId().equals(bookingId)).findFirst();
    }

    public List<Booking> getAllBookings() { return new ArrayList<>(bookings); }

    public List<Booking> getActiveBookings() {
        return bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED
                          || b.getStatus() == Booking.BookingStatus.CHECKED_IN)
                .collect(Collectors.toList());
    }

    // =================== STATS ===================

    public long countAvailableRooms() {
        return rooms.stream().filter(r -> r.getStatus() == Room.RoomStatus.AVAILABLE).count();
    }

    public long countOccupiedRooms() {
        return rooms.stream().filter(r -> r.getStatus() == Room.RoomStatus.OCCUPIED).count();
    }

    public double getTotalRevenue() {
        return bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CHECKED_OUT)
                .mapToDouble(Booking::getTotalAmount)
                .sum();
    }

    public long getTodayCheckouts() {
        LocalDate today = LocalDate.now();
        return bookings.stream()
                .filter(b -> b.getCheckOutDate() != null && b.getCheckOutDate().equals(today))
                .count();
    }

    private void initializeSampleRooms() {
        rooms.add(new Room(101, Room.RoomType.SINGLE, 1500, 1, "Cozy single room with garden view"));
        rooms.add(new Room(102, Room.RoomType.SINGLE, 1500, 1, "Single room with city view"));
        rooms.add(new Room(201, Room.RoomType.DOUBLE, 2800, 2, "Spacious double room with balcony"));
        rooms.add(new Room(202, Room.RoomType.DOUBLE, 2800, 2, "Double room with sea view"));
        rooms.add(new Room(301, Room.RoomType.DELUXE, 4500, 3, "Deluxe room with premium amenities"));
        rooms.add(new Room(302, Room.RoomType.DELUXE, 4500, 3, "Deluxe corner room"));
        Room suite = new Room(401, Room.RoomType.SUITE, 9000, 4, "Presidential suite with panoramic view");
        suite.setHasAC(true); suite.setHasWifi(true); suite.setHasTV(true);
        rooms.add(suite);
        rooms.add(new Room(402, Room.RoomType.SUITE, 9000, 4, "Royal suite with private pool"));
        FileStorage.saveRooms(rooms);
    }
}
