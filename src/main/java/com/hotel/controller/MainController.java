package com.hotel.controller;

import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.model.Room;
import com.hotel.service.HotelService;
import com.hotel.util.FileStorage;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainController {

    private HotelService service;
    private BorderPane root;
    private StackPane contentArea;

    // Color palette
    private static final String PRIMARY    = "#1a1a2e";
    private static final String SECONDARY  = "#16213e";
    private static final String ACCENT     = "#0f3460";
    private static final String GOLD       = "#e94560";
    private static final String LIGHT_GOLD = "#f5a623";
    private static final String TEXT_LIGHT = "#ecf0f1";
    private static final String TEXT_MUTED = "#95a5a6";
    private static final String SUCCESS    = "#27ae60";
    private static final String WARNING    = "#f39c12";
    private static final String DANGER     = "#e74c3c";
    private static final String CARD_BG    = "#0d1b2a";

    public MainController() {
        service = new HotelService();
    }

    public Scene buildMainScene(Stage stage) {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + PRIMARY + ";");

        // Sidebar
        VBox sidebar = buildSidebar();
        sidebar.setPrefWidth(220);
        root.setLeft(sidebar);

        // Top header
        HBox header = buildHeader(stage);
        root.setTop(header);

        // Content area
        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: " + SECONDARY + ";");
        contentArea.setPadding(new Insets(20));
        root.setCenter(contentArea);

        showDashboard();
        return new Scene(root, 1200, 750);
    }

    // =================== SIDEBAR ===================
    private VBox buildSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.setStyle("-fx-background-color: " + PRIMARY + "; -fx-border-color: " + ACCENT + "; -fx-border-width: 0 2 0 0;");
        sidebar.setPadding(new Insets(0, 0, 20, 0));

        // Logo
        VBox logo = new VBox(4);
        logo.setAlignment(Pos.CENTER);
        logo.setPadding(new Insets(25, 10, 20, 10));
        logo.setStyle("-fx-background-color: " + ACCENT + ";");

        Label hotelIcon = new Label("🏨");
        hotelIcon.setFont(Font.font(36));
        Label hotelName = new Label("GRAND AZURE");
        hotelName.setStyle("-fx-text-fill: " + LIGHT_GOLD + "; -fx-font-weight: bold; -fx-font-size: 14px;");
        Label subTitle = new Label("Hotel Management");
        subTitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 10px;");
        logo.getChildren().addAll(hotelIcon, hotelName, subTitle);

        // Nav buttons
        String[] labels  = {"Dashboard","Rooms","New Booking","Bookings","Check-In/Out","Billing","Guests"};
        String[] icons   = {"📊","🛏","📝","📋","🔑","💰","👥"};

        VBox nav = new VBox(3);
        nav.setPadding(new Insets(10, 8, 0, 8));

        for (int i = 0; i < labels.length; i++) {
            Button btn = createNavButton(icons[i], labels[i]);
            final String label = labels[i];
            btn.setOnAction(e -> navigate(label));
            nav.getChildren().add(btn);
        }

        Label versionLabel = new Label("v1.0.0 | © 2024");
        versionLabel.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 9px;");
        VBox.setVgrow(nav, Priority.ALWAYS);

        sidebar.getChildren().addAll(logo, nav, versionLabel);
        VBox.setMargin(versionLabel, new Insets(10, 0, 0, 14));
        return sidebar;
    }

    private Button createNavButton(String icon, String text) {
        Button btn = new Button(icon + "  " + text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(11, 15, 11, 15));
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + TEXT_LIGHT +
                "; -fx-font-size: 13px; -fx-cursor: hand; -fx-background-radius: 8;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: " + ACCENT + "; -fx-text-fill: " +
                LIGHT_GOLD + "; -fx-font-size: 13px; -fx-cursor: hand; -fx-background-radius: 8;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: " +
                TEXT_LIGHT + "; -fx-font-size: 13px; -fx-cursor: hand; -fx-background-radius: 8;"));
        return btn;
    }

    // =================== HEADER ===================
    private HBox buildHeader(Stage stage) {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 25, 12, 25));
        header.setStyle("-fx-background-color: " + ACCENT + ";");
        header.setSpacing(15);

        Label title = new Label("Grand Azure Hotel Management System");
        title.setStyle("-fx-text-fill: " + TEXT_LIGHT + "; -fx-font-size: 18px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label dateLabel = new Label("📅 " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        dateLabel.setStyle("-fx-text-fill: " + LIGHT_GOLD + "; -fx-font-size: 12px;");

        header.getChildren().addAll(title, spacer, dateLabel);
        return header;
    }

    // =================== NAVIGATION ===================
    private void navigate(String page) {
        contentArea.getChildren().clear();
        switch (page) {
            case "Dashboard"  -> showDashboard();
            case "Rooms"      -> showRoomsPanel();
            case "New Booking"-> showBookingForm();
            case "Bookings"   -> showBookingsPanel();
            case "Check-In/Out" -> showCheckInOut();
            case "Billing"    -> showBillingPanel();
            case "Guests"     -> showGuestsPanel();
        }
    }

    // =================== DASHBOARD ===================
    private void showDashboard() {
        ScrollPane sp = new ScrollPane();
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(10));

        Label heading = sectionTitle("📊  Dashboard Overview");

        // Stat cards row
        HBox statsRow = new HBox(15);
        statsRow.getChildren().addAll(
            statCard("🛏  Total Rooms",    String.valueOf(service.getAllRooms().size()),    ACCENT),
            statCard("✅  Available",       String.valueOf(service.countAvailableRooms()),  SUCCESS),
            statCard("🔒  Occupied",        String.valueOf(service.countOccupiedRooms()),   DANGER),
            statCard("💰  Revenue (Paid)",  String.format("Rs.%.0f", service.getTotalRevenue()), LIGHT_GOLD)
        );
        for (javafx.scene.Node n : statsRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // Charts row
        HBox chartsRow = new HBox(15);
        PieChart roomStatusChart = buildRoomStatusChart();
        BarChart<String,Number> revenueChart = buildRevenueChart();
        VBox chartCard1 = chartCard("Room Status", roomStatusChart);
        VBox chartCard2 = chartCard("Booking Activity", revenueChart);
        HBox.setHgrow(chartCard1, Priority.ALWAYS);
        HBox.setHgrow(chartCard2, Priority.ALWAYS);
        chartsRow.getChildren().addAll(chartCard1, chartCard2);

        // Recent bookings
        VBox recentBox = new VBox(10);
        recentBox.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 12; -fx-padding: 18;");
        Label recentLabel = new Label("Recent Bookings");
        recentLabel.setStyle("-fx-text-fill: " + LIGHT_GOLD + "; -fx-font-size: 14px; -fx-font-weight: bold;");

        TableView<Booking> recentTable = new TableView<>();
        recentTable.setStyle("-fx-background-color: transparent; -fx-table-cell-border-color: transparent;");
        styleTable(recentTable);
        addBookingColumns(recentTable);
        ObservableList<Booking> recent = FXCollections.observableArrayList(service.getAllBookings());
        recentTable.setItems(recent);
        recentTable.setPrefHeight(200);

        recentBox.getChildren().addAll(recentLabel, recentTable);
        dashboard.getChildren().addAll(heading, statsRow, chartsRow, recentBox);
        sp.setContent(dashboard);
        contentArea.getChildren().add(sp);
    }

    private PieChart buildRoomStatusChart() {
        PieChart chart = new PieChart();
        long avail = service.countAvailableRooms();
        long occ   = service.countOccupiedRooms();
        long maint = service.getAllRooms().size() - avail - occ;
        chart.getData().addAll(
            new PieChart.Data("Available (" + avail + ")", avail),
            new PieChart.Data("Occupied ("  + occ  + ")", occ),
            new PieChart.Data("Maintenance ("+ maint +")", maint)
        );
        chart.setStyle("-fx-background-color: transparent;");
        chart.setLegendVisible(true);
        chart.setPrefHeight(220);
        return chart;
    }

    private BarChart<String,Number> buildRevenueChart() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis   = new NumberAxis();
        xAxis.setLabel("Room Type");
        yAxis.setLabel("Count");
        BarChart<String,Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setStyle("-fx-background-color: transparent;");
        chart.setPrefHeight(220);
        chart.setLegendVisible(false);

        XYChart.Series<String,Number> series = new XYChart.Series<>();
        series.setName("Rooms");
        for (Room.RoomType t : Room.RoomType.values()) {
            long count = service.getAllRooms().stream().filter(r -> r.getType() == t).count();
            series.getData().add(new XYChart.Data<>(t.name(), count));
        }
        chart.getData().add(series);
        return chart;
    }

    // =================== ROOMS ===================
    private void showRoomsPanel() {
        VBox panel = new VBox(15);

        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        Label heading = sectionTitle("🛏  Room Management");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = actionButton("+ Add Room", SUCCESS);
        ComboBox<String> filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All","SINGLE","DOUBLE","SUITE","DELUXE","AVAILABLE","OCCUPIED");
        filterBox.setValue("All");
        styleCombo(filterBox);

        topBar.getChildren().addAll(heading, spacer, filterBox, addBtn);

        // Rooms table
        TableView<Room> table = new TableView<>();
        styleTable(table);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Room,Integer> numCol   = new TableColumn<>("Room No");
        numCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        TableColumn<Room,String>  typeCol  = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType().name()));
        TableColumn<Room,Integer> floorCol = new TableColumn<>("Floor");
        floorCol.setCellValueFactory(new PropertyValueFactory<>("floor"));
        TableColumn<Room,Double>  priceCol = new TableColumn<>("Price/Night (Rs.)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("pricePerNight"));
        TableColumn<Room,String>  statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        TableColumn<Room,String>  amenCol  = new TableColumn<>("Amenities");
        amenCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAmenities()));
        TableColumn<Room,String>  descCol  = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(200);

        TableColumn<Room,Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new TableCell<>() {
            Button editBtn = smallButton("Edit", WARNING);
            Button delBtn  = smallButton("Delete", DANGER);
            HBox box = new HBox(5, editBtn, delBtn);
            {
                editBtn.setOnAction(e -> {
                    Room r = getTableView().getItems().get(getIndex());
                    showEditRoomDialog(r, table);
                });
                delBtn.setOnAction(e -> {
                    Room r = getTableView().getItems().get(getIndex());
                    if (confirm("Delete Room " + r.getRoomNumber() + "?")) {
                        service.deleteRoom(r.getRoomNumber());
                        table.setItems(FXCollections.observableArrayList(service.getAllRooms()));
                    }
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(numCol, typeCol, floorCol, priceCol, statusCol, amenCol, descCol, actionCol);
        table.setItems(FXCollections.observableArrayList(service.getAllRooms()));
        styleTableColumns(table);

        filterBox.setOnAction(e -> {
            String val = filterBox.getValue();
            if ("All".equals(val)) {
                table.setItems(FXCollections.observableArrayList(service.getAllRooms()));
            } else {
                try {
                    Room.RoomType t = Room.RoomType.valueOf(val);
                    table.setItems(FXCollections.observableArrayList(service.getRoomsByType(t)));
                } catch (Exception ex) {
                    if ("AVAILABLE".equals(val))
                        table.setItems(FXCollections.observableArrayList(service.getAvailableRooms()));
                    else
                        table.setItems(FXCollections.observableArrayList(service.getAllRooms().stream()
                            .filter(r -> r.getStatus().name().equals(val)).toList()));
                }
            }
        });

        addBtn.setOnAction(e -> showAddRoomDialog(table));
        panel.getChildren().addAll(topBar, table);
        ScrollPane sp = scrollPane(panel);
        contentArea.getChildren().add(sp);
    }

    private void showAddRoomDialog(TableView<Room> table) {
        Dialog<Room> dialog = createStyledDialog("Add New Room");
        GridPane grid = dialogGrid();

        TextField numField   = styledField("e.g. 305");
        ComboBox<Room.RoomType> typeBox = new ComboBox<>(FXCollections.observableArrayList(Room.RoomType.values()));
        typeBox.setValue(Room.RoomType.SINGLE); styleCombo(typeBox);
        TextField priceField  = styledField("e.g. 2500");
        TextField floorField  = styledField("e.g. 3");
        TextField descField   = styledField("Room description");
        CheckBox acBox = styledCheck("Air Conditioning");
        CheckBox wifiBox = styledCheck("WiFi");
        CheckBox tvBox = styledCheck("Television");
        acBox.setSelected(true); wifiBox.setSelected(true); tvBox.setSelected(true);

        int r = 0;
        grid.addRow(r++, dialogLabel("Room Number:"), numField);
        grid.addRow(r++, dialogLabel("Type:"),        typeBox);
        grid.addRow(r++, dialogLabel("Price/Night:"), priceField);
        grid.addRow(r++, dialogLabel("Floor:"),       floorField);
        grid.addRow(r++, dialogLabel("Description:"), descField);
        grid.addRow(r++, dialogLabel("Amenities:"),   new HBox(10, acBox, wifiBox, tvBox));

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        styleDialogButtons(dialog);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    Room room = new Room(
                        Integer.parseInt(numField.getText().trim()),
                        typeBox.getValue(),
                        Double.parseDouble(priceField.getText().trim()),
                        Integer.parseInt(floorField.getText().trim()),
                        descField.getText().trim()
                    );
                    room.setHasAC(acBox.isSelected());
                    room.setHasWifi(wifiBox.isSelected());
                    room.setHasTV(tvBox.isSelected());
                    return room;
                } catch (Exception e) {
                    showAlert("Error", "Please fill all fields correctly.");
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(room -> {
            service.addRoom(room);
            table.setItems(FXCollections.observableArrayList(service.getAllRooms()));
        });
    }

    private void showEditRoomDialog(Room room, TableView<Room> table) {
        Dialog<Room> dialog = createStyledDialog("Edit Room " + room.getRoomNumber());
        GridPane grid = dialogGrid();

        ComboBox<Room.RoomType> typeBox = new ComboBox<>(FXCollections.observableArrayList(Room.RoomType.values()));
        typeBox.setValue(room.getType()); styleCombo(typeBox);
        TextField priceField = styledField(String.valueOf(room.getPricePerNight()));
        TextField floorField = styledField(String.valueOf(room.getFloor()));
        TextField descField  = styledField(room.getDescription());
        ComboBox<Room.RoomStatus> statusBox = new ComboBox<>(FXCollections.observableArrayList(Room.RoomStatus.values()));
        statusBox.setValue(room.getStatus()); styleCombo(statusBox);

        int r = 0;
        grid.addRow(r++, dialogLabel("Type:"),       typeBox);
        grid.addRow(r++, dialogLabel("Price/Night:"),priceField);
        grid.addRow(r++, dialogLabel("Floor:"),      floorField);
        grid.addRow(r++, dialogLabel("Status:"),     statusBox);
        grid.addRow(r++, dialogLabel("Description:"),descField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        styleDialogButtons(dialog);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                room.setType(typeBox.getValue());
                room.setPricePerNight(Double.parseDouble(priceField.getText().trim()));
                room.setFloor(Integer.parseInt(floorField.getText().trim()));
                room.setStatus(statusBox.getValue());
                room.setDescription(descField.getText().trim());
                return room;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(r2 -> {
            service.updateRoom(r2);
            table.setItems(FXCollections.observableArrayList(service.getAllRooms()));
        });
    }

    // =================== BOOKING FORM ===================
    private void showBookingForm() {
        ScrollPane sp = new ScrollPane();
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox panel = new VBox(20);
        panel.setPadding(new Insets(10));

        Label heading = sectionTitle("📝  New Booking");

        // Guest section
        VBox guestCard = card("👤  Guest Information");
        GridPane guestGrid = new GridPane();
        guestGrid.setHgap(15); guestGrid.setVgap(12);
        guestGrid.setPadding(new Insets(10, 0, 0, 0));

        TextField nameField    = styledField("Full Name");
        TextField phoneField   = styledField("Phone Number");
        TextField emailField   = styledField("Email Address");
        TextField idField      = styledField("Aadhar / Passport No");
        TextField addressField = styledField("Address");

        guestGrid.addRow(0, formLabel("Name *"),  nameField,  formLabel("Phone *"), phoneField);
        guestGrid.addRow(1, formLabel("Email"),   emailField, formLabel("ID Proof *"), idField);
        guestGrid.addRow(2, formLabel("Address"), addressField);
        GridPane.setColumnSpan(addressField, 3);

        guestCard.getChildren().add(guestGrid);

        // Booking section
        VBox bookingCard = card("🛏  Room & Dates");
        GridPane bookingGrid = new GridPane();
        bookingGrid.setHgap(15); bookingGrid.setVgap(12);
        bookingGrid.setPadding(new Insets(10, 0, 0, 0));

        ComboBox<Room> roomBox = new ComboBox<>();
        roomBox.setItems(FXCollections.observableArrayList(service.getAvailableRooms()));
        roomBox.setPromptText("Select Room"); styleCombo(roomBox);
        roomBox.setPrefWidth(250);

        DatePicker checkInPicker  = styledDatePicker();
        DatePicker checkOutPicker = styledDatePicker();
        checkInPicker.setValue(LocalDate.now());
        checkOutPicker.setValue(LocalDate.now().plusDays(1));

        TextField advanceField   = styledField("Advance Amount (Rs.)");
        TextArea  requestsField  = new TextArea();
        requestsField.setPromptText("Special Requests...");
        requestsField.setPrefRowCount(3);
        requestsField.setStyle("-fx-background-color: #1a2744; -fx-text-fill: " + TEXT_LIGHT +
                "; -fx-prompt-text-fill: " + TEXT_MUTED + "; -fx-background-radius: 8; -fx-border-radius: 8;" +
                " -fx-border-color: " + ACCENT + "; -fx-border-width: 1;");

        Label totalLabel = new Label("Total: Rs. 0.00");
        totalLabel.setStyle("-fx-text-fill: " + LIGHT_GOLD + "; -fx-font-size: 16px; -fx-font-weight: bold;");

        Runnable calcTotal = () -> {
            Room sel = roomBox.getValue();
            LocalDate ci = checkInPicker.getValue();
            LocalDate co = checkOutPicker.getValue();
            if (sel != null && ci != null && co != null && co.isAfter(ci)) {
                long nights = java.time.temporal.ChronoUnit.DAYS.between(ci, co);
                double total = nights * sel.getPricePerNight();
                totalLabel.setText(String.format("Total: Rs. %.2f  (%d nights x Rs. %.0f)",
                        total, nights, sel.getPricePerNight()));
            }
        };
        roomBox.setOnAction(e -> calcTotal.run());
        checkInPicker.setOnAction(e -> calcTotal.run());
        checkOutPicker.setOnAction(e -> calcTotal.run());

        bookingGrid.addRow(0, formLabel("Room *"),      roomBox,      formLabel("Advance Paid"), advanceField);
        bookingGrid.addRow(1, formLabel("Check-In *"),  checkInPicker, formLabel("Check-Out *"), checkOutPicker);
        bookingGrid.addRow(2, formLabel("Requests"),    requestsField);
        GridPane.setColumnSpan(requestsField, 3);
        bookingCard.getChildren().addAll(bookingGrid, totalLabel);

        Button bookBtn = new Button("  CONFIRM BOOKING  ");
        bookBtn.setStyle("-fx-background-color: " + SUCCESS + "; -fx-text-fill: white; " +
                "-fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-cursor: hand; -fx-padding: 12 30;");
        bookBtn.setOnAction(e -> {
            if (nameField.getText().isEmpty() || phoneField.getText().isEmpty()
                    || idField.getText().isEmpty() || roomBox.getValue() == null
                    || checkInPicker.getValue() == null || checkOutPicker.getValue() == null) {
                showAlert("Missing Fields", "Please fill all required (*) fields.");
                return;
            }
            if (!checkOutPicker.getValue().isAfter(checkInPicker.getValue())) {
                showAlert("Date Error", "Check-out must be after check-in.");
                return;
            }
            String guestId = service.generateGuestId();
            Guest guest = new Guest(guestId, nameField.getText(), phoneField.getText(),
                    emailField.getText(), idField.getText(), addressField.getText());
            double advance = 0;
            try { advance = Double.parseDouble(advanceField.getText()); } catch (Exception ignored) {}
            Booking booking = service.createBooking(guest, roomBox.getValue(),
                    checkInPicker.getValue(), checkOutPicker.getValue(), advance, requestsField.getText());
            showBookingConfirmation(booking);
            navigate("Bookings");
        });

        HBox btnRow = new HBox(bookBtn);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        panel.getChildren().addAll(heading, guestCard, bookingCard, btnRow);
        sp.setContent(panel);
        contentArea.getChildren().add(sp);
    }

    private void showBookingConfirmation(Booking booking) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Booking Confirmed");
        alert.setHeaderText("Booking Created Successfully!");
        alert.setContentText(
            "Booking ID  : " + booking.getBookingId() + "\n" +
            "Guest       : " + booking.getGuest().getName() + "\n" +
            "Room        : " + booking.getRoom().getRoomNumber() + " (" + booking.getRoom().getType() + ")\n" +
            "Check-In    : " + booking.getCheckInDate() + "\n" +
            "Check-Out   : " + booking.getCheckOutDate() + "\n" +
            String.format("Total       : Rs. %.2f", booking.getTotalAmount())
        );
        alert.showAndWait();
    }

    // =================== BOOKINGS LIST ===================
    private void showBookingsPanel() {
        VBox panel = new VBox(15);

        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        Label heading = sectionTitle("📋  All Bookings");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        ComboBox<String> filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All","CONFIRMED","CHECKED_IN","CHECKED_OUT","CANCELLED");
        filterBox.setValue("All"); styleCombo(filterBox);
        topBar.getChildren().addAll(heading, spacer, filterBox);

        TableView<Booking> table = new TableView<>();
        styleTable(table);
        VBox.setVgrow(table, Priority.ALWAYS);
        addBookingColumns(table);

        TableColumn<Booking,Void> actionCol = new TableColumn<>("Actions");
        actionCol.setCellFactory(col -> new TableCell<>() {
            Button cancelBtn = smallButton("Cancel", DANGER);
            {
                cancelBtn.setOnAction(e -> {
                    Booking b = getTableView().getItems().get(getIndex());
                    if (confirm("Cancel booking " + b.getBookingId() + "?")) {
                        service.cancelBooking(b.getBookingId());
                        table.setItems(FXCollections.observableArrayList(service.getAllBookings()));
                    }
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : cancelBtn);
            }
        });
        table.getColumns().add(actionCol);
        table.setItems(FXCollections.observableArrayList(service.getAllBookings()));
        styleTableColumns(table);

        filterBox.setOnAction(e -> {
            String val = filterBox.getValue();
            if ("All".equals(val)) {
                table.setItems(FXCollections.observableArrayList(service.getAllBookings()));
            } else {
                Booking.BookingStatus st = Booking.BookingStatus.valueOf(val);
                table.setItems(FXCollections.observableArrayList(
                    service.getAllBookings().stream().filter(b -> b.getStatus() == st).toList()));
            }
        });

        panel.getChildren().addAll(topBar, table);
        contentArea.getChildren().add(scrollPane(panel));
    }

    private void addBookingColumns(TableView<Booking> table) {
        TableColumn<Booking,String> idCol  = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookingId()));
        TableColumn<Booking,String> guestCol = new TableColumn<>("Guest");
        guestCol.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getGuest() != null ? c.getValue().getGuest().getName() : ""));
        guestCol.setPrefWidth(140);
        TableColumn<Booking,String> roomCol  = new TableColumn<>("Room");
        roomCol.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getRoom() != null ? String.valueOf(c.getValue().getRoom().getRoomNumber()) : ""));
        TableColumn<Booking,String> ciCol  = new TableColumn<>("Check-In");
        ciCol.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getCheckInDate() != null ? c.getValue().getCheckInDate().toString() : ""));
        TableColumn<Booking,String> coCol  = new TableColumn<>("Check-Out");
        coCol.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getCheckOutDate() != null ? c.getValue().getCheckOutDate().toString() : ""));
        TableColumn<Booking,String> amtCol = new TableColumn<>("Amount (Rs.)");
        amtCol.setCellValueFactory(c -> new SimpleStringProperty(
            String.format("%.2f", c.getValue().getTotalAmount())));
        TableColumn<Booking,String> stCol  = new TableColumn<>("Status");
        stCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        stCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                String color = switch (s) {
                    case "CONFIRMED"   -> WARNING;
                    case "CHECKED_IN"  -> SUCCESS;
                    case "CHECKED_OUT" -> TEXT_MUTED;
                    case "CANCELLED"   -> DANGER;
                    default -> TEXT_LIGHT;
                };
                setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
            }
        });
        table.getColumns().addAll(idCol, guestCol, roomCol, ciCol, coCol, amtCol, stCol);
    }

    // =================== CHECK-IN / CHECK-OUT ===================
    private void showCheckInOut() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(10));

        Label heading = sectionTitle("🔑  Check-In / Check-Out");

        HBox cardsRow = new HBox(20);

        // Check-In card
        VBox ciCard = card("✅  Check-In Guest");
        ComboBox<Booking> ciBox = new ComboBox<>();
        ciBox.setItems(FXCollections.observableArrayList(
            service.getAllBookings().stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED).toList()));
        ciBox.setPromptText("Select Confirmed Booking"); styleCombo(ciBox);
        ciBox.setPrefWidth(300);
        Label ciInfo = new Label(""); ciInfo.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
        ciBox.setOnAction(e -> {
            Booking b = ciBox.getValue();
            if (b != null) ciInfo.setText("Guest: " + b.getGuest().getName() +
                " | Room: " + b.getRoom().getRoomNumber() + " | Date: " + b.getCheckInDate());
        });
        Button ciBtn = actionButton("Check In", SUCCESS);
        ciBtn.setOnAction(e -> {
            if (ciBox.getValue() == null) { showAlert("Error", "Select a booking."); return; }
            service.checkIn(ciBox.getValue().getBookingId());
            showInfo("Checked In", "Guest checked in successfully!");
            navigate("Check-In/Out");
        });
        ciCard.getChildren().addAll(ciBox, ciInfo, ciBtn);
        HBox.setHgrow(ciCard, Priority.ALWAYS);

        // Check-Out card
        VBox coCard = card("🚪  Check-Out Guest");
        ComboBox<Booking> coBox = new ComboBox<>();
        coBox.setItems(FXCollections.observableArrayList(
            service.getAllBookings().stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CHECKED_IN).toList()));
        coBox.setPromptText("Select Checked-In Booking"); styleCombo(coBox);
        coBox.setPrefWidth(300);
        Label coInfo = new Label(""); coInfo.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
        coBox.setOnAction(e -> {
            Booking b = coBox.getValue();
            if (b != null) coInfo.setText("Guest: " + b.getGuest().getName() +
                " | Room: " + b.getRoom().getRoomNumber() +
                String.format(" | Balance: Rs.%.2f", b.getBalance()));
        });
        Button coBtn = actionButton("Check Out & Generate Bill", DANGER);
        coBtn.setOnAction(e -> {
            if (coBox.getValue() == null) { showAlert("Error", "Select a booking."); return; }
            service.checkOut(coBox.getValue().getBookingId());
            showInfo("Checked Out", "Guest checked out. Bill saved to:\n" + FileStorage.getDataDirectory());
            navigate("Check-In/Out");
        });
        coCard.getChildren().addAll(coBox, coInfo, coBtn);
        HBox.setHgrow(coCard, Priority.ALWAYS);

        cardsRow.getChildren().addAll(ciCard, coCard);
        panel.getChildren().addAll(heading, cardsRow);
        contentArea.getChildren().add(scrollPane(panel));
    }

    // =================== BILLING ===================
    private void showBillingPanel() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(10));
        Label heading = sectionTitle("💰  Billing & Invoices");

        ComboBox<Booking> bookingBox = new ComboBox<>();
        bookingBox.setItems(FXCollections.observableArrayList(service.getAllBookings()));
        bookingBox.setPromptText("Select Booking for Invoice"); styleCombo(bookingBox);
        bookingBox.setPrefWidth(350);

        VBox billBox = new VBox(0);
        billBox.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-padding: 30; -fx-max-width: 500;");

        Button genBtn = actionButton("Generate Invoice", LIGHT_GOLD);
        genBtn.setOnAction(e -> {
            Booking b = bookingBox.getValue();
            if (b == null) { showAlert("Error", "Select a booking."); return; }
            showBillPreview(b, billBox);
        });

        Button saveBtn = actionButton("Save Bill to File", SUCCESS);
        saveBtn.setOnAction(e -> {
            Booking b = bookingBox.getValue();
            if (b == null) { showAlert("Error", "Select a booking."); return; }
            FileStorage.exportBillToText(b);
            showInfo("Saved", "Bill saved to:\n" + FileStorage.getDataDirectory());
        });

        HBox controls = new HBox(15, bookingBox, genBtn, saveBtn);
        controls.setAlignment(Pos.CENTER_LEFT);

        // Revenue summary
        VBox revCard = card("📈  Revenue Summary");
        long checkedOut = service.getAllBookings().stream()
            .filter(b -> b.getStatus() == Booking.BookingStatus.CHECKED_OUT).count();
        double rev = service.getTotalRevenue();
        double tax = rev * 0.12;
        Label r1 = billLine("Completed Stays", String.valueOf(checkedOut));
        Label r2 = billLine("Room Revenue",    String.format("Rs. %.2f", rev));
        Label r3 = billLine("GST Collected (12%)", String.format("Rs. %.2f", tax));
        Label r4 = billLine("Total Revenue",   String.format("Rs. %.2f", rev + tax));
        r4.setStyle("-fx-text-fill: " + LIGHT_GOLD + "; -fx-font-size: 15px; -fx-font-weight: bold;");
        revCard.getChildren().addAll(r1, r2, new Separator(), r3, r4);

        panel.getChildren().addAll(heading, controls, billBox, revCard);
        contentArea.getChildren().add(scrollPane(panel));
    }

    private void showBillPreview(Booking b, VBox billBox) {
        billBox.getChildren().clear();
        double tax = b.getTotalAmount() * 0.12;
        double grandTotal = b.getTotalAmount() + tax;

        Label title = new Label("GRAND AZURE HOTEL");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1a1a2e;");
        Label sub = new Label("123 Marina Drive, Coastal City | +91-9876543210");
        sub.setStyle("-fx-text-fill: #555; -fx-font-size: 11px;");
        Separator sep1 = new Separator();
        Label invoice = new Label("INVOICE");
        invoice.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #e94560;");

        billBox.getChildren().addAll(
            title, sub, sep1, invoice,
            billRowDark("Booking ID", b.getBookingId()),
            billRowDark("Guest Name", b.getGuest().getName()),
            billRowDark("Phone",      b.getGuest().getPhone()),
            billRowDark("Room",       b.getRoom().getRoomNumber() + " - " + b.getRoom().getType()),
            billRowDark("Check-In",   b.getCheckInDate().toString()),
            billRowDark("Check-Out",  b.getCheckOutDate().toString()),
            billRowDark("Nights",     String.valueOf(b.getNights())),
            new Separator(),
            billRowDark("Rate/Night",   String.format("Rs. %.2f", b.getRoom().getPricePerNight())),
            billRowDark("Sub-Total",    String.format("Rs. %.2f", b.getTotalAmount())),
            billRowDark("GST (12%)",    String.format("Rs. %.2f", tax)),
            billRowDark("TOTAL",        String.format("Rs. %.2f", grandTotal)),
            billRowDark("Advance Paid", String.format("Rs. %.2f", b.getAdvancePaid())),
            billRowDark("BALANCE DUE",  String.format("Rs. %.2f", grandTotal - b.getAdvancePaid())),
            new Separator(),
            new Label("Thank you for your stay!")
        );
    }

    private HBox billRowDark(String key, String val) {
        Label k = new Label(key); k.setPrefWidth(140);
        k.setStyle("-fx-text-fill: #333; -fx-font-size: 12px;");
        Label v = new Label(val);
        v.setStyle("-fx-text-fill: #111; -fx-font-size: 12px; -fx-font-weight: bold;");
        HBox row = new HBox(10, k, v);
        row.setPadding(new Insets(2, 0, 2, 0));
        return row;
    }

    // =================== GUESTS ===================
    private void showGuestsPanel() {
        VBox panel = new VBox(15);
        Label heading = sectionTitle("👥  Guest Directory");

        TableView<Guest> table = new TableView<>();
        styleTable(table); VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Guest,String> idCol   = col("Guest ID",  "guestId",  100);
        TableColumn<Guest,String> nameCol = col("Name",      "name",     160);
        TableColumn<Guest,String> phoneCol= col("Phone",     "phone",    130);
        TableColumn<Guest,String> emailCol= col("Email",     "email",    180);
        TableColumn<Guest,String> idPCol  = col("ID Proof",  "idProof",  150);
        TableColumn<Guest,String> addrCol = col("Address",   "address",  200);
        table.getColumns().addAll(idCol, nameCol, phoneCol, emailCol, idPCol, addrCol);
        table.setItems(FXCollections.observableArrayList(service.getAllGuests()));
        styleTableColumns(table);

        panel.getChildren().addAll(heading, table);
        contentArea.getChildren().add(scrollPane(panel));
    }

    // =================== HELPERS ===================
    private Label sectionTitle(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + TEXT_LIGHT + "; -fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 0 0 5 0;");
        return l;
    }

    private HBox statCard(String title, String value, String accent) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(18));
        card.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 12; -fx-border-color: " + accent + "; -fx-border-width: 0 0 0 4; -fx-border-radius: 0 12 12 0;");
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
        Label v = new Label(value);
        v.setStyle("-fx-text-fill: " + TEXT_LIGHT + "; -fx-font-size: 28px; -fx-font-weight: bold;");
        card.getChildren().addAll(t, v);
        HBox wrapper = new HBox(card);
        HBox.setHgrow(card, Priority.ALWAYS);
        return wrapper;
    }

    private VBox chartCard(String title, javafx.scene.Node chart) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 12;");
        Label l = new Label(title);
        l.setStyle("-fx-text-fill: " + LIGHT_GOLD + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        card.getChildren().addAll(l, chart);
        return card;
    }

    private VBox card(String title) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(18));
        card.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 12;");
        Label l = new Label(title);
        l.setStyle("-fx-text-fill: " + LIGHT_GOLD + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        card.getChildren().add(l);
        return card;
    }

    private Label formLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-min-width: 90;");
        return l;
    }

    private Label dialogLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + TEXT_LIGHT + "; -fx-font-size: 12px; -fx-min-width: 100;");
        return l;
    }

    private TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: #1a2744; -fx-text-fill: " + TEXT_LIGHT +
                "; -fx-prompt-text-fill: " + TEXT_MUTED +
                "; -fx-background-radius: 8; -fx-border-radius: 8;" +
                " -fx-border-color: " + ACCENT + "; -fx-border-width: 1; -fx-padding: 8 12;");
        tf.setPrefWidth(230);
        return tf;
    }

    private <T> void styleCombo(ComboBox<T> cb) {
        cb.setStyle("-fx-background-color: #1a2744; -fx-text-fill: " + TEXT_LIGHT +
                "; -fx-background-radius: 8; -fx-border-radius: 8;" +
                " -fx-border-color: " + ACCENT + "; -fx-border-width: 1;");
    }

    private DatePicker styledDatePicker() {
        DatePicker dp = new DatePicker();
        dp.setStyle("-fx-background-color: #1a2744; -fx-text-fill: " + TEXT_LIGHT + ";");
        return dp;
    }

    private CheckBox styledCheck(String text) {
        CheckBox cb = new CheckBox(text);
        cb.setStyle("-fx-text-fill: " + TEXT_LIGHT + ";");
        return cb;
    }

    private Button actionButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8; " +
                "-fx-cursor: hand; -fx-padding: 9 20;");
        return btn;
    }

    private Button smallButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                "-fx-font-size: 11px; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 4 10;");
        return btn;
    }

    private <T> void styleTable(TableView<T> table) {
        table.setStyle("-fx-background-color: " + CARD_BG + "; -fx-table-cell-border-color: " + ACCENT + ";" +
                "-fx-background-radius: 10;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private <T> void styleTableColumns(TableView<T> table) {
        for (TableColumn<T,?> col : table.getColumns()) {
            col.setStyle("-fx-background-color: " + ACCENT + "; -fx-text-fill: " + LIGHT_GOLD + "; -fx-font-weight: bold;");
        }
    }

    private <T> TableColumn<T,String> col(String header, String prop, int width) {
        TableColumn<T,String> c = new TableColumn<>(header);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(width);
        return c;
    }

    private Dialog<Room> createStyledDialog(String title) {
        Dialog<Room> d = new Dialog<>();
        d.setTitle(title);
        d.getDialogPane().setStyle("-fx-background-color: " + SECONDARY + ";");
        d.setHeaderText(null);
        return d;
    }

    private GridPane dialogGrid() {
        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(12);
        g.setPadding(new Insets(20));
        return g;
    }

    private void styleDialogButtons(Dialog<?> d) {
        Button okBtn = (Button) d.getDialogPane().lookupButton(ButtonType.OK);
        if (okBtn != null) okBtn.setStyle("-fx-background-color: " + SUCCESS + "; -fx-text-fill: white; -fx-font-weight: bold;");
        Button cancelBtn = (Button) d.getDialogPane().lookupButton(ButtonType.CANCEL);
        if (cancelBtn != null) cancelBtn.setStyle("-fx-background-color: " + DANGER + "; -fx-text-fill: white;");
    }

    private ScrollPane scrollPane(javafx.scene.Node content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        return sp;
    }

    private Label billLine(String key, String val) {
        Label l = new Label(key + ":  " + val);
        l.setStyle("-fx-text-fill: " + TEXT_LIGHT + "; -fx-font-size: 13px;");
        return l;
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setHeaderText(null); a.setContentText(msg);
        return a.showAndWait().filter(r -> r == ButtonType.OK).isPresent();
    }
}
