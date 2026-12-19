package hotel.model;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory demo data. Simulated stays use the planned reservation times. */
public class DemoHotelDAO extends HotelAppDAO {
    static class DemoReservation {
        int id;
        String guest, phone, room, status = "Confirmed";
        LocalDateTime start, end;
        DemoReservation(int id, String guest, String phone, String room, LocalDateTime start, LocalDateTime end) {
            this.id = id; this.guest = guest; this.phone = phone; this.room = room;
            this.start = start; this.end = end;
        }
    }
    private final List<DemoReservation> reservations = new ArrayList<>();
    private int nextId = 1;
    private static final List<String> ROOMS = Arrays.asList("101", "102", "201");

    @Override public Map<Integer, String> getHotels() {
        Map<Integer, String> result = new LinkedHashMap<>(); result.put(1, "1 - Demo Hotel"); return result;
    }
    @Override public Map<Integer, String> getRoomTypes() {
        Map<Integer, String> result = new LinkedHashMap<>(); result.put(1, "Standard (Max 2 | 500.000)"); return result;
    }
    @Override public List<String> getRoomTypeNames() { return Collections.singletonList("Standard"); }
    @Override public void ensureDefaultRoomTypes() { }
    @Override public List<CheckoutAlertRoom> getRoomsDueOrOverdueCheckout(String keyword) { return Collections.emptyList(); }

    private boolean overlaps(String room, LocalDateTime start, LocalDateTime end) {
        for (DemoReservation r : reservations) {
            if (r.room.equals(room) && r.start.isBefore(end) && start.isBefore(r.end)) return true;
        }
        return false;
    }
    @Override public List<RoomOption> searchRooms(String keyword, String type, int minGuests,
                                                  LocalDateTime start, LocalDateTime end, boolean onlyAvailable) {
        List<RoomOption> found = new ArrayList<>();
        if ((keyword != null && !"demo hotel".contains(keyword.trim().toLowerCase())) || minGuests > 2 ||
                (type != null && !type.equalsIgnoreCase("All Types") && !type.equalsIgnoreCase("Standard"))) return found;
        for (String room : ROOMS) {
            if (start == null || end == null || !overlaps(room, start, end))
                found.add(new RoomOption(1, "Demo Hotel", room, Integer.parseInt(room.substring(0, 1)),
                        1, "Standard", 2, new BigDecimal("500000"), "Available"));
        }
        return found;
    }
    @Override public int createReservation(int hotelId, int typeId, String room, LocalDateTime start,
                                            LocalDateTime end, int guests, String doc, String guest, String phone) throws SQLException {
        if (hotelId != 1 || typeId != 1 || !ROOMS.contains(room) || guest == null || guest.trim().isEmpty()
                || guests < 1 || guests > 2 || start == null || end == null || !end.isAfter(start))
            throw new SQLException("Invalid reservation.");
        if (overlaps(room, start, end)) throw new SQLException("Room is already booked for this time.");
        DemoReservation r = new DemoReservation(nextId++, guest.trim(), phone == null ? "" : phone.trim(), room, start, end);
        reservations.add(r); return r.id;
    }
    List<DemoReservation> reservations() { return reservations; }
    DemoReservation get(long id) throws SQLException {
        for (DemoReservation r : reservations) if (r.id == id) return r;
        throw new SQLException("Reservation not found.");
    }
    void checkIn(long id) throws SQLException {
        DemoReservation r = get(id);
        if (!r.status.equals("Confirmed")) throw new SQLException("Reservation is not available for check-in.");
        for (DemoReservation other : reservations) {
            if (other != r && other.room.equals(r.room) && other.status.equals("CheckedIn"))
                throw new SQLException("The previous guest has not checked out.");
        }
        r.status = "CheckedIn";
    }
    void checkOut(long id) throws SQLException {
        DemoReservation r = get(id);
        if (!r.status.equals("CheckedIn")) throw new SQLException("Check in this reservation first.");
        r.status = "CheckedOut";
    }
    void delete(long id) throws SQLException { reservations.remove(get(id)); }
    private SQLException unsupported() { return new SQLException("This function is not available in the temporary offline demo."); }
    @Override public int addHotel(String name, String address) throws SQLException { throw unsupported(); }
    @Override public int addRoomType(String name, BigDecimal price, int capacity) throws SQLException { throw unsupported(); }
    @Override public void deleteHotel(int id) throws SQLException { throw unsupported(); }
    @Override public List<String> getExistingRooms(int hotel, List<String> rooms) throws SQLException { throw unsupported(); }
    @Override public int addRoomsByPattern(int hotel, int floor, String rooms, int type, String status) throws SQLException { throw unsupported(); }
    @Override public void updateRoom(int hotel, String oldRoom, String newRoom, int floor, int type, String status) throws SQLException { throw unsupported(); }
    @Override public List<GuestSummary> searchGuests(String keyword) throws SQLException { throw unsupported(); }
    @Override public void updateGuest(int id, String doc, String name, String oldPhone, String newPhone) throws SQLException { throw unsupported(); }
}
