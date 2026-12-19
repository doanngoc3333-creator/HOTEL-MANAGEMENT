package hotel.model;

import java.sql.SQLException;
import java.time.LocalDateTime;

public class DemoHotelDAOTest {
    public static void main(String[] args) throws Exception {
        DemoHotelDAO dao = new DemoHotelDAO();
        LocalDateTime start = LocalDateTime.parse("2027-12-13T14:00");
        LocalDateTime checkout = LocalDateTime.parse("2027-12-14T08:00");
        LocalDateTime next = LocalDateTime.parse("2027-12-14T12:00");
        LocalDateTime end = LocalDateTime.parse("2027-12-15T12:00");
        int a = dao.createReservation(1, 1, "101", start, checkout, 1, "", "A", "");
        int b = dao.createReservation(1, 1, "101", next, end, 1, "", "B", "");
        try {
            dao.createReservation(1, 1, "101", checkout.minusMinutes(1), next, 1, "", "C", "");
            throw new AssertionError("Overlapping booking accepted");
        } catch (SQLException expected) { }
        dao.checkIn(a);
        try { dao.checkIn(b); throw new AssertionError("Room still occupied"); }
        catch (SQLException expected) { }
        dao.checkOut(a);
        dao.checkIn(b);
        if (!dao.get(b).status.equals("CheckedIn")) throw new AssertionError("Check-in failed");
        System.out.println("Demo reservation, overlap and simulated check-in/out: OK");
    }
}
