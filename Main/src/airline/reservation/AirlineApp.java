
package airline.reservation;
import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

// JavaFX GUI Application integrated with the OOP Airline Reservation System
public class AirlineApp extends Application {

    private Airline airline;
    private ObservableList<Flight> flightObservableList;
    private ObservableList<Booking> bookingObservableList;

    private TableView<Flight> flightTable;
    private TableView<Booking> bookingTable;
    private TextArea reportArea;

    @Override
    public void start(Stage primaryStage) {
        // 1. Initialize Backend & Seed Database
        airline = new Airline("EgyptAir");
        airline = new Airline("EgyptAir");
        java.io.File flightsFile = new java.io.File("flights.txt");
        if (!flightsFile.exists()){
            // Only create default data if the file truly does not exist
            FlightDatabase.populateDatabase(airline);
            FileManager.saveAll(airline);
        }
        else {
            FileManager.loadFlights(airline);
            FileManager.loadBookings(airline);
        }

        flightObservableList = FXCollections.observableArrayList(airline.getFlights());
        bookingObservableList = FXCollections.observableArrayList(airline.getBookings());

        // 2. Build Main TabPane Layout
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab flightsTab = new Tab("Flights & Booking", createFlightsAndBookingPane());
        Tab bookingsTab = new Tab("Manage Bookings", createBookingsManagementPane());
        Tab reportTab = new Tab("Revenue Report", createReportPane());

        // Refresh report whenever switching to report tab
        reportTab.setOnSelectionChanged(e -> {
            if (reportTab.isSelected() && reportArea != null) {
                reportArea.setText(airline.generateRevenueReport());
            }
        });

        tabPane.getTabs().addAll(flightsTab, bookingsTab, reportTab);

        Scene scene = new Scene(tabPane, 1080, 680);
        primaryStage.setTitle("EgyptAir - Airline Reservation System (CSE 331s/339s)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // =========================================================================
    // TAB 1: FLIGHTS TABLE, SEARCH, GENERIC SORT & BOOKING FORM
    // =========================================================================
    private BorderPane createFlightsAndBookingPane() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        // --- Top Bar: Search & Generic Sort Controls ---
        HBox topControls = new HBox(10);
        topControls.setAlignment(Pos.CENTER_LEFT);
        topControls.setPadding(new Insets(0, 0, 12, 0));

        TextField originField = new TextField();
        originField.setPromptText("Origin (e.g., Cairo)");
        originField.setPrefWidth(125);

        TextField destField = new TextField();
        destField.setPromptText("Destination (e.g., Dubai)");
        destField.setPrefWidth(135);

        Button searchBtn = new Button("Search");
        Button resetBtn = new Button("Show All");
        Button sortTimeBtn = new Button("Sort by Departure");
        Button sortPriceAscBtn = new Button("Sort Price (Low-High)");
        Button sortPriceDescBtn = new Button("Sort Price (High-Low)");

        searchBtn.setOnAction(e -> {
            String orig = originField.getText().trim();
            String dest = destField.getText().trim();
            if (orig.isEmpty() || dest.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Input Required", "Please enter both Origin and Destination.");
                return;
            }
            List<Flight> filtered = airline.searchFlights(orig, dest);
            flightObservableList.setAll(filtered);
        });

        resetBtn.setOnAction(e -> {
            originField.clear();
            destField.clear();
            flightObservableList.setAll(airline.getFlights());
        });

        sortTimeBtn.setOnAction(e -> {
            airline.sortFlightsByDeparture();
            flightObservableList.setAll(airline.getFlights());
        });

        sortPriceAscBtn.setOnAction(e -> {
            airline.sortFlightsByPrice();
            flightObservableList.setAll(airline.getFlights());
        });

        sortPriceDescBtn.setOnAction(e -> {
            airline.sortFlightsByPriceDescending();
            flightObservableList.setAll(airline.getFlights());
        });

        topControls.getChildren().addAll(
                new Label("Route:"), originField, destField, searchBtn, resetBtn,
                new Separator(javafx.geometry.Orientation.VERTICAL),
                sortTimeBtn, sortPriceAscBtn, sortPriceDescBtn
        );
        root.setTop(topControls);

        // --- Center: Flights TableView ---
        flightTable = new TableView<>(flightObservableList);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        TableColumn<Flight, String> colNum = new TableColumn<>("Flight #");
        colNum.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFlightNumber()));

