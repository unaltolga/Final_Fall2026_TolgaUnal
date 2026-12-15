package application;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// DAO (Data Access Object): all SQL of the application is in this class.
public class RegistrationDao {

	// INSERT: saves a new registration.
	public void insert(Registration registration) throws SQLException {
		String query = "INSERT INTO registrations(student_id, student_name, course_code, course_name, semester, "
				+ "registration_date) VALUES(?, ?, ?, ?, ?, ?)";
		// try-with-resources closes the statement and the connection automatically.
		// The ? values are set with PreparedStatement, user input is never added to the SQL text.
		try (Connection connection = Database.getDBConnection();
				PreparedStatement statement = connection.prepareStatement(query)) {
			statement.setString(1, registration.getStudentId());
			statement.setString(2, registration.getStudentName());
			statement.setString(3, registration.getCourseCode());
			statement.setString(4, registration.getCourseName());
			statement.setString(5, registration.getSemester());
			statement.setDate(6, Date.valueOf(registration.getRegistrationDate()));
			statement.executeUpdate();
		}
	}

	// SELECT: returns all registrations.
	public ArrayList<Registration> findAll() throws SQLException {
		String query = "SELECT * FROM registrations ORDER BY registration_id";
		ArrayList<Registration> registrations = new ArrayList<>();
		try (Connection connection = Database.getDBConnection();
				PreparedStatement statement = connection.prepareStatement(query);
				ResultSet resultSet = statement.executeQuery()) {
			while (resultSet.next()) {
				registrations.add(new Registration(resultSet.getInt("registration_id"),
						resultSet.getString("student_id"), resultSet.getString("student_name"),
						resultSet.getString("course_code"), resultSet.getString("course_name"),
						resultSet.getString("semester"), resultSet.getDate("registration_date").toLocalDate()));
			}
		}
		return registrations;
	}

}
