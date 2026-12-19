package hotel.model;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Standalone, in-memory demonstration; no database or JDBC driver required. */
public class DemoBooking {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final List<Booking> bookings = new ArrayList<>();
    private final String[] rooms = {"101", "102", "201"};
    private final DefaultTableModel availableModel = new DefaultTableModel(new Object[]{"Hotel", "Room", "Room Type", "Status for selected time"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel bookingModel = new DefaultTableModel(new Object[]{"Guest", "Room", "Check-in", "Check-out"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable roomTable = new JTable(availableModel);
    private final JTextField start = new JTextField("2027-12-13 14:00", 16);
    private final JTextField end = new JTextField("2027-12-14 08:00", 16);
    private final JTextField guest = new JTextField(14);
    private final JLabel message = new JLabel("Demo only: data is temporary and is not saved to MySQL.");

    private static class Booking {
        final String room;
        final LocalDateTime start, end;
        Booking(String room, LocalDateTime start, LocalDateTime end) {
            this.room = room; this.start = start; this.end = end;
        }
    }

    private LocalDateTime[] readTimes() {
        try {
            LocalDateTime from = LocalDateTime.parse(start.getText().trim(), FORMAT);
            LocalDateTime to = LocalDateTime.parse(end.getText().trim(), FORMAT);
            if (!to.isAfter(from)) throw new IllegalArgumentException("Check-out must be after check-in.");
            return new LocalDateTime[]{from, to};
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Use yyyy-MM-dd HH:mm, for example 2027-12-14 12:00.");
        }
    }

    private boolean isFree(String room, LocalDateTime from, LocalDateTime to) {
        for (Booking b : bookings) {
            if (b.room.equals(room) && b.start.isBefore(to) && from.isBefore(b.end)) return false;
        }
        return true;
    }

    private void search() {
        try {
            LocalDateTime[] times = readTimes();
            availableModel.setRowCount(0);
            for (String room : rooms) {
                if (isFree(room, times[0], times[1]))
                    availableModel.addRow(new Object[]{"Demo Hotel", room, "Standard", "Available"});
            }
            message.setText("Demo only — " + availableModel.getRowCount() + " room(s) available for the selected time.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Invalid time", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void book() {
        try {
            LocalDateTime[] times = readTimes();
            int row = roomTable.getSelectedRow();
            if (row < 0) throw new IllegalArgumentException("Select a room from the list first.");
            String name = guest.getText().trim();
            if (name.isEmpty()) throw new IllegalArgumentException("Enter a guest name.");
            String room = String.valueOf(availableModel.getValueAt(roomTable.convertRowIndexToModel(row), 1));
            if (!isFree(room, times[0], times[1])) throw new IllegalArgumentException("This room is already booked during that time. Search again.");
            bookings.add(new Booking(room, times[0], times[1]));
            bookingModel.addRow(new Object[]{name, room, times[0].format(FORMAT), times[1].format(FORMAT)});
            message.setText("Demo booking created for " + name + ", room " + room + ". Data is temporary.");
            JOptionPane.showMessageDialog(null, "Demo booking successful: room " + room + ".");
            search();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Booking notice", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void show() {
        JFrame frame = new JFrame("Hotel Management — DEMO (no database)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 650);
        frame.setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Check-in (yyyy-MM-dd HH:mm):")); top.add(start);
        top.add(new JLabel("Check-out:")); top.add(end);
        JButton search = new JButton("Search Rooms"); top.add(search);
        root.add(top, BorderLayout.NORTH);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTable bookingTable = new JTable(bookingModel);
        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(new JLabel("Guest Name:")); actions.add(guest);
        JButton book = new JButton("Book Selected Room"); actions.add(book);
        bottom.add(actions, BorderLayout.NORTH);
        bottom.add(new JScrollPane(bookingTable), BorderLayout.CENTER);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(roomTable), bottom);
        split.setResizeWeight(0.4);
        root.add(split, BorderLayout.CENTER);
        root.add(message, BorderLayout.SOUTH);
        search.addActionListener(e -> search());
        book.addActionListener(e -> book());
        frame.setContentPane(root);
        search();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DemoBooking().show());
    }
}
