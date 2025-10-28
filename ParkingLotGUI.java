import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

// Parent class - Base Parking Lot
class BaseParkingLot {
    protected int totalSlots;
    protected double priceBeforeOneHour;
    protected double priceAfterOneHour;
    
    public BaseParkingLot(int totalSlots, double priceBeforeOneHour, double priceAfterOneHour) {
        this.totalSlots = totalSlots;
        this.priceBeforeOneHour = priceBeforeOneHour;
        this.priceAfterOneHour = priceAfterOneHour;
    }
    
    public int getTotalSlots() {
        return totalSlots;
    }
    
    public double getPriceBeforeOneHour() {
        return priceBeforeOneHour;
    }
    
    public double getPriceAfterOneHour() {
        return priceAfterOneHour;
    }
}

// Child class - Parking Slot (represents individual parking session)
class ParkingSlot extends BaseParkingLot {
    private String vehicleNumber;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private double totalCost;
    private long timeOccupiedMinutes;
    private int slotNumber;
    private boolean isOccupied;
    
    public ParkingSlot(int slotNumber, int totalSlots, double priceBeforeOneHour, double priceAfterOneHour) {
        super(totalSlots, priceBeforeOneHour, priceAfterOneHour);
        this.slotNumber = slotNumber;
        this.isOccupied = false;
        this.totalCost = 0.0;
        this.timeOccupiedMinutes = 0;
    }
    
    public void parkVehicle(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
        this.startTime = LocalDateTime.now();
        this.isOccupied = true;
    }
    
    public void releaseVehicle() {
        this.endTime = LocalDateTime.now();
        calculateCost();
        this.isOccupied = false;
    }
    
    private void calculateCost() {
        Duration duration = Duration.between(startTime, endTime);
        timeOccupiedMinutes = duration.toMinutes();
        double hours = timeOccupiedMinutes / 60.0;
        
        if (hours <= 1.0) {
            totalCost = priceBeforeOneHour;
        } else {
            totalCost = priceBeforeOneHour + ((hours - 1) * priceAfterOneHour);
        }
    }
    
    public String getVehicleNumber() {
        return vehicleNumber;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public double getTotalCost() {
        return totalCost;
    }
    
    public long getTimeOccupiedMinutes() {
        return timeOccupiedMinutes;
    }
    
    public int getSlotNumber() {
        return slotNumber;
    }
    
    public boolean isOccupied() {
        return isOccupied;
    }
}

// Main GUI Application
public class ParkingLotGUI extends JFrame {
    private ArrayList<ParkingSlot> parkingSlots;
    private DefaultTableModel tableModel;
    private JTable parkingTable;
    private JTextField vehicleNumberField;
    private JTextField slotNumberField;
    private JLabel availableSlotsLabel;
    private int totalSlots = 10;
    private double priceBeforeOneHour = 50.0;
    private double priceAfterOneHour = 30.0;
    
