package application;

import java.sql.SQLException;
import java.util.ArrayList;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.paint.Color;

// Runnable: the work (SELECT from the database) that runs on a background thread.
public class LoadRegistrationsTask implements Runnable {

	private final RegistrationDao dao;
	private final TableView<Registration> table;
	private final Label statusLabel;

	public LoadRegistrationsTask(RegistrationDao dao, TableView<Registration> table, Label statusLabel) {
		this.dao = dao;
		this.table = table;
		this.statusLabel = statusLabel;
	}

	@Override
	public void run() {
		System.out.println(Thread.currentThread().getName() + " is loading the registrations...");
		try {
			ArrayList<Registration> registrations = dao.findAll();
			// JavaFX controls can only be changed on the JavaFX Application Thread.
			Platform.runLater(() -> {
				table.getItems().setAll(registrations);
				statusLabel.setTextFill(Color.GREEN);
				statusLabel.setText(registrations.size() + " registration(s) found.");
			});
		} catch (SQLException exception) {
			System.out.println(exception.getMessage());
			Platform.runLater(() -> {
				statusLabel.setTextFill(Color.RED);
				statusLabel.setText("Database error: " + exception.getMessage());
			});
		} catch (Exception exception) {
			System.out.println(exception.getMessage());
			Platform.runLater(() -> {
				statusLabel.setTextFill(Color.RED);
				statusLabel.setText("Unexpected error: " + exception.getMessage());
			});
		}
	}

}
