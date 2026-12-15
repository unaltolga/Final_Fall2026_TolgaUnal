package application;

import java.sql.SQLException;
import java.time.LocalDate;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class Main extends Application {

	private final RegistrationDao dao = new RegistrationDao();

	private final TextField studentIdField = new TextField();
	private final TextField studentNameField = new TextField();
	private final TextField courseCodeField = new TextField();
	private final TextField courseNameField = new TextField();
	private final ComboBox<String> semesterComboBox = new ComboBox<>();
	private final DatePicker registrationDatePicker = new DatePicker();
	private final TableView<Registration> table = new TableView<>();
	private final Label statusLabel = new Label("Ready");

	@Override
	public void start(Stage primaryStage) {
		try {
			// BorderPane is the main layout: top = title, center = form and table, bottom = status label.
			BorderPane root = new BorderPane();
			root.setPadding(new Insets(15, 15, 15, 15));

			Text title = new Text("Student Course Registration System");
			title.setFont(Font.font("Tahoma", FontWeight.BOLD, 22));
			root.setTop(title);

			// GridPane arranges the registration form.
			GridPane grid = new GridPane();
			grid.setHgap(10);
			grid.setVgap(10);
			grid.setPadding(new Insets(15, 0, 15, 0));

			grid.add(new Label("Student ID:"), 0, 0);
			grid.add(studentIdField, 1, 0);
			grid.add(new Label("Student Name:"), 0, 1);
			grid.add(studentNameField, 1, 1);
			grid.add(new Label("Course Code:"), 0, 2);
			grid.add(courseCodeField, 1, 2);

			grid.add(new Label("Course Name:"), 2, 0);
			grid.add(courseNameField, 3, 0);

			semesterComboBox.getItems().addAll("Fall 2026", "Winter 2027", "Summer 2027");
			semesterComboBox.setPromptText("Select a semester");
			grid.add(new Label("Semester:"), 2, 1);
			grid.add(semesterComboBox, 3, 1);

			// The date can only be picked from the calendar, so a wrong date format cannot be typed.
			registrationDatePicker.setEditable(false);
			grid.add(new Label("Registration Date:"), 2, 2);
			grid.add(registrationDatePicker, 3, 2);

			Button registerButton = new Button("Register Student");
			registerButton.setOnAction(e -> registerStudent());

			Button viewButton = new Button("View Registrations");
			viewButton.setOnAction(e -> viewRegistrations());

			Button clearButton = new Button("Clear");
			clearButton.setOnAction(e -> clearForm());

			grid.add(new HBox(10, registerButton, viewButton, clearButton), 1, 3, 3, 1);

			// The second value must match the getter: "studentId" -> getStudentId()
			addColumn("Registration ID", "registrationId", 110);
			addColumn("Student ID", "studentId", 90);
			addColumn("Student Name", "studentName", 140);
			addColumn("Course Code", "courseCode", 100);
			addColumn("Course Name", "courseName", 200);
			addColumn("Semester", "semester", 100);
			addColumn("Registration Date", "registrationDate", 130);
			table.setPrefHeight(260);

			root.setCenter(new VBox(10, grid, table));

			BorderPane.setMargin(statusLabel, new Insets(10, 0, 0, 0));
			root.setBottom(statusLabel);

			Scene scene = new Scene(root, 920, 580);
			scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
			primaryStage.setTitle("Student Course Registration System");
			primaryStage.setScene(scene);
			primaryStage.show();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void registerStudent() {
		try {
			Registration registration = readForm();
			dao.insert(registration);
			showMessage("Registration successful! Student " + registration.getStudentId()
					+ " has been registered for " + registration.getCourseCode() + ".", Color.GREEN);
			clearForm();
		} catch (IllegalArgumentException exception) {
			showMessage(exception.getMessage(), Color.RED);
		} catch (SQLException exception) {
			System.out.println(exception.getMessage());
			showMessage("Database error: " + exception.getMessage(), Color.RED);
		} catch (Exception exception) {
			System.out.println(exception.getMessage());
			showMessage("Unexpected error: " + exception.getMessage(), Color.RED);
		}
	}

	private void viewRegistrations() {
		showMessage("Loading registrations...", Color.BLACK);
		// The SELECT runs on a new background thread, so the window does not freeze.
		Thread thread = new Thread(new LoadRegistrationsTask(dao, table, statusLabel));
		thread.start();
	}

	// Checks the form and throws IllegalArgumentException if something is missing or wrong.
	private Registration readForm() {
		String studentId = studentIdField.getText().trim();
		String studentName = studentNameField.getText().trim();
		String courseCode = courseCodeField.getText().trim();
		String courseName = courseNameField.getText().trim();
		String semester = semesterComboBox.getValue();
		LocalDate registrationDate = registrationDatePicker.getValue();

		checkText(studentId, "Student ID", 20);
		checkText(studentName, "Student Name", 100);
		checkText(courseCode, "Course Code", 20);
		checkText(courseName, "Course Name", 100);

		if (semester == null) {
			throw new IllegalArgumentException("Please select a semester.");
		}
		if (registrationDate == null) {
			throw new IllegalArgumentException("Please select a registration date.");
		}
		if (registrationDate.isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("Registration date cannot be in the future.");
		}

		return new Registration(0, studentId, studentName, courseCode, courseName, semester, registrationDate);
	}

	// maxLength is the size of the column in the database, for example VARCHAR(20).
	private void checkText(String value, String fieldName, int maxLength) {
		if (value.isEmpty()) {
			throw new IllegalArgumentException(fieldName + " is required.");
		}
		if (value.length() > maxLength) {
			throw new IllegalArgumentException(fieldName + " can have at most " + maxLength + " characters.");
		}
	}

	private void clearForm() {
		studentIdField.clear();
		studentNameField.clear();
		courseCodeField.clear();
		courseNameField.clear();
		semesterComboBox.setValue(null);
		registrationDatePicker.setValue(null);
	}

	private void showMessage(String message, Color color) {
		statusLabel.setTextFill(color);
		statusLabel.setText(message);
	}

	private void addColumn(String title, String property, double width) {
		TableColumn<Registration, Object> column = new TableColumn<>(title);
		column.setCellValueFactory(new PropertyValueFactory<>(property));
		column.setPrefWidth(width);
		table.getColumns().add(column);
	}

	public static void main(String[] args) {
		launch(args);
	}

}
