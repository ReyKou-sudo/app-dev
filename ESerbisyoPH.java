// Parent class for people in the system.
abstract class Person {
    private String firstName;
    private String lastName;
    private int age;
    private String gender;
    private String address;
    private String contactNumber;

    Person(String firstName, String lastName, int age,
           String gender, String address, String contactNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.gender = gender;
        this.address = address;
        this.contactNumber = contactNumber;
    }

    // Getters
    String getFirstName() { return firstName; }
    String getLastName() { return lastName; }
    int getAge() { return age; }
    String getGender() { return gender; }
    String getAddress() { return address; }
    String getContactNumber() { return contactNumber; }

    // Setters
    void setFirstName(String firstName) { this.firstName = firstName; }
    void setLastName(String lastName) { this.lastName = lastName; }
    void setAge(int age) { this.age = age; }
    void setGender(String gender) { this.gender = gender; }
    void setAddress(String address) { this.address = address; }
    void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    // Each child class provides its own person type.
    abstract String getPersonType();
}

// Resident inherits the common information from Person.
class Resident extends Person {
    private final String residentID;

    Resident(String id, String firstName, String lastName, int age,
             String gender, String address, String contactNumber) {
        super(firstName, lastName, age, gender, address, contactNumber);
        this.residentID = id;
    }

    String getResidentID() { return residentID; }

    // Polymorphism: implementation of the abstract method.
    @Override
    String getPersonType() {
        return "Resident";
    }

    // Updates the resident's details.
    void update(String firstName, String lastName, int age,
                String gender, String address, String contactNumber) {
        setFirstName(firstName);
        setLastName(lastName);
        setAge(age);
        setGender(gender);
        setAddress(address);
        setContactNumber(contactNumber);
    }
}

// Backend handles the resident records.
class ResidentBackend {
    private final ArrayList<Resident> residents = new ArrayList<>();

    // Adds a resident if the ID is valid and not already used.
    boolean addResident(Resident resident) {
        if (resident == null || resident.getResidentID() == null
                || resident.getResidentID().trim().isEmpty()) {
            return false;
        }

        if (searchResident(resident.getResidentID()) != null) {
            return false;
        }

        residents.add(resident);
        return true;
    }

    // Returns a copy so the original list cannot be changed directly.
    ArrayList<Resident> getResidents() {
        return new ArrayList<>(residents);
    }

    // Finds a resident using the Resident ID.
    Resident searchResident(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }

        for (Resident resident : residents) {
            if (resident.getResidentID().equalsIgnoreCase(id.trim())) {
                return resident;
            }
        }
        return null;
    }

    // Updates the details of an existing resident.
    boolean updateResident(String id, String firstName, String lastName, int age,
                           String gender, String address, String contact) {
        Resident resident = searchResident(id);

        if (resident == null) {
            return false;
        }

        resident.update(firstName, lastName, age, gender, address, contact);
        return true;
    }

    // Deletes a resident using the Resident ID.
    boolean deleteResident(String id) {
        Resident resident = searchResident(id);
        return resident != null && residents.remove(resident);
    }
}

// Frontend displays the registration form and resident table.
class ResidentsFrame extends JFrame {
    private final ResidentBackend backend = new ResidentBackend();

    private final JTextField txtID = new JTextField();
    private final JTextField txtFirstName = new JTextField();
    private final JTextField txtLastName = new JTextField();
    private final JTextField txtAge = new JTextField();
    private final JTextField txtAddress = new JTextField();
    private final JTextField txtContact = new JTextField();
    private final JTextField txtSearch = new JTextField(15);

    private final JComboBox<String> cmbGender = new JComboBox<>(
            new String[]{"Select Gender", "Male", "Female", "Others"});

    private final JTable tblResidents;
    private final DefaultTableModel model;