    public ParkingLotGUI() {
        setTitle("Parking Lot Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // Initialize parking slots
        parkingSlots = new ArrayList<>();
        for (int i = 1; i <= totalSlots; i++) {
            parkingSlots.add(new ParkingSlot(i, totalSlots, priceBeforeOneHour, priceAfterOneHour));
        }
        
        // Create components
        createTopPanel();
        createCenterPanel();
        createBottomPanel();
        
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void createTopPanel() {
        JPanel topPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("Parking Lot Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(41, 128, 185));
        
        JLabel priceLabel = new JLabel(String.format(
            "Pricing: ₹%.2f for first hour | ₹%.2f per hour after", 
            priceBeforeOneHour, priceAfterOneHour), SwingConstants.CENTER);
        priceLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        
        availableSlotsLabel = new JLabel("", SwingConstants.CENTER);
        availableSlotsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        updateAvailableSlots();
        
        topPanel.add(titleLabel);
        topPanel.add(priceLabel);
        topPanel.add(availableSlotsLabel);
        
        add(topPanel, BorderLayout.NORTH);
    }
    
    private void createCenterPanel() {
        // Table to display parking slots
        String[] columnNames = {"Slot #", "Status", "Vehicle Number", "Entry Time", "Duration", "Cost"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        parkingTable = new JTable(tableModel);
        parkingTable.setRowHeight(25);
        parkingTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(parkingTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        add(scrollPane, BorderLayout.CENTER);
        
        updateTable();
    }
    
    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Park vehicle panel
        JPanel parkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        parkPanel.setBorder(BorderFactory.createTitledBorder("Park Vehicle"));
        
        parkPanel.add(new JLabel("Vehicle Number:"));
        vehicleNumberField = new JTextField(15);
        parkPanel.add(vehicleNumberField);
        
        JButton parkButton = new JButton("Park Vehicle");
        parkButton.setBackground(new Color(46, 204, 113));
        parkButton.setForeground(Color.WHITE);
        parkButton.setFocusPainted(false);
        parkButton.addActionListener(e -> parkVehicle());
        parkPanel.add(parkButton);
        
        // Release vehicle panel
        JPanel releasePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        releasePanel.setBorder(BorderFactory.createTitledBorder("Release Vehicle"));
        
        releasePanel.add(new JLabel("Slot Number:"));
        slotNumberField = new JTextField(10);
        releasePanel.add(slotNumberField);
        
        JButton releaseButton = new JButton("Release Vehicle");
        releaseButton.setBackground(new Color(231, 76, 60));
        releaseButton.setForeground(Color.WHITE);
        releaseButton.setFocusPainted(false);
        releaseButton.addActionListener(e -> releaseVehicle());
        releasePanel.add(releaseButton);
        
        bottomPanel.add(parkPanel);
        bottomPanel.add(releasePanel);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void parkVehicle() {
        String vehicleNumber = vehicleNumberField.getText().trim();
        
        if (vehicleNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter vehicle number!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Find first available slot
        ParkingSlot availableSlot = null;
        for (ParkingSlot slot : parkingSlots) {
            if (!slot.isOccupied()) {
                availableSlot = slot;
                break;
            }
        }
        
        if (availableSlot == null) {
            JOptionPane.showMessageDialog(this, "No parking slots available!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        availableSlot.parkVehicle(vehicleNumber);
        vehicleNumberField.setText("");
        updateTable();
        updateAvailableSlots();
        
        JOptionPane.showMessageDialog(this, 
            "Vehicle " + vehicleNumber + " parked in Slot " + availableSlot.getSlotNumber(), 
            "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void releaseVehicle() {
        String slotNumberText = slotNumberField.getText().trim();
        
        if (slotNumberText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter slot number!", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            int slotNumber = Integer.parseInt(slotNumberText);
            
            if (slotNumber < 1 || slotNumber > totalSlots) {
                JOptionPane.showMessageDialog(this, "Invalid slot number!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            ParkingSlot slot = parkingSlots.get(slotNumber - 1);
            
            if (!slot.isOccupied()) {
                JOptionPane.showMessageDialog(this, "Slot is already empty!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            slot.releaseVehicle();
            slotNumberField.setText("");
            
            String message = String.format(
                "Vehicle: %s\nTime Occupied: %d minutes\nTotal Cost: ₹%.2f", 
                slot.getVehicleNumber(), 
                slot.getTimeOccupiedMinutes(), 
                slot.getTotalCost());
            
            JOptionPane.showMessageDialog(this, message, 
                "Payment Details", JOptionPane.INFORMATION_MESSAGE);
            
            updateTable();
            updateAvailableSlots();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid slot number!", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateTable() {
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        
        for (ParkingSlot slot : parkingSlots) {
            Object[] row = new Object[6];
            row[0] = slot.getSlotNumber();
            row[1] = slot.isOccupied() ? "Occupied" : "Available";
            row[2] = slot.isOccupied() ? slot.getVehicleNumber() : "-";
            row[3] = slot.isOccupied() ? slot.getStartTime().format(formatter) : "-";
            
            if (slot.isOccupied()) {
                Duration duration = Duration.between(slot.getStartTime(), LocalDateTime.now());
                row[4] = duration.toMinutes() + " min";
            } else {
                row[4] = "-";
            }
            
            row[5] = slot.isOccupied() ? "-" : (slot.getTotalCost() > 0 ? String.format("₹%.2f", slot.getTotalCost()) : "-");
            
            tableModel.addRow(row);
        }
    }
    
    private void updateAvailableSlots() {
        long occupied = parkingSlots.stream().filter(ParkingSlot::isOccupied).count();
        long available = totalSlots - occupied;
        availableSlotsLabel.setText(String.format("Available Slots: %d / %d", available, totalSlots));
        
        if (available == 0) {
            availableSlotsLabel.setForeground(Color.RED);
        } else if (available < 3) {
            availableSlotsLabel.setForeground(Color.ORANGE);
        } else {
            availableSlotsLabel.setForeground(new Color(46, 204, 113));
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ParkingLotGUI());
    }
}