package ui;

import db.DatabaseHelper;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class DashboardFrame extends JFrame {
    private ArrayList<Vehicle> vehicleList = new ArrayList<>();
    private ArrayList<Customer> customerList = new ArrayList<>();
    private ArrayList<Rental> rentalList = new ArrayList<>();

    // Vehicle Tab Components
    private JComboBox<String> cmbVehicleType;
    private JTextField txtRegNo, txtBrand, txtDailyRate;
    private DefaultTableModel vehicleTableModel;
    private JTable tblVehicles;

    // Customer Tab Components
    private JComboBox<String> cmbNicType;
    private JTextField txtCustId, txtCustName, txtNic, txtPhone, txtEmail;
    private DefaultTableModel customerTableModel;
    private JTable tblCustomers;

    // Rental Tab Components
    private JComboBox<Customer> cmbSelectCustomer;
    private JComboBox<Vehicle> cmbAvailableVehicle;
    private JTextField txtRentalDays;
    private JLabel lblTotalFee;
    private JLabel lblTotalIncome, lblActiveRentals, lblCompletedRentals;
    private DefaultTableModel rentalTableModel;
    private JTable tblRentals;

    public DashboardFrame() {
        DatabaseHelper.initDatabase();

        setTitle("Vehicle Rental Management System");
        setSize(1120, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createTopBar(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabbedPane.addTab("  Vehicles  ", createVehiclesTab());
        tabbedPane.addTab("  Customers  ", createCustomersTab());
        tabbedPane.addTab("  Rent & Return  ", createRentalsTab());

        tabbedPane.addChangeListener(e -> refreshRentalDropdowns());

        add(tabbedPane, BorderLayout.CENTER);

        reloadFromDatabase();
    }

    private void reloadFromDatabase() {
        vehicleList = DatabaseHelper.getAllVehicles();
        customerList = DatabaseHelper.getAllCustomers();
        rentalList = DatabaseHelper.getAllRentals(customerList, vehicleList);
        refreshAllTables();
        refreshRentalDropdowns();
        refreshIncomeBanner();
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 41, 59));
        topBar.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Vehicle Rental Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        topBar.add(title, BorderLayout.WEST);
        topBar.add(btnLogout, BorderLayout.EAST);
        return topBar;
    }

    // ==================== TAB 1: VEHICLES ====================
    private JPanel createVehiclesTab() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(new Color(241, 245, 249));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel form = createFormCard("Vehicle Details");
        cmbVehicleType = new JComboBox<>(new String[]{"Car", "Van", "SUV", "Bus", "Motorbike", "ThreeWheeler"});
        txtRegNo = new JTextField();
        txtBrand = new JTextField();
        txtDailyRate = new JTextField();

        addFormField(form, "Vehicle Type", cmbVehicleType);
        addFormField(form, "Registration No (e.g. CAR-101)", txtRegNo);
        addFormField(form, "Brand & Model", txtBrand);
        addFormField(form, "Daily Rate (Rs.)", txtDailyRate);

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setBackground(Color.WHITE);
        btnGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JButton btnAdd = styleButton("Add", new Color(37, 99, 235), Color.WHITE);
        JButton btnUpdate = styleButton("Update", new Color(100, 116, 139), Color.WHITE);
        JButton btnDelete = styleButton("Delete", new Color(220, 38, 38), Color.WHITE);
        JButton btnClear = new JButton("Clear");

        btnGrid.add(btnAdd);
        btnGrid.add(btnUpdate);
        btnGrid.add(btnDelete);
        btnGrid.add(btnClear);
        form.add(Box.createVerticalStrut(12));
        form.add(btnGrid);

        vehicleTableModel = new DefaultTableModel(new String[]{"Reg No", "Type", "Brand", "Daily Rate (Rs.)", "Status"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblVehicles = new JTable(vehicleTableModel);
        tblVehicles.setRowHeight(28);

        tblVehicles.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tblVehicles.getSelectedRow();
                if (row >= 0) {
                    txtRegNo.setText(vehicleTableModel.getValueAt(row, 0).toString());
                    cmbVehicleType.setSelectedItem(vehicleTableModel.getValueAt(row, 1).toString());
                    txtBrand.setText(vehicleTableModel.getValueAt(row, 2).toString());
                    txtDailyRate.setText(vehicleTableModel.getValueAt(row, 3).toString());
                }
            }
        });

        btnAdd.addActionListener(e -> addVehicle());
        btnUpdate.addActionListener(e -> updateVehicle());
        btnDelete.addActionListener(e -> deleteVehicle());
        btnClear.addActionListener(e -> clearVehicleForm());

        panel.add(form, BorderLayout.WEST);
        panel.add(wrapTableCard("Vehicle Fleet", tblVehicles), BorderLayout.CENTER);
        return panel;
    }

    private void addVehicle() {
        try {
            String type = cmbVehicleType.getSelectedItem().toString();
            String reg = txtRegNo.getText().trim().toUpperCase();
            String brand = txtBrand.getText().trim();
            double rate = Double.parseDouble(txtDailyRate.getText().trim());

            if (reg.isEmpty() || brand.isEmpty() || rate <= 0) {
                JOptionPane.showMessageDialog(this, "Enter valid vehicle details and positive rate.");
                return;
            }
            for (Vehicle v : vehicleList) {
                if (v.getRegNo().equalsIgnoreCase(reg)) {
                    JOptionPane.showMessageDialog(this, "Registration number already exists!");
                    return;
                }
            }
            Vehicle v = switch (type) {
                case "Van" -> new Van(reg, brand, rate);
                case "SUV" -> new SUV(reg, brand, rate);
                case "Bus" -> new Bus(reg, brand, rate);
                case "Motorbike" -> new Motorbike(reg, brand, rate);
                case "ThreeWheeler" -> new ThreeWheeler(reg, brand, rate);
                default -> new Car(reg, brand, rate);
            };
            DatabaseHelper.addVehicle(v);
            reloadFromDatabase();
            clearVehicleForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Daily Rate must be a valid number!", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateVehicle() {
        int row = tblVehicles.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a vehicle from the table first.");
            return;
        }
        try {
            Vehicle v = vehicleList.get(row);
            v.setBrand(txtBrand.getText().trim());
            v.setDailyRate(Double.parseDouble(txtDailyRate.getText().trim()));
            DatabaseHelper.updateVehicle(v);
            reloadFromDatabase();
            clearVehicleForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Daily Rate must be a valid number!");
        }
    }

    private void deleteVehicle() {
        int row = tblVehicles.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a vehicle to delete.");
            return;
        }
        Vehicle v = vehicleList.get(row);
        if (v.getStatus().equals("Rented")) {
            JOptionPane.showMessageDialog(this, "Cannot delete a currently rented vehicle!");
            return;
        }
        DatabaseHelper.deleteVehicle(v.getRegNo());
        reloadFromDatabase();
        clearVehicleForm();
    }

    private void clearVehicleForm() {
        txtRegNo.setText("");
        txtBrand.setText("");
        txtDailyRate.setText("");
        tblVehicles.clearSelection();
    }

    // ==================== TAB 2: CUSTOMERS (SRI LANKA VALIDATION) ====================
    private JPanel createCustomersTab() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(new Color(241, 245, 249));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel form = createFormCard("Customer Details");
        txtCustId = new JTextField();
        txtCustName = new JTextField();
        cmbNicType = new JComboBox<>(new String[]{"Old NIC (9 Digits + V)", "New NIC (12 Digits)"});
        txtNic = new JTextField();
        txtPhone = new JTextField();
        txtEmail = new JTextField();

        addFormField(form, "Customer ID (e.g. CST-001)", txtCustId);
        addFormField(form, "Full Name", txtCustName);
        addFormField(form, "NIC Format", cmbNicType);
        addFormField(form, "NIC Number", txtNic);
        addFormField(form, "Phone Number (10 Digits)", txtPhone);
        addFormField(form, "Email Address", txtEmail);

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setBackground(Color.WHITE);
        btnGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JButton btnRegister = styleButton("Register", new Color(37, 99, 235), Color.WHITE);
        JButton btnUpdate = styleButton("Update", new Color(100, 116, 139), Color.WHITE);
        JButton btnDelete = styleButton("Delete", new Color(220, 38, 38), Color.WHITE);
        JButton btnClear = new JButton("Clear");

        btnGrid.add(btnRegister);
        btnGrid.add(btnUpdate);
        btnGrid.add(btnDelete);
        btnGrid.add(btnClear);
        form.add(Box.createVerticalStrut(8));
        form.add(btnGrid);

        customerTableModel = new DefaultTableModel(new String[]{"Customer ID", "Full Name", "NIC", "Phone", "Email"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblCustomers = new JTable(customerTableModel);
        tblCustomers.setRowHeight(28);

        tblCustomers.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tblCustomers.getSelectedRow();
                if (row >= 0) {
                    String nicVal = customerTableModel.getValueAt(row, 2).toString();
                    txtCustId.setText(customerTableModel.getValueAt(row, 0).toString());
                    txtCustName.setText(customerTableModel.getValueAt(row, 1).toString());
                    cmbNicType.setSelectedIndex(nicVal.endsWith("V") ? 0 : 1);
                    txtNic.setText(nicVal);
                    txtPhone.setText(customerTableModel.getValueAt(row, 3).toString());
                    txtEmail.setText(customerTableModel.getValueAt(row, 4).toString());
                }
            }
        });

        btnRegister.addActionListener(e -> {
            String id = txtCustId.getText().trim().toUpperCase();
            String name = txtCustName.getText().trim();
            String nic = txtNic.getText().trim().toUpperCase();
            String phone = txtPhone.getText().trim();
            String email = txtEmail.getText().trim();

            if (!validateSriLankanCustomer(id, name, nic, phone, email, -1)) {
                return;
            }
            DatabaseHelper.addCustomer(new Customer(id, name, nic, phone, email));
            reloadFromDatabase();
            clearCustomerForm();
        });

        btnUpdate.addActionListener(e -> {
            int row = tblCustomers.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a customer from the table first.");
                return;
            }
            String id = txtCustId.getText().trim().toUpperCase();
            String name = txtCustName.getText().trim();
            String nic = txtNic.getText().trim().toUpperCase();
            String phone = txtPhone.getText().trim();
            String email = txtEmail.getText().trim();

            if (!validateSriLankanCustomer(id, name, nic, phone, email, row)) {
                return;
            }
            Customer c = customerList.get(row);
            c.setName(name);
            c.setNic(nic);
            c.setPhone(phone);
            c.setEmail(email);
            DatabaseHelper.updateCustomer(c);
            reloadFromDatabase();
            clearCustomerForm();
        });

        btnDelete.addActionListener(e -> {
            int row = tblCustomers.getSelectedRow();
            if (row >= 0) {
                DatabaseHelper.deleteCustomer(customerList.get(row).getCustId());
                reloadFromDatabase();
                clearCustomerForm();
            }
        });

        btnClear.addActionListener(e -> clearCustomerForm());

        panel.add(form, BorderLayout.WEST);
        panel.add(wrapTableCard("Registered Customers", tblCustomers), BorderLayout.CENTER);
        return panel;
    }

    private boolean validateSriLankanCustomer(String id, String name, String nic, String phone, String email, int ignoreRow) {
        if (id.isEmpty() || name.isEmpty() || nic.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All customer fields are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (cmbNicType.getSelectedIndex() == 0) {
            if (!nic.matches("\\d{9}V")) {
                JOptionPane.showMessageDialog(this, "Old Sri Lankan NIC must be 9 digits ending with 'V' (e.g., 991234567V).", "Invalid NIC", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } else {
            if (!nic.matches("\\d{12}")) {
                JOptionPane.showMessageDialog(this, "New Sri Lankan NIC must be exactly 12 digits (e.g., 200156789123).", "Invalid NIC", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        if (!phone.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Phone number must contain exactly 10 digits (e.g., 0771234567).", "Invalid Phone Number", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "Enter a valid email address (e.g., name@gmail.com).", "Invalid Email", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        for (int i = 0; i < customerList.size(); i++) {
            if (i == ignoreRow) continue;
            Customer existing = customerList.get(i);
            if (existing.getCustId().equalsIgnoreCase(id)) {
                JOptionPane.showMessageDialog(this, "Customer ID already exists!", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (existing.getNic().equalsIgnoreCase(nic)) {
                JOptionPane.showMessageDialog(this, "A customer with this NIC is already registered!", "Duplicate NIC", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        return true;
    }

    private void clearCustomerForm() {
        txtCustId.setText("");
        txtCustName.setText("");
        cmbNicType.setSelectedIndex(0);
        txtNic.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        tblCustomers.clearSelection();
    }

    // ==================== TAB 3: RENT & RETURN + LIVE INCOME BANNER ====================
    private JPanel createRentalsTab() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(new Color(241, 245, 249));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel form = createFormCard("Rental Checkout & Return");
        cmbSelectCustomer = new JComboBox<>();
        cmbAvailableVehicle = new JComboBox<>();
        txtRentalDays = new JTextField();

        addFormField(form, "Select Customer", cmbSelectCustomer);
        addFormField(form, "Available Vehicle", cmbAvailableVehicle);
        addFormField(form, "Rental Days", txtRentalDays);

        lblTotalFee = new JLabel("Total Fee: Rs. 0.00", SwingConstants.CENTER);
        lblTotalFee.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTotalFee.setForeground(new Color(30, 58, 138));
        lblTotalFee.setOpaque(true);
        lblTotalFee.setBackground(new Color(239, 246, 255));
        lblTotalFee.setBorder(BorderFactory.createLineBorder(new Color(147, 197, 253)));
        lblTotalFee.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        lblTotalFee.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(Box.createVerticalStrut(8));
        form.add(lblTotalFee);
        form.add(Box.createVerticalStrut(12));

        JButton btnCalculate = new JButton("Calculate Fee");
        JButton btnRent = styleButton("Confirm Rent", new Color(22, 163, 74), Color.WHITE);
        JButton btnReturn = styleButton("Return Selected Vehicle", new Color(37, 99, 235), Color.WHITE);

        JPanel topBtns = new JPanel(new GridLayout(1, 2, 8, 0));
        topBtns.setBackground(Color.WHITE);
        topBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        topBtns.setAlignmentX(Component.LEFT_ALIGNMENT);
        topBtns.add(btnCalculate);
        topBtns.add(btnRent);

        btnReturn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnReturn.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(topBtns);
        form.add(Box.createVerticalStrut(8));
        form.add(btnReturn);

        rentalTableModel = new DefaultTableModel(new String[]{"Rental ID", "Customer", "Vehicle", "Days", "Total Fee (Rs.)", "Status"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblRentals = new JTable(rentalTableModel);
        tblRentals.setRowHeight(28);

        btnCalculate.addActionListener(e -> calculateRentalPreview());
        btnRent.addActionListener(e -> confirmRental());
        btnReturn.addActionListener(e -> returnSelectedRental());

        // Right-side container: Live Income Summary Banner on top + Rentals Table below
        JPanel rightContainer = new JPanel(new BorderLayout(0, 14));
        rightContainer.setBackground(new Color(241, 245, 249));
        rightContainer.add(createIncomeSummaryBanner(), BorderLayout.NORTH);
        rightContainer.add(wrapTableCard("Active & Past Rentals", tblRentals), BorderLayout.CENTER);

        panel.add(form, BorderLayout.WEST);
        panel.add(rightContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createIncomeSummaryBanner() {
        JPanel banner = new JPanel(new GridLayout(1, 3, 12, 0));
        banner.setBackground(new Color(241, 245, 249));

        lblTotalIncome = new JLabel("Rs. 0.00");
        lblActiveRentals = new JLabel("0");
        lblCompletedRentals = new JLabel("0");

        banner.add(createStatCard("TOTAL RENTAL INCOME", lblTotalIncome, new Color(22, 163, 74)));
        banner.add(createStatCard("ACTIVE RENTALS", lblActiveRentals, new Color(37, 99, 235)));
        banner.add(createStatCard("RETURNED RENTALS", lblCompletedRentals, new Color(15, 23, 42)));
        return banner;
    }

    private JPanel createStatCard(String caption, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel lblCaption = new JLabel(caption);
        lblCaption.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblCaption.setForeground(new Color(100, 116, 139));
        lblCaption.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblCaption);
        card.add(Box.createVerticalStrut(4));
        card.add(valueLabel);
        return card;
    }

    private void refreshIncomeBanner() {
        double totalIncome = DatabaseHelper.getTotalIncome();
        long activeCount = rentalList.stream().filter(r -> r.getStatus().equals("Active")).count();
        long returnedCount = rentalList.stream().filter(r -> r.getStatus().equals("Returned")).count();

        lblTotalIncome.setText(String.format("Rs. %,.2f", totalIncome));
        lblActiveRentals.setText(String.valueOf(activeCount));
        lblCompletedRentals.setText(String.valueOf(returnedCount));
    }

    private void calculateRentalPreview() {
        try {
            Vehicle v = (Vehicle) cmbAvailableVehicle.getSelectedItem();
            int days = Integer.parseInt(txtRentalDays.getText().trim());
            if (v == null || days <= 0) {
                JOptionPane.showMessageDialog(this, "Select an available vehicle and enter positive days.");
                return;
            }
            double fee = v.calculateRentalFee(days);
            lblTotalFee.setText(String.format("Total Fee: Rs. %,.2f", fee));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid number of days!");
        }
    }

    private void confirmRental() {
        try {
            Customer c = (Customer) cmbSelectCustomer.getSelectedItem();
            Vehicle v = (Vehicle) cmbAvailableVehicle.getSelectedItem();
            int days = Integer.parseInt(txtRentalDays.getText().trim());

            if (c == null || v == null || days <= 0) {
                JOptionPane.showMessageDialog(this, "Select a customer, available vehicle, and valid days.");
                return;
            }
            String rentalId = "R-" + (501 + rentalList.size());
            Rental rental = new Rental(rentalId, c, v, days);
            DatabaseHelper.addRental(rental);

            txtRentalDays.setText("");
            lblTotalFee.setText("Total Fee: Rs. 0.00");
            reloadFromDatabase();
            JOptionPane.showMessageDialog(this, "Rental confirmed and saved to database! ID: " + rentalId);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid number of days!");
        }
    }

    private void returnSelectedRental() {
        int row = tblRentals.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Click an Active rental row in the table first.");
            return;
        }
        Rental r = rentalList.get(row);
        if (r.getStatus().equals("Returned")) {
            JOptionPane.showMessageDialog(this, "This vehicle is already returned.");
            return;
        }
        r.returnVehicle();
        DatabaseHelper.markRentalReturned(r);
        reloadFromDatabase();
        JOptionPane.showMessageDialog(this, "Vehicle returned and updated in database!");
    }

    // ==================== UI HELPERS & DATA SYNC ====================
    private JPanel createFormCard(String title) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(320, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(14, 18, 14, 18)
        ));
        JLabel header = new JLabel(title);
        header.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.setForeground(new Color(15, 23, 42));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(header);
        card.add(Box.createVerticalStrut(10));
        return card;
    }

    private void addFormField(JPanel form, String labelText, JComponent input) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(new Color(51, 65, 85));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(label);
        form.add(Box.createVerticalStrut(3));
        form.add(input);
        form.add(Box.createVerticalStrut(8));
    }

    private JPanel wrapTableCard(String title, JTable table) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(14, 18, 14, 18)
        ));
        JLabel header = new JLabel(title);
        header.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.setForeground(new Color(15, 23, 42));
        card.add(header, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JButton styleButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        return btn;
    }

    private void refreshAllTables() {
        vehicleTableModel.setRowCount(0);
        for (Vehicle v : vehicleList) {
            vehicleTableModel.addRow(new Object[]{v.getRegNo(), v.getType(), v.getBrand(), v.getDailyRate(), v.getStatus()});
        }
        customerTableModel.setRowCount(0);
        for (Customer c : customerList) {
            customerTableModel.addRow(new Object[]{c.getCustId(), c.getName(), c.getNic(), c.getPhone(), c.getEmail()});
        }
        rentalTableModel.setRowCount(0);
        for (Rental r : rentalList) {
            rentalTableModel.addRow(new Object[]{
                    r.getRentalId(), r.getCustomer().getName(), r.getVehicle().getRegNo(),
                    r.getDays(), String.format("%,.2f", r.getTotalFee()), r.getStatus()
            });
        }
    }

    private void refreshRentalDropdowns() {
        cmbSelectCustomer.removeAllItems();
        for (Customer c : customerList) {
            cmbSelectCustomer.addItem(c);
        }
        cmbAvailableVehicle.removeAllItems();
        for (Vehicle v : vehicleList) {
            if (v.getStatus().equals("Available")) {
                cmbAvailableVehicle.addItem(v);
            }
        }
    }
}