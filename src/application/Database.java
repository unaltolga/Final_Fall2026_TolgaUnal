package application;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Database {

	private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
	private static final String DB_CONNECTION = "jdbc:mysql://localhost:3306/college_registration";
	private static final String DB_USER = "root";
	// The password is not written in the code: it is read from db.properties,
	// which is ignored by git, so it is never pushed to GitHub.
	private static final String DB_PASSWORD = loadPassword();

	private Database() {

	}

	public static Connection getDBConnection() throws SQLException {
		try {
			Class.forName(DB_DRIVER);
		} catch (ClassNotFoundException exception) {
			System.out.println(exception.getMessage());
		}

		return DriverManager.getConnection(DB_CONNECTION, DB_USER, DB_PASSWORD);
	}

	private static String loadPassword() {
		Properties properties = new Properties();
		try (InputStream input = new FileInputStream("db.properties")) {
			properties.load(input);
		} catch (IOException exception) {
			System.out.println("db.properties not found: copy db.properties.example to db.properties "
					+ "and enter your MySQL password.");
		}
		return properties.getProperty("db.password", "");
	}

}