        TableColumn<Flight, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFlightType()));

        TableColumn<Flight, String> colOrigin = new TableColumn<>("Origin");
        colOrigin.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrigin()));

        TableColumn<Flight, String> colDest = new TableColumn<>("Destination");
        colDest.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDestination()));

        TableColumn<Flight, String> colDep = new TableColumn<>("Departure");
        colDep.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDepartureTime().format(dtf)));

        TableColumn<Flight, Number> colPrice = new TableColumn<>("Base Price ($)");
        colPrice.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getBasePrice()));

        TableColumn<Flight, String> colSeats = new TableColumn<>("Seats Avail.");
        colSeats.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSeatAvailabilityText()));

        flightTable.getColumns().addAll(colNum, colType, colOrigin, colDest, colDep, colPrice, colSeats);
        flightTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        root.setCenter(flightTable);

        // --- Bottom: Booking Form ---
        VBox bookingBox = new VBox(10);
        bookingBox.setPadding(new Insets(15, 0, 0, 0));
        bookingBox.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1 0 0 0;");

        Label formTitle = new Label("Create New Ticket Booking (Select a Flight above first):");
        formTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        GridPane formGrid = new GridPane();
        formGrid.setHgap(12);
        formGrid.setVgap(10);

        TextField pIdField = new TextField();
        pIdField.setPromptText("e.g., P001");

        TextField pNameField = new TextField();
        pNameField.setPromptText("Passenger Full Name");

        TextField passportField = new TextField();
        passportField.setPromptText("Passport Number");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone Number");

        ComboBox<Seat> seatComboBox = new ComboBox<>();
        seatComboBox.setPromptText("Select Seat");
        seatComboBox.setPrefWidth(220);

        Label dynamicPriceLabel = new Label("Calculated Price: $0.00");
        dynamicPriceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a73e8; -fx-font-size: 13px;");

        Button bookBtn = new Button("Confirm Booking");
        bookBtn.setStyle("-fx-background-color: #1a73e8; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 18;");

        // Update Seat ComboBox when user selects a flight row
        flightTable.getSelectionModel().selectedItemProperty().addListener((obs, oldFlight, newFlight) -> {
            if (newFlight != null) {
                seatComboBox.setItems(FXCollections.observableArrayList(newFlight.getSeats()));
                dynamicPriceLabel.setText("Calculated Price: $0.00");
            }
        });

        // Update calculated price dynamically using Polymorphism when user picks a seat
        seatComboBox.setOnAction(e -> {
            Flight selectedFlight = flightTable.getSelectionModel().getSelectedItem();
            Seat selectedSeat = seatComboBox.getValue();
            if (selectedFlight != null && selectedSeat != null) {
                double finalPrice = selectedFlight.calculatePrice(selectedSeat.getSeatClass());
                dynamicPriceLabel.setText(String.format("Calculated Price: $%.2f", finalPrice));
            }
        });

        // Handle Booking Button Click with Exception Handling
        bookBtn.setOnAction(e -> {
            Flight selectedFlight = flightTable.getSelectionModel().getSelectedItem();
            Seat selectedSeat = seatComboBox.getValue();

            if (selectedFlight == null) {
                showAlert(Alert.AlertType.WARNING, "Selection Missing", "Please select a flight from the table.");
                return;
            }
            if (selectedSeat == null) {
                showAlert(Alert.AlertType.WARNING, "Selection Missing", "Please choose a seat.");
                return;
            }

            try {
                Passenger passenger = new Passenger(
                        pIdField.getText().trim(),
                        pNameField.getText().trim(),
                        passportField.getText().trim(),
                        phoneField.getText().trim()
                );

                Booking newBooking = airline.createBooking(passenger, selectedFlight, selectedSeat);

                // Refresh UI tables and dropdown
                flightTable.refresh();
                bookingObservableList.setAll(airline.getBookings());
                seatComboBox.setItems(FXCollections.observableArrayList(selectedFlight.getSeats()));

                // Clear input fields
                pIdField.clear();
                pNameField.clear();
                passportField.clear();
                phoneField.clear();
                dynamicPriceLabel.setText("Calculated Price: $0.00");

                showAlert(Alert.AlertType.INFORMATION, "Booking Confirmed!", newBooking.getBookingSummary());

            } catch (BookingException | IllegalArgumentException | IllegalStateException ex) {
                showAlert(Alert.AlertType.ERROR, "Booking Failed", ex.getMessage());
            }
        });

        formGrid.addRow(0, new Label("Passenger ID:"), pIdField, new Label("Full Name:"), pNameField, new Label("Select Seat:"), seatComboBox);
        formGrid.addRow(1, new Label("Passport #:"), passportField, new Label("Phone:"), phoneField, dynamicPriceLabel, bookBtn);

        bookingBox.getChildren().addAll(formTitle, formGrid);
        root.setBottom(bookingBox);

        return root;
    }

    // =========================================================================
    // TAB 2: MANAGE & CANCEL BOOKINGS
    // =========================================================================
    private BorderPane createBookingsManagementPane() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        bookingTable = new TableView<>(bookingObservableList);

        TableColumn<Booking, String> colBId = new TableColumn<>("Booking ID");
        colBId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBookingId()));

        TableColumn<Booking, String> colPass = new TableColumn<>("Passenger");
        colPass.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPassenger().getName()));

        TableColumn<Booking, String> colFlt = new TableColumn<>("Flight #");
        colFlt.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFlight().getFlightNumber()));

        TableColumn<Booking, String> colSeat = new TableColumn<>("Seat");
        colSeat.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSeat().toString()));

        TableColumn<Booking, Number> colTotal = new TableColumn<>("Total Price ($)");
        colTotal.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getTotalPrice()));

        TableColumn<Booking, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus().toString()));

        bookingTable.getColumns().addAll(colBId, colPass, colFlt, colSeat, colTotal, colStatus);
        bookingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        root.setCenter(bookingTable);

        HBox bottomActions = new HBox(12);
        bottomActions.setPadding(new Insets(15, 0, 0, 0));
        bottomActions.setAlignment(Pos.CENTER_RIGHT);

        Button viewSummaryBtn = new Button("View Ticket Summary");
        Button cancelBookingBtn = new Button("Cancel Selected Booking");
        cancelBookingBtn.setStyle("-fx-background-color: #d93025; -fx-text-fill: white; -fx-font-weight: bold;");

        viewSummaryBtn.setOnAction(e -> {
            Booking selected = bookingTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a booking to view.");
                return;
            }
            showAlert(Alert.AlertType.INFORMATION, "Ticket Details", selected.getBookingSummary());
        });

        cancelBookingBtn.setOnAction(e -> {
            Booking selected = bookingTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a booking to cancel.");
                return;
            }
            try {
                airline.cancelBooking(selected.getBookingId());
                bookingTable.refresh();
                flightTable.refresh();
                showAlert(Alert.AlertType.INFORMATION, "Cancelled", "Booking " + selected.getBookingId() + " cancelled and seat released.");
            } catch (BookingException ex) {
                showAlert(Alert.AlertType.ERROR, "Cancellation Error", ex.getMessage());
            }
        });

        bottomActions.getChildren().addAll(viewSummaryBtn, cancelBookingBtn);
        root.setBottom(bottomActions);

        return root;
    }

    // =========================================================================
    // TAB 3: REVENUE & OPERATIONS REPORT
    // =========================================================================
    private VBox createReportPane() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(20));

        Label title = new Label("Airline Financial & Operations Summary");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        reportArea = new TextArea(airline.generateRevenueReport());
        reportArea.setEditable(false);
        reportArea.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 14px;");
        reportArea.setPrefHeight(250);

        Button refreshBtn = new Button("Refresh Report");
        refreshBtn.setOnAction(e -> reportArea.setText(airline.generateRevenueReport()));

        box.getChildren().addAll(title, reportArea, refreshBtn);
        return box;
    }

    // Helper method for displaying clean popup alerts
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