    ResidentsFrame() {
        setTitle("ESerbisyoPH - Residents Registration");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Heading
        JLabel heading = new JLabel(
                "RESIDENTS REGISTRATION SYSTEM", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(heading, BorderLayout.NORTH);

        // Resident information form
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Resident Information"));

        formPanel.add(new JLabel("Resident ID:"));
        formPanel.add(txtID);
        formPanel.add(new JLabel("First Name:"));
        formPanel.add(txtFirstName);
        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(txtLastName);
        formPanel.add(new JLabel("Age:"));
        formPanel.add(txtAge);
        formPanel.add(new JLabel("Gender:"));
        formPanel.add(cmbGender);
        formPanel.add(new JLabel("Address:"));
        formPanel.add(txtAddress);
        formPanel.add(new JLabel("Contact Number:"));
        formPanel.add(txtContact);

        // Resident action buttons
        JButton btnRegister = new JButton("Register");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnRegister);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        // Search controls
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");

        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search Resident ID:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(topPanel, BorderLayout.CENTER);
        centerPanel.add(searchPanel, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        // Table for registered residents
        String[] columns = {
            "Resident ID", "First Name", "Last Name",
            "Age", "Gender", "Address", "Contact Number"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblResidents = new JTable(model);
        tblResidents.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(tblResidents);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Registered Residents"));
        scrollPane.setPreferredSize(new Dimension(900, 200));
        add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        btnRegister.addActionListener(e -> registerResident());
        btnUpdate.addActionListener(e -> updateResident());
        btnDelete.addActionListener(e -> deleteResident());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> searchResident(txtSearch.getText()));
        btnShowAll.addActionListener(e -> displayResidents());

        // Selecting a table row fills the form.
        tblResidents.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int row = tblResidents.getSelectedRow();
            if (row == -1) {
                return;
            }

            txtID.setText(model.getValueAt(row, 0).toString());
            txtFirstName.setText(model.getValueAt(row, 1).toString());
            txtLastName.setText(model.getValueAt(row, 2).toString());
            txtAge.setText(model.getValueAt(row, 3).toString());
            cmbGender.setSelectedItem(model.getValueAt(row, 4).toString());
            txtAddress.setText(model.getValueAt(row, 5).toString());
            txtContact.setText(model.getValueAt(row, 6).toString());

            // Keep the ID unchanged while updating a selected resident.
            txtID.setEditable(false);
        });
    }

    // Checks the form before registering or updating.
    private boolean validateForm() {
        String id = txtID.getText().trim();
        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String ageText = txtAge.getText().trim();
        String address = txtAddress.getText().trim();
        String contact = txtContact.getText().trim();

        if (id.isEmpty() || firstName.isEmpty() || lastName.isEmpty()
                || ageText.isEmpty() || address.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return false;
        }

        if (!firstName.matches("[a-zA-Z .'-]+")
                || !lastName.matches("[a-zA-Z .'-]+")) {
            JOptionPane.showMessageDialog(this, "Please enter valid names.");
            return false;
        }

        try {
            int age = Integer.parseInt(ageText);
            if (age < 1 || age > 120) {
                JOptionPane.showMessageDialog(this, "Age must be between 1 and 120.");
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid age.");
            return false;
        }

        if (cmbGender.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Please select a gender.");
            return false;
        }

        if (!contact.matches("[0-9]{10,11}")) {
            JOptionPane.showMessageDialog(this,
                    "Contact number must contain 10 or 11 digits.");
            return false;
        }

        return true;
    }

    // Creates a Resident object using the form values.
    private Resident getFormResident() {
        return new Resident(
                txtID.getText().trim(),
                txtFirstName.getText().trim(),
                txtLastName.getText().trim(),
                Integer.parseInt(txtAge.getText().trim()),
                cmbGender.getSelectedItem().toString(),
                txtAddress.getText().trim(),
                txtContact.getText().trim()
        );
    }

    // Registers a new resident.
    private void registerResident() {
        if (!validateForm()) {
            return;
        }

        if (backend.addResident(getFormResident())) {
            JOptionPane.showMessageDialog(this, "Resident registered successfully!");
            displayResidents();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Resident ID already exists.");
        }
    }

    // Adds one resident to the table.
    private void addRow(Resident resident) {
        model.addRow(new Object[]{
            resident.getResidentID(),
            resident.getFirstName(),
            resident.getLastName(),
            resident.getAge(),
            resident.getGender(),
            resident.getAddress(),
            resident.getContactNumber()
        });
    }

    // Refreshes the table with all residents.
    private void displayResidents() {
        model.setRowCount(0);
        for (Resident resident : backend.getResidents()) {
            addRow(resident);
        }
    }

    // Searches for a resident by ID.
    private void searchResident(String id) {
        if (id == null || id.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Resident ID.");
            return;
        }

        Resident resident = backend.searchResident(id);
        model.setRowCount(0);

        if (resident != null) {
            addRow(resident);
        } else {
            JOptionPane.showMessageDialog(this, "Resident not found.");
            displayResidents();
        }
    }

    // Updates the selected resident.
    private void updateResident() {
        if (!validateForm()) {
            return;
        }

        Resident updatedResident = getFormResident();
        boolean updated = backend.updateResident(
                updatedResident.getResidentID(),
                updatedResident.getFirstName(),
                updatedResident.getLastName(),
                updatedResident.getAge(),
                updatedResident.getGender(),
                updatedResident.getAddress(),
                updatedResident.getContactNumber()
        );

        if (updated) {
            JOptionPane.showMessageDialog(this, "Resident updated successfully!");
            displayResidents();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Resident ID not found. Select a resident first.");
        }
    }

    // Deletes the resident entered or selected in the form.
    private void deleteResident() {
        String id = txtID.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a resident first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this resident?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (backend.deleteResident(id)) {
                JOptionPane.showMessageDialog(this, "Resident deleted successfully!");
                displayResidents();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Resident not found.");
            }
        }
    }

    // Clears the form and allows a new Resident ID to be entered.
    private void clearForm() {
        tblResidents.clearSelection();
        txtID.setEditable(true);

        txtID.setText("");
        txtFirstName.setText("");
        txtLastName.setText("");
        txtAge.setText("");
        txtAddress.setText("");
        txtContact.setText("");
        txtSearch.setText("");
        cmbGender.setSelectedIndex(0);

        txtID.requestFocus();
    }
}                 
