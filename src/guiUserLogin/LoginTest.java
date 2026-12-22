package guiUserLogin;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import database.Database;
import entityClasses.User;

class LoginTest {

	private static Database theDatabase = new Database();
	
	// Tests that logging in with the correct login information (and multiple roles) leads to the multipleRoleDispatch
	@Test
	void baseTest() {
		User testUser = new User("Tester123", "Gooper1234!", "", "", "", "", "", true, true, true);
		try {
			theDatabase.connectToDatabase();
			theDatabase.register(testUser);
        	}
        catch (SQLException e) {
            System.err.println("*** ERROR *** Database error trying to register a user: " + 
            		e.getMessage());
            e.printStackTrace();
            System.exit(0);
        }
		int testResult = ControllerUserLogin.login("Tester123", "Gooper1234!", theDatabase);
		if (testResult != 7) {
			theDatabase.removeUser("Tester123");
			fail();
		}
		theDatabase.removeUser("Tester123");
		assertEquals(1,1);
	}
	// Tests that a random valid input is recognized as not being in the database.
	@Test
	void randomValidTest() {
		User testUser = new User("Tester123", "Gooper1234!", "", "", "", "", "", true, true, true);
		try {
			theDatabase.connectToDatabase();
			theDatabase.register(testUser);
        	}
        catch (SQLException e) {
            System.err.println("*** ERROR *** Database error trying to register a user: " + 
            		e.getMessage());
            e.printStackTrace();
            System.exit(0);
        }
		int testResult = ControllerUserLogin.login("GxfDs3gB", "Mlfah$2yh6#", theDatabase);
		if (testResult != 1) {
			theDatabase.removeUser("Tester123");
			fail();
		}
		theDatabase.removeUser("Tester123");
		assertEquals(1,1);
	}
	
	// Tests that a random valid password is recognized as not being the correct password.
	@Test
	void randomValidPasswordTest() {
		User testUser = new User("Tester123", "Gooper1234!", "", "", "", "", "", true, true, true);
		try {
			theDatabase.connectToDatabase();
			theDatabase.register(testUser);
	       	}
	       catch (SQLException e) {
	           System.err.println("*** ERROR *** Database error trying to register a user: " + 
	           		e.getMessage());
	           e.printStackTrace();
	           System.exit(0);
	       }
		int testResult = ControllerUserLogin.login("Tester123", "Mlfah$2yh6#", theDatabase);
		if (testResult != 3) {
			theDatabase.removeUser("Tester123");
			fail();
		}
		theDatabase.removeUser("Tester123");
		assertEquals(1,1);
	}
	
	// Tests that an invalid username is rejected (even if somehow that is the actual username of the account)
	@Test
	void invalidUsernameTest() {
		User testUser = new User("1bcde", "Gooper1234!", "", "", "", "", "", true, true, true);
		try {
			theDatabase.connectToDatabase();
			theDatabase.register(testUser);
	       	}
	       catch (SQLException e) {
	           System.err.println("*** ERROR *** Database error trying to register a user: " + 
	           		e.getMessage());
	           e.printStackTrace();
	           System.exit(0);
	       }
		int testResult = ControllerUserLogin.login("1bcde", "Gooper1234!", theDatabase);
		if (testResult != 0) {
			theDatabase.removeUser("1bcde");
			fail();
		}
		theDatabase.removeUser("1bcde");
		assertEquals(1,1);
	}

	// Tests that an invalid password is rejected (even if somehow that is the actual password of the account)
	@Test
	void invalidPasswordTest() {
		User testUser = new User("Tester123", "abc123", "", "", "", "", "", true, true, true);
		try {
			theDatabase.connectToDatabase();
			theDatabase.register(testUser);
	       	}
	       catch (SQLException e) {
	           System.err.println("*** ERROR *** Database error trying to register a user: " + 
	           		e.getMessage());
	           e.printStackTrace();
	           System.exit(0);
	       }
		int testResult = ControllerUserLogin.login("Tester123", "abc123", theDatabase);
		if (testResult != 2) {
			theDatabase.removeUser("Tester123");
			fail();
		}
		theDatabase.removeUser("Tester123");
		assertEquals(1,1);
	}
	
	// Tests that a valid login with only one role (Admin) routes directly to correct home.
	@Test
	void adminTest() {
		User testUser = new User("Tester123", "Gooper1234!", "", "", "", "", "", true, false, false);
		try {
			theDatabase.connectToDatabase();
			theDatabase.register(testUser);
	       	}
	       catch (SQLException e) {
	           System.err.println("*** ERROR *** Database error trying to register a user: " + 
	           		e.getMessage());
	           e.printStackTrace();
	           System.exit(0);
	       }
		int testResult = ControllerUserLogin.login("Tester123", "Gooper1234!", theDatabase);
		if (testResult != 4) {
			theDatabase.removeUser("Tester123");
			fail();
		}
		theDatabase.removeUser("Tester123");
		assertEquals(1,1);
	}
	
	// Tests that a valid login with only one role (Student) routes directly to correct home.
	@Test
	void studentTest() {
		User testUser = new User("Tester123", "Gooper1234!", "", "", "", "", "", false, true, false);
		try {
			theDatabase.connectToDatabase();
			theDatabase.register(testUser);
	       	}
	       catch (SQLException e) {
	           System.err.println("*** ERROR *** Database error trying to register a user: " + 
	           		e.getMessage());
	           e.printStackTrace();
	           System.exit(0);
	       }
		int testResult = ControllerUserLogin.login("Tester123", "Gooper1234!", theDatabase);
		if (testResult != 5) {
			theDatabase.removeUser("Tester123");
			fail();
		}
		theDatabase.removeUser("Tester123");
		assertEquals(1,1);
	}
	
	// Tests that a valid login with only one role (Staff) routes directly to correct home.
	@Test
	void staffTest() {
		User testUser = new User("Tester123", "Gooper1234!", "", "", "", "", "", false, false, true);
		try {
			theDatabase.connectToDatabase();
			theDatabase.register(testUser);
	       	}
	       catch (SQLException e) {
	           System.err.println("*** ERROR *** Database error trying to register a user: " + 
	           		e.getMessage());
	           e.printStackTrace();
	           System.exit(0);
	       }
		int testResult = ControllerUserLogin.login("Tester123", "Gooper1234!", theDatabase);
		if (testResult != 6) {
			theDatabase.removeUser("Tester123");
			fail();
		}
		theDatabase.removeUser("Tester123");
		assertEquals(1,1);
	}
	
	// Tests that one-time password logic is followed if the one-time password is used.
		@Test
		void otpTest() {
			User testUser = new User("Tester123", "Gooper1234!", "", "", "", "", "", true, true, true);
			String otp = "";
			try {
				theDatabase.connectToDatabase();
				theDatabase.register(testUser);
				otp = theDatabase.generateOneTimePassword("Tester123");
		       	}
		       catch (SQLException e) {
		           System.err.println("*** ERROR *** Database error trying to register a user: " + 
		           		e.getMessage());
		           e.printStackTrace();
		           System.exit(0);
		       }
			int testResult = ControllerUserLogin.login("Tester123", otp, theDatabase);
			if (testResult != 8) {
				theDatabase.removeUser("Tester123");
				fail();
			}
			theDatabase.removeUser("Tester123");
			assertEquals(1,1);
		}
}
