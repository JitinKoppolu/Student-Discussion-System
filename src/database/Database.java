package database;
import java.time.LocalDateTime; 
import java.sql.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;
import java.sql.Timestamp;

import entityClasses.Post;
import entityClasses.Reply;
import entityClasses.Request;
import entityClasses.User;
import entityClasses.Rubric;
import entityClasses.Feedback;

/*******
 * <p> Title: Database Class. </p>
 *
 * <p> Description: This is an in-memory database built on H2.  Detailed documentation of H2 can
 * be found at https://www.h2database.com/html/main.html (Click on "PDF (2MP) for a PDF of 438 pages
 * on the H2 main page.)  This class leverages H2 and provides numerous special supporting methods.
 * </p>
 *
 * <p> The Database class is responsible for establishing and managing the connection to the
 * database, and performing operations such as user registration, login validation, handling
 * invitation codes, and numerous other database related functions. </p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Lynn Robert Carter
 * @author Joshua Whipple
 *
 * @version 2.00		2025-04-29 Updated and expanded from the version produced by on a previous
 * 							version by Pravalika Mukkiri and Ishwarya Hidkimath Basavaraj
 * @version 2.01		2025-12-17 Minor updates for Spring 2026
 */
public class Database {
	// JDBC driver name and database URL
	static final String JDBC_DRIVER = "org.h2.Driver";  
	static final String DB_URL = "jdbc:h2:~/FoundationDatabase"; 
	//  Database credentials
	static final String USER = "sa";
	static final String PASS = "";
	//  Shared variables used within this class
	private Connection connection = null;		// Singleton to access the database
	private Statement statement = null;			// The H2 Statement is used to construct queries

	// These are the easily accessible attributes of the currently logged-in user
	// This is only useful for single user applications
	private String currentUsername;
	private String currentPassword;
	private String currentFirstName;
	private String currentMiddleName;
	private String currentLastName;
	private String currentPreferredFirstName;
	private String currentEmailAddress;
	private boolean currentAdminRole;
	private boolean currentStudent;
	private boolean currentStaff;
	private String currentOneTimePassword;

	/*******
	 * <p> Method: Database </p>
	 *
	 * <p> Description: The default constructor used to establish this singleton object.</p>
	 *
	 */
	public Database() {
	    try {
	        connectToDatabase();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}

/*******
* <p> Method: connectToDatabase </p>
*
* <p> Description: Used to establish the in-memory instance of the H2 database from secondary
*		storage. Also performs any schema migrations needed to backfill columns that may be
*		missing from databases created by older versions of the application. Each migration
*		is wrapped in its own try/catch so a pre-existing column silently no-ops and all
*		remaining migrations still run.</p>
*
* @throws SQLException when the DriverManager is unable to establish a connection
*
*/
	public void connectToDatabase() throws SQLException {
		try {
			Class.forName(JDBC_DRIVER);
			connection = DriverManager.getConnection(DB_URL, USER, PASS);
			statement = connection.createStatement();
			//statement.execute("DROP ALL OBJECTS");
			createTables();



			// postDB columns
			try { statement.execute(
				"ALTER TABLE postDB ADD COLUMN grade INT DEFAULT -1");
			} catch (SQLException e) { }

			try { statement.execute(
				"ALTER TABLE postDB ADD COLUMN feedback VARCHAR(4095) DEFAULT ''");
			} catch (SQLException e) { }

			try { statement.execute(
				"ALTER TABLE postDB ADD COLUMN privateFeedback VARCHAR(4095) DEFAULT ''");
			} catch (SQLException e) { }

			// requestDB columns (added by HEAD branch; absent on databases from angelina branch)
			try { statement.execute(
				"ALTER TABLE requestDB ADD COLUMN closeDescription VARCHAR(4095) DEFAULT ''");
			} catch (SQLException e) { }

			try { statement.execute(
				"ALTER TABLE requestDB ADD COLUMN linkedRequest INT DEFAULT -1");
			} catch (SQLException e) { }

		} catch (ClassNotFoundException e) {
			System.err.println("JDBC Driver not found: " + e.getMessage());
		}
	}

/*******
* <p> Method: createTables </p>
*
* <p> Description: Used to create new instances of the database tables used by this class.
*		Tables are only created if they do not already exist, so this method is safe to call
*		on every startup.</p>
*
*/
	private void createTables() throws SQLException {
		String userTable = "CREATE TABLE IF NOT EXISTS userDB ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "userName VARCHAR(255) UNIQUE, "
				+ "password VARCHAR(255), "
				+ "firstName VARCHAR(255), "
				+ "middleName VARCHAR(255), "
				+ "lastName VARCHAR(255), "
				+ "preferredFirstName VARCHAR(255), "
				+ "emailAddress VARCHAR(255), "
				+ "adminRole BOOL DEFAULT FALSE, "
				+ "student BOOL DEFAULT FALSE, "
				+ "staff BOOL DEFAULT FALSE, "
				+ "oneTimePassword VARCHAR(8))";
		statement.execute(userTable);

		String invitationCodesTable = "CREATE TABLE IF NOT EXISTS InvitationCodes ("
				+ "code VARCHAR(10) PRIMARY KEY, "
				+ "emailAddress VARCHAR(255), "
				+ "role VARCHAR(10), "
				+ "expirationTime TIMESTAMP)";
		statement.execute(invitationCodesTable);

		String postsTable = "CREATE TABLE IF NOT EXISTS postDB ("
				+ "title VARCHAR(255) PRIMARY KEY, "
				+ "description VARCHAR(4095), "
				+ "authorUserName VARCHAR(255), "
				+ "thread VARCHAR(255), "
				+ "grade INT, "
				+ "feedback VARCHAR(4095))";
		statement.execute(postsTable);

		String repliesTable = "CREATE TABLE IF NOT EXISTS replyDB ("
				+ "postTitle VARCHAR(255), "
				+ "description VARCHAR(4095), "
				+ "authorUserName VARCHAR(255))";
		statement.execute(repliesTable);
		
		String readRepliesTable = "CREATE TABLE IF NOT EXISTS readRepliesDB ("
			    + "userName VARCHAR(255), "
			    + "postTitle VARCHAR(255), "
			    + "replyDescription VARCHAR(4095))";
		statement.execute(readRepliesTable);

		String requestsTable = "CREATE TABLE IF NOT EXISTS requestDB ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY,"
				+ "requestTitle VARCHAR(255), "
				+ "description VARCHAR(4095), "
				+ "authorUserName VARCHAR(255),"
				+ "closed BOOLEAN,"
				+ "closeDescription VARCHAR(4095),"
				+ "linkedRequest INT)";
		statement.execute(requestsTable);

		String threadsTable = "CREATE TABLE IF NOT EXISTS threadDB ("
				+ "name VARCHAR(255) PRIMARY KEY, "
				+ "description VARCHAR(4095), "
				+ "authorUserName VARCHAR(255))";
		statement.execute(threadsTable);

		String rubricTable = "CREATE TABLE IF NOT EXISTS rubricDB ("
		        + "id INT AUTO_INCREMENT PRIMARY KEY, "
		        + "rubricName VARCHAR(255), "
		        + "criteriaText VARCHAR(4095), "
		        + "deleted BOOLEAN DEFAULT FALSE)";
		statement.execute(rubricTable);

		// Action history table for admin notes on requests
		String requestActionsTable = "CREATE TABLE IF NOT EXISTS requestActionDB ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY,"
				+ "requestID INT,"
				+ "authorUserName VARCHAR(255),"
				+ "actionText VARCHAR(4095),"
				+ "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
		statement.execute(requestActionsTable);

		String feedbackTable = "CREATE TABLE IF NOT EXISTS feedbackDB ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "sender VARCHAR(255), "
				+ "recipient VARCHAR(255), "
				+ "postTitle VARCHAR(255), "
				+ "replyDescription VARCHAR(4095), "
				+ "message VARCHAR(4095), "
				+ "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
		statement.execute(feedbackTable);
	}

/*******
* <p> Method: isDatabaseEmpty </p>
*
* <p> Description: If the user database has no rows, true is returned, else false.</p>
*
* @return true if the database is empty, else it returns false
*
*/
	public boolean isDatabaseEmpty() {
		String query = "SELECT COUNT(*) AS count FROM userDB";
		try {
			ResultSet resultSet = statement.executeQuery(query);
			if (resultSet.next()) {
				return resultSet.getInt("count") == 0;
			}
		}  catch (SQLException e) {
	        return false;
	    }
		return true;
	}

/*******
* <p> Method: getNumberOfUsers </p>
*
* <p> Description: Returns an integer of the number of users currently in the user database. </p>
*
* @return the number of user records in the database.
*
*/
	public int getNumberOfUsers() {
		String query = "SELECT COUNT(*) AS count FROM userDB";
		try {
			ResultSet resultSet = statement.executeQuery(query);
			if (resultSet.next()) {
				return resultSet.getInt("count");
			}
		} catch (SQLException e) {
	        return 0;
	    }
		return 0;
	}

/*******
* <p> Method: getNumberOfAdmins </p>
*
* <p> Description: Returns an integer of the number of admins currently in the user database. </p>
*
* @return the number of admin records in the database.
*
*/
	public int getNumberOfAdmins() {
		String query = "SELECT COUNT(*) AS count FROM userDB WHERE adminRole = true";
		try {
			ResultSet resultSet = statement.executeQuery(query);
			if (resultSet.next()) {
				return resultSet.getInt("count");
			}
		} catch (SQLException e) {
	        return 0;
	    }
		return 0;
	}

/*******
* <p> Method: register(User user) </p>
*
* <p> Description: Creates a new row in the database using the user parameter. </p>
*
* @throws SQLException when there is an issue creating the SQL command or executing it.
*
* @param user specifies a user object to be added to the database.
*
*/
	public void register(User user) throws SQLException {
		String insertUser = "INSERT INTO userDB (userName, password, firstName, middleName, "
				+ "lastName, preferredFirstName, emailAddress, adminRole, student, staff) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insertUser)) {
			currentUsername = user.getUserName();
			pstmt.setString(1, currentUsername);
			currentPassword = user.getPassword();
			pstmt.setString(2, currentPassword);
			currentFirstName = user.getFirstName();
			pstmt.setString(3, currentFirstName);
			currentMiddleName = user.getMiddleName();
			pstmt.setString(4, currentMiddleName);
			currentLastName = user.getLastName();
			pstmt.setString(5, currentLastName);
			currentPreferredFirstName = user.getPreferredFirstName();
			pstmt.setString(6, currentPreferredFirstName);
			currentEmailAddress = user.getEmailAddress();
			pstmt.setString(7, currentEmailAddress);
			currentAdminRole = user.getAdminRole();
			pstmt.setBoolean(8, currentAdminRole);
			currentStudent = user.getStudent();
			pstmt.setBoolean(9, currentStudent);
			currentStaff = user.getStaff();
			pstmt.setBoolean(10, currentStaff);
			pstmt.executeUpdate();
		}
	}

/*******
*  <p> Method: List getUserList() </p>
* 
*  <P> Description: Generate a List of Strings, one for each user in the database,
*  starting with "<Select User>" at the start of the list. </p>
* 
*  @return a list of userNames found in the database.
*/
	public List<String> getUserList() {
		List<String> userList = new ArrayList<String>();
		userList.add("<Select a User>");
		String query = "SELECT userName FROM userDB";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				userList.add(rs.getString("userName"));
			}
		} catch (SQLException e) {
			return null;
		}
		return userList;
	}

/*******
*  <p> Method: List<User> getAllUsers() </p>
* 
*  <P> Description: Retrieve all users from the database with all their needed attributes. </p>
* 
*  @return list of user objects containing all their attributes.
*
*/
	public List<User> getAllUsers() {
		List<User> userList = new ArrayList<>();
		String query = "SELECT * FROM userDB";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				User user = new User();
				user.setUserName(rs.getString("userName"));
				user.setPassword(rs.getString("password"));
				user.setFirstName(rs.getString("firstName"));
				user.setMiddleName(rs.getString("middleName"));
				user.setLastName(rs.getString("lastName"));
				user.setPreferredFirstName(rs.getString("preferredFirstName"));
				user.setEmailAddress(rs.getString("emailAddress"));
				user.setAdminRole(rs.getBoolean("adminRole"));
				user.setStudentUser(rs.getBoolean("student"));
				user.setStaffUser(rs.getBoolean("staff"));
				userList.add(user);
			}
		} catch (SQLException e) {
			return null;
		}
		return userList;
	}

/*******
* <p> Method: boolean loginAdmin(User user) </p>
*
* <p> Description: Check to see that a user with the specified username, password, and role
* 		is the same as a row in the table for the username, password, and role. </p>
*
* @param user specifies the specific user that should be logged in playing the Admin role.
*
* @return true if the specified user has been logged in as an Admin else false.
*
*/
	public boolean loginAdmin(User user) {
		String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND adminRole = TRUE";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			ResultSet rs = pstmt.executeQuery();
			return rs.next();
		} catch (SQLException e) { e.printStackTrace(); }
		return false;
	}

/*******
* <p> Method: boolean loginStudent(User user) </p>
*
* <p> Description: Check to see that a user with the specified username, password, and role
* 		is the same as a row in the table for the username, password, and role. </p>
*
* @param user specifies the specific user that should be logged in playing the Student role.
*
* @return true if the specified user has been logged in as a Student else false.
*
*/
	public boolean loginStudent(User user) {
		String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND student = TRUE";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			ResultSet rs = pstmt.executeQuery();
			return rs.next();
		} catch (SQLException e) { e.printStackTrace(); }
		return false;
	}

/*******
* <p> Method: boolean loginStaff(User user) </p>
*
* <p> Description: Check to see that a user with the specified username, password, and role
* 		is the same as a row in the table for the username, password, and role. </p>
*
* @param user specifies the specific user that should be logged in playing the Staff role.
*
* @return true if the specified user has been logged in as a Staff member else false.
*
*/
	public boolean loginStaff(User user) {
		String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND staff = TRUE";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			ResultSet rs = pstmt.executeQuery();
			return rs.next();
		} catch (SQLException e) { e.printStackTrace(); }
		return false;
	}

/*******
 * <p> Method: boolean doesUserExist(String userName) </p>
 *
 * <p> Description: Check to see that a user with the specified username is in the table. </p>
 *
 * @param userName specifies the specific user that we want to determine if it is in the table.
 *
 * @return true if the specified user is in the table else false.
 *
 */
	public boolean doesUserExist(String userName) {
		String query = "SELECT COUNT(*) FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, userName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) { return rs.getInt(1) > 0; }
		} catch (SQLException e) { e.printStackTrace(); }
		return false;
	}

/*******
 * <p> Method: int getNumberOfRoles(User user) </p>
 *
 * <p> Description: Determine the number of roles a specified user plays. </p>
 *
 * @param user specifies the specific user that we want to determine if it is in the table.
 *
 * @return the number of roles this user plays (0 - 3).
 *
 */
	public int getNumberOfRoles (User user) {
		int numberOfRoles = 0;
		if (user.getAdminRole()) numberOfRoles++;
		if (user.getStudent()) numberOfRoles++;
		if (user.getStaff()) numberOfRoles++;
		return numberOfRoles;
	}

/*******
 * <p> Method: String generateInvitationCode(String emailAddress, String role) </p>
 *
 * <p> Description: Given an email address and a role, this method establishes an invitation
 * code and adds a record to the InvitationCodes table. When the invitation code is used, the
 * stored email address is used to establish the new user and the record is removed from the
 * table.</p>
 *
 * @param emailAddress specifies the email address for this new user.
 *
 * @param role specifies the role that this new user will play.
 *
 * @return the code of six characters so the new user can use it to securely setup an account.
 *
 */
	public String generateInvitationCode(String emailAddress, String role) {
		LocalDateTime expTime=LocalDateTime.now().plusDays(2);
		String code = UUID.randomUUID().toString().substring(0, 6);
	    String query = "INSERT INTO InvitationCodes (code, emailaddress, role, expirationTime ) VALUES (?, ?, ?, ?)";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        pstmt.setString(2, emailAddress);
	        pstmt.setString(3, role);
	        pstmt.setTimestamp(4,Timestamp.valueOf(expTime));
	        pstmt.executeUpdate();
	    } catch (SQLException e) { e.printStackTrace(); }
	    return code;
	}

/*******
 * <p> Method: int getNumberOfInvitations() </p>
 *
 * <p> Description: Determine the number of outstanding invitations in the table.</p>
 * 
 * @return the number of invitations in the table.
 *
 */
	public int getNumberOfInvitations() {
		String query = "SELECT COUNT(*) AS count FROM InvitationCodes";
		try {
			ResultSet resultSet = statement.executeQuery(query);
			if (resultSet.next()) { return resultSet.getInt("count"); }
		} catch (SQLException e) { e.printStackTrace(); }
		return 0;
	}

/*******
 * <p> Method: boolean emailaddressHasBeenUsed(String emailAddress) </p>
 *
 * <p> Description: Determine if an email address has been used to establish a user.</p>
 *
 * @param emailAddress is a string that identifies a user in the table
 * 
 * @return true if the email address is in the table, else return false.
 *
 */
	public boolean emailaddressHasBeenUsed(String emailAddress) {
	    String query = "SELECT COUNT(*) AS count FROM InvitationCodes WHERE emailAddress = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, emailAddress);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return rs.getInt("count")>0; }
	    } catch (SQLException e) { e.printStackTrace(); }
		return false;
	}

/*******
 * <p> Method: boolean InvitationExpired(String code) </p>
 *
 * <p> Description: Determine if an invitation code has expired.</p>
 *
 * @param code is the 6 character String invitation code
 * 
 * @return true if the invitation has passed the deadline.
 *
 */
	public boolean InvitationExpired(String code) {
		String query = "SELECT expirationTime FROM InvitationCodes WHERE code = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)){
			pstmt.setString(1, code);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	        	Timestamp expTimestamp=rs.getTimestamp("expirationTime");
	        	LocalDateTime exptime=expTimestamp.toLocalDateTime();
	        	return LocalDateTime.now().isAfter(exptime);
	        }
		} catch (SQLException e) { e.printStackTrace(); }
		return true;
	}

/*******
 * <p> Method: String getRoleGivenAnInvitationCode(String code) </p>
 *
 * <p> Description: Get the role associated with an invitation code.</p>
 *
 * @param code is the 6 character String invitation code
 * 
 * @return the role for the code or an empty string.
 *
 */
	public String getRoleGivenAnInvitationCode(String code) {
	    String query = "SELECT * FROM InvitationCodes WHERE code = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return rs.getString("role"); }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return "";
	}

/*******
 * <p> Method: String getExpirationTimeGivenAnInvitationCode(String code) </p>
 *
 * <p> Description: Get the expiration time associated with an invitation code.</p>
 *
 * @param code is the 6 character String invitation code
 * 
 * @return the expiration time string associated with an invitation code or an empty string.
 *
 */
	public String getExpirationTimeGivenAnInvitationCode(String code){
		String query = "SELECT * FROM InvitationCodes WHERE code = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            Timestamp expTime = rs.getTimestamp("expirationTime");
	            String exp = expTime.toString();
	            return exp.substring(0,19);
	        }
	    } catch (SQLException e) { e.printStackTrace(); }
		return "";
	}

/*******
 * <p> Method: String getEmailAddressUsingCode(String code) </p>
 *
 * <p> Description: Get the email address associated with an invitation code.</p>
 *
 * @param code is the 6 character String invitation code
 * 
 * @return the email address for the code or an empty string.
 *
 */
	public String getEmailAddressUsingCode (String code) {
	    String query = "SELECT emailAddress FROM InvitationCodes WHERE code = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return rs.getString("emailAddress"); }
	    } catch (SQLException e) { e.printStackTrace(); }
		return "";
	}

/*******
 * <p> Method: void removeInvitationAfterUse(String code) </p>
 *
 * <p> Description: Remove an invitation record once it is used.</p>
 *
 * @param code is the 6 character String invitation code
 * 
 */
	public void removeInvitationAfterUse(String code) {
	    String query = "SELECT COUNT(*) AS count FROM InvitationCodes WHERE code = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	        	int counter = rs.getInt(1);
	        	if (counter > 0) {
       			query = "DELETE FROM InvitationCodes WHERE code = ?";
	        		try (PreparedStatement pstmt2 = connection.prepareStatement(query)) {
	        			pstmt2.setString(1, code);
	        			pstmt2.executeUpdate();
	        		} catch (SQLException e) { e.printStackTrace(); }
	        	}
	        }
	    } catch (SQLException e) { e.printStackTrace(); }
		return;
	}

/*******
* <p> Method: void post(User author, String title, String description, String thread) </p>
*
* <p> Description: Creates a new row in the post database using the author, title,
* description, and thread parameters. </p>
*
* @param author specifies a user object to associate with the post.
* 
* @param title is the title of the post.
* 
* @param description is the main text of the post.
* 
* @param thread is the thread the post belongs to.
*
*/
	public void post(User author, String title, String description, String thread) {
		String insertUser = "INSERT INTO postDB (title, description, authorUserName, thread, grade, feedback) "
				+ "VALUES (?, ?, ?, ?, -1, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insertUser)) {
			pstmt.setString(1, title);
			pstmt.setString(2, description);
			pstmt.setString(3, author.getUserName());
			pstmt.setString(4, thread);
			pstmt.setString(5, "");
			pstmt.executeUpdate();
		} catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: void updatePostTitle(String title, String newTitle) </p>
 *
 * <p> Description: Update the title of a post given that post's current title and the new title.</p>
 *
 * @param title is the current title of the post
 *
 * @param newTitle is the new title for the post
 * 
 */
	public void updatePostTitle(String title, String newTitle) {
	    String query = "UPDATE postDB SET title = ? WHERE title = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, newTitle);
	        pstmt.setString(2, title);
	        pstmt.executeUpdate();
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: void updatePostDescription(String title, String newDescription) </p>
 *
 * <p> Description: Update the description of a post given that post's title and the new description.</p>
 *
 * @param title is the title of the post
 *
 * @param newDescription is the new description for the post
 * 
 */
	public void updatePostDescription(String title, String newDescription) {
	    String query = "UPDATE postDB SET description = ? WHERE title = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, newDescription);
	        pstmt.setString(2, title);
	        pstmt.executeUpdate();
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: void updatePostThread(String title, String newThread) </p>
 *
 * <p> Description: Update the thread of a post given that post's title and the new thread.</p>
 *
 * @param title is the title of the post
 *
 * @param newThread is the new thread for the post
 * 
 */
	public void updatePostThread(String title, String newThread) {
	    String query = "UPDATE postDB SET thread = ? WHERE title = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, newThread);
	        pstmt.setString(2, title);
	        pstmt.executeUpdate();
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: boolean removePost(String title)</p>
 *
 * <p> Description: Soft-removes a post by replacing its description with a placeholder
 * message. The post record remains in the database so replies are preserved.</p>
 *
 * @param title is the title of the post
 *
 * @return true if the post is removed, else false
 *
 */
	public boolean removePost(String title) {
		String query = "UPDATE postDB SET description = ? WHERE title = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, "Original Message Deleted.");
			pstmt.setString(2, title);
	        pstmt.executeUpdate();
	        return true;
		} catch (SQLException e) { return false; }
	}

/*******
 * <p> Method: boolean checkPostTitle(String title) </p>
 *
 * <p> Description: Check if a post with the given title already exists in the database.</p>
 *
 * @param title is the title of the post
 *
 * @return true if a post with that title exists, false otherwise
 * 
 */
	public boolean checkPostTitle(String title) {
		String query = "SELECT title FROM postDB WHERE title = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, title);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return true; }
	    } catch (SQLException e) { e.printStackTrace(); }
		return false;
	}

/*******
 * <p> Method: boolean searchPosts(ArrayList<String> keyWords) </p>
 *
 * <p> Description: Check if any posts match the given keywords.</p>
 *
 * @param keyWords is the list of keywords to search for
 *
 * @return true if a matching post exists, false if not
 * 
 */
	public boolean searchPosts(ArrayList<String> keyWords) {
	    String query = "SELECT title FROM postDB WHERE title = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return true; }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return false;
	}

/*******
* <p> Method: void reply(User author, String postTitle, String description) </p>
*
* <p> Description: Creates a new row in the reply database using the author, post title,
* and description parameters. </p>
*
* @param author specifies a user object to associate with the reply.
* 
* @param postTitle is the title of the post this reply is attached to.
* 
* @param description is the main text of the reply.
*
*/
	public void reply(User author, String postTitle, String description) {
		String insertUser = "INSERT INTO replyDB (postTitle, description, authorUserName) VALUES (?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insertUser)) {
			pstmt.setString(1, postTitle);
			pstmt.setString(2, description);
			pstmt.setString(3, author.getUserName());
			pstmt.executeUpdate();
		} catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: void updateReplyDescription(String postTitle, String oldDescription, String newDescription) </p>
 *
 * <p> Description: Update the description of a reply given the attached post's title, the
 * current description, and the new description.</p>
 *
 * @param postTitle is the title of the attached post
 *
 * @param oldDescription is the current description of the reply
 *
 * @param newDescription is the new description for the reply
 * 
 */
	public void updateReplyDescription(String postTitle, String oldDescription, String newDescription) {
	    String query = "UPDATE replyDB SET description = ? WHERE postTitle = ? AND description = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, newDescription);
	        pstmt.setString(2, postTitle);
	        pstmt.setString(3, oldDescription);
	        pstmt.executeUpdate();
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: boolean removeReply(String postTitle, String description)</p>
 *
 * <p> Description: Removes a reply from the database.</p>
 *
 * @param postTitle is the title of the parent post
 * @param description is the description of the reply
 *
 * @return true if the reply is removed, else false
 *
 */
	public boolean removeReply(String postTitle, String description) {
		String query = "DELETE FROM replyDB WHERE postTitle = ? AND description = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, postTitle);
			pstmt.setString(2, description);
	        pstmt.executeUpdate();
	        return true;
		} catch (SQLException e) { return false; }
	}

/**********
 * <p> Method: void markReplyAsRead(String userName, String postTitle, String replyDescription) </p>
 * 
 * <p> Description: Checks if the reply has already been read by this user; if not, inserts
 * a record marking it as read. </p>
 * 
 * @param userName is the username of the user
 * @param postTitle is the title of the post
 * @param replyDescription is the description of the reply
 * 
 */
	public void markReplyAsRead(String userName, String postTitle, String replyDescription) {
		if (isReplyRead(userName, postTitle, replyDescription)) { return; }
		String query = "INSERT INTO readRepliesDB (userName, postTitle, replyDescription) VALUES (?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, userName);
			pstmt.setString(2, postTitle);
			pstmt.setString(3, replyDescription);
			pstmt.executeUpdate();
		} catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: boolean isReplyRead(String userName, String postTitle, String replyDescription) </p>
 *
 * <p> Description: Checks whether a specific reply has been read by a specific user.</p>
 *
 * @param userName is the username of the user
 * @param postTitle is the title of the post the reply belongs to
 * @param replyDescription is the description text of the reply
 *
 * @return true if the reply has been read by this user, else false
 */
	public boolean isReplyRead(String userName, String postTitle, String replyDescription) {
		String query = "SELECT COUNT(*) AS count FROM readRepliesDB WHERE userName = ? AND postTitle = ? AND replyDescription = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, userName);
			pstmt.setString(2, postTitle);
			pstmt.setString(3, replyDescription);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) { return rs.getInt("count") > 0; }
		} catch (SQLException e) { e.printStackTrace(); }
		return false;
	}

/*******
 * <p> Method: int getReplyCountForPost(String postTitle) </p>
 *
 * <p> Description: Returns the total number of replies for a given post.</p>
 *
 * @param postTitle is the title of the post
 *
 * @return the number of replies for this post
 */
	public int getReplyCountForPost(String postTitle) {
		String query = "SELECT COUNT(*) AS count FROM replyDB WHERE postTitle = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, postTitle);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) { return rs.getInt("count"); }
		} catch (SQLException e) { e.printStackTrace(); }
		return 0;
	}

/*******
 * <p> Method: int getUnreadReplyCountForPost(String userName, String postTitle) </p>
 *
 * <p> Description: Returns the number of unread replies for a given post and user.
 *      This is calculated as total replies minus those the user has already read.</p>
 *
 * @param userName is the username of the current user
 * @param postTitle is the title of the post
 *
 * @return the number of unread replies for this post for this user
 */
	public int getUnreadReplyCountForPost(String userName, String postTitle) {
		int totalReplies = getReplyCountForPost(postTitle);
		String query = "SELECT COUNT(*) AS count FROM readRepliesDB WHERE userName = ? AND postTitle = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, userName);
			pstmt.setString(2, postTitle);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				int readCount = rs.getInt("count");
				int unread = totalReplies - readCount;
				return unread < 0 ? 0 : unread;
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return totalReplies;
	}

/*****
 * <p> Method: String criteriaListToText(ArrayList<String> criteria) </p>
 * 
 * <p> Description: This method converts a list of rubric criteria into a single
 * newline-delimited string for storage in the database.
 * </p>
 * 
 * @param criteria is the list of rubric criteria strings
 * 
 * @return a formatted string representation of the criteria
 * 
 */
	private String criteriaListToText(ArrayList<String> criteria) {
	    StringBuilder builder = new StringBuilder();
	    for (int i = 0; i < criteria.size(); ++i) {
	        builder.append(criteria.get(i));
	        if (i < criteria.size() - 1) { builder.append("\n"); }
	    }
	    return builder.toString();
	}

/*****
 * <p> Method: ArrayList<String> textToCriteriaList(String text) </p>
 * 
 * <p> Description: This method converts a stored newline-delimited string of rubric
 * criteria back into a list format.
 * </p>
 * 
 * @param text is the stored criteria string
 * 
 * @return an ArrayList of criteria strings
 * 
 */
	private ArrayList<String> textToCriteriaList(String text) {
	    ArrayList<String> criteria = new ArrayList<>();
	    if (text == null || text.isBlank()) { return criteria; }
	    String[] lines = text.split("\\R");
	    for (String line : lines) {
	        if (!line.isBlank()) { criteria.add(line.trim()); }
	    }
	    return criteria;
	}

/*****
 * <p> Method: Rubric createRubric(String name, ArrayList<String> criteria) </p>
 * 
 * <p> Description: This method creates a new rubric and stores it in the database.
 * Returns null if the name is blank or the criteria list is empty or null.
 * </p>
 * 
 * @param name is the name of the rubric
 * @param criteria is the list of rubric criteria strings
 * 
 * @return the newly created Rubric object, or null if creation failed
 * 
 */
	public Rubric createRubric(String name, ArrayList<String> criteria) {
	    if (name == null || name.isBlank() || criteria == null || criteria.isEmpty()) { return null; }
	    String query = "INSERT INTO rubricDB (rubricName, criteriaText, deleted) VALUES (?, ?, FALSE)";
	    try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
	        pstmt.setString(1, name);
	        pstmt.setString(2, criteriaListToText(criteria));
	        pstmt.executeUpdate();
	        ResultSet keys = pstmt.getGeneratedKeys();
	        if (keys.next()) {
	            Rubric r = new Rubric(keys.getInt(1), name);
	            r.setCriteria(criteria);
	            return r;
	        }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return null;
	}

/*****
 * <p> Method: ArrayList<Rubric> getAllRubrics() </p>
 * 
 * <p> Description: This method retrieves all rubrics stored in the database,
 * including those that may have been marked as deleted.
 * </p>
 * 
 * @return an ArrayList containing all Rubric objects
 * 
 */
	public ArrayList<Rubric> getAllRubrics() {
	    ArrayList<Rubric> rubrics = new ArrayList<>();
	    String query = "SELECT id, rubricName, criteriaText, deleted FROM rubricDB ORDER BY id";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        ResultSet rs = pstmt.executeQuery();
	        while (rs.next()) {
	            Rubric r = new Rubric(rs.getInt("id"), rs.getString("rubricName"));
	            r.setCriteria(textToCriteriaList(rs.getString("criteriaText")));
	            if (rs.getBoolean("deleted")) { r.delete(); }
	            rubrics.add(r);
	        }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return rubrics;
	}

/*****
 * <p> Method: Rubric getRubricByID(int rubricID) </p>
 * 
 * <p> Description: This method retrieves a specific rubric from the database
 * based on its unique ID.
 * </p>
 * 
 * @param rubricID is the ID of the rubric to retrieve
 * 
 * @return the matching Rubric object, or null if not found
 * 
 */
	public Rubric getRubricByID(int rubricID) {
	    String query = "SELECT id, rubricName, criteriaText, deleted FROM rubricDB WHERE id = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setInt(1, rubricID);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            Rubric r = new Rubric(rs.getInt("id"), rs.getString("rubricName"));
	            r.setCriteria(textToCriteriaList(rs.getString("criteriaText")));
	            if (rs.getBoolean("deleted")) { r.delete(); }
	            return r;
	        }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return null;
	}

/*****
 * <p> Method: void updateRubric(int rubricID, String newName, ArrayList<String> newCriteria) </p>
 * 
 * <p> Description: This method updates the name and criteria of an existing
 * rubric in the database.
 * </p>
 * 
 * @param rubricID is the ID of the rubric to update
 * @param newName is the updated rubric name
 * @param newCriteria is the updated list of criteria
 * 
 */
	public void updateRubric(int rubricID, String newName, ArrayList<String> newCriteria) {
	    String query = "UPDATE rubricDB SET rubricName = ?, criteriaText = ? WHERE id = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, newName);
	        pstmt.setString(2, criteriaListToText(newCriteria));
	        pstmt.setInt(3, rubricID);
	        pstmt.executeUpdate();
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*****
 * <p> Method: void deleteRubric(int rubricID) </p>
 * 
 * <p> Description: This method marks a rubric as deleted in the database.
 * The rubric is not removed permanently, but flagged as deleted so that
 * existing feedback referencing it can still be preserved.
 * </p>
 * 
 * @param rubricID is the ID of the rubric to delete
 * 
 */
	public void deleteRubric(int rubricID) {
	    String query = "UPDATE rubricDB SET deleted = TRUE WHERE id = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setInt(1, rubricID);
	        pstmt.executeUpdate();
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*****
 * <p> Method: void updatePostGradeAndFeedback(String title, int grade, String feedback) </p>
 * 
 * <p> Description: This method updates the grade and public feedback of a post in the
 * database. The post is identified by its title.
 * </p>
 * 
 * @param title is the title of the post to update
 * @param grade is the numeric grade to store
 * @param feedback is the feedback text to store
 * 
 */
	public void updatePostGradeAndFeedback(String title, int grade, String feedback) {
		String query = "UPDATE postDB SET grade = ?, feedback = ? WHERE title = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setInt(1, grade);
			pstmt.setString(2, feedback);
			pstmt.setString(3, title);
			pstmt.executeUpdate();
		} catch (SQLException e) { e.printStackTrace(); }
	}

/**
 * <p> Method: void makeRequest(Request r) </p>
 * 
 * <p> Description: Places the given request into the database. After the insert, a second
 * query retrieves the auto-generated ID and sets it on the Request object so the caller
 * can reference it immediately. </p>
 * 
 * @param r is the Request to be posted to the database
 */
	public void makeRequest(Request r) {
		String insertRequest = "INSERT INTO requestDB (requestTitle, description, authorUserName, closed, closeDescription, linkedRequest) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insertRequest)) {
			pstmt.setString(1, r.getTitle());
			pstmt.setString(2, r.getDescription());
			pstmt.setString(3, r.getAuthor().getUserName());
			pstmt.setBoolean(4, r.getClosed());
			pstmt.setString(5, "");
			pstmt.setInt(6, r.getParentRequest());
			pstmt.executeUpdate();
		} catch (SQLException e) { e.printStackTrace(); }

		String getID = "SELECT id FROM requestDB WHERE requestTitle = ? AND description = ? "
				+ "AND authorUserName = ? AND closed = ? AND linkedRequest = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(getID)) {
			pstmt.setString(1, r.getTitle());
			pstmt.setString(2, r.getDescription());
			pstmt.setString(3, r.getAuthor().getUserName());
			pstmt.setBoolean(4, r.getClosed());
			pstmt.setInt(5, r.getParentRequest());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) { r.setID(rs.getInt(1)); }
		} catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: void updateRequest(Request r) </p>
 *
 * <p> Description: Update the title and description of a request given the request's id.</p>
 *
 * @param r is the Request being updated (must have id, title, and description set)
 * 
 */
	public void updateRequest(Request r) {
		// FIX: was "SET requestTitle = ? AND description = ?" which is invalid SQL
		String query = "UPDATE requestDB SET requestTitle = ?, description = ? WHERE id = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, r.getTitle());
	        pstmt.setString(2, r.getDescription());
	        pstmt.setInt(3, r.getID());
	        pstmt.executeUpdate();
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: boolean appendRequestAction(Request r, User admin, String note) </p>
 *
 * <p> Description: Adds an admin action note to an open request so the handling history can
 * be shown with the request. </p>
 *
 * @param r is the Request receiving the action note
 *
 * @param admin is the admin User recording the action
 *
 * @param note is the action text to append
 *
 * @return true when the action is stored, else false
 *
 */
	public boolean appendRequestAction(Request r, User admin, String note) {
		String query = "INSERT INTO requestActionDB (requestID, authorUserName, actionText) VALUES (?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setInt(1, r.getID());
			pstmt.setString(2, admin.getUserName());
			pstmt.setString(3, note);
			pstmt.executeUpdate();
			return true;
		} catch (SQLException e) { return false; }
	}

/*******
 * <p> Method: boolean closeRequest(Request r) </p>
 *
 * <p> Description: Marks an open request as closed, storing the close description.
 * The in-memory Request object's closed flag is also set to true on success. </p>
 *
 * @param r is the Request to close (closeDescription must be set before calling)
 *
 * @return true when the request is closed in the database, else false
 *
 */
	public boolean closeRequest(Request r) {
		String query = "UPDATE requestDB SET closeDescription = ?, closed = TRUE WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, r.getCloseDescription() != null ? r.getCloseDescription() : "");
			pstmt.setInt(2, r.getID());
	        pstmt.executeUpdate();
	        r.setClosed(true);
	        return true;
		} catch (SQLException e) { return false; }
	}

/*******
 * <p> Method: Request getRequestByID(int id) </p>
 *
 * <p> Description: Gets one request by its database id, including its closed state and linked
 * original request id. </p>
 *
 * @param id is the database id of the request to load
 *
 * @return the matching Request, or null when none is found
 *
 */
	public Request getRequestByID(int id) {
		String query = "SELECT id, requestTitle, description, authorUserName, closed, linkedRequest FROM requestDB WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				return new Request(rs.getInt("id"), getUserFromUserName(rs.getString("authorUserName")),
						rs.getString("requestTitle"), rs.getString("description"),
						rs.getBoolean("closed"), rs.getInt("linkedRequest"));
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return null;
	}

/*******
 * <p> Method: Request getRequest(int id) </p>
 * 
 * <p> Description: Gets a request as stored in requestDB, given a request id.
 * Also loads the closeDescription field. Returns null if the id is negative or
 * no matching record is found. </p>
 * 
 * @param id is an integer with which a request is associated in the database
 * 
 * @return a Request containing all appropriate details, or null if not found.
 * 
 */
	public Request getRequest(int id) {
		if (id < 0) { return (Request) null; }
		String query = "SELECT * FROM requestDB WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				Request request = new Request(id, getUserFromUserName(rs.getString("authorUserName")),
						rs.getString("requestTitle"), rs.getString("description"),
						rs.getBoolean("closed"), rs.getInt("linkedRequest"));
				request.setCloseDescription(rs.getString("closeDescription"));
				return request;
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return (Request) null;
	}

/*******
 * <p> Method: ArrayList<String> getRequestActions(int requestID) </p>
 *
 * <p> Description: Gets the action history for one request in insertion order so reopened
 * requests can show prior closed-request actions. Each entry is formatted as a timestamp,
 * username, and action text. </p>
 *
 * @param requestID is the id of the request whose actions are requested
 *
 * @return the stored action notes as display-ready strings
 *
 */
	public ArrayList<String> getRequestActions(int requestID) {
		ArrayList<String> actions = new ArrayList<String>();
		String query = "SELECT authorUserName, actionText, createdAt FROM requestActionDB WHERE requestID = ? ORDER BY id";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setInt(1, requestID);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				actions.add(rs.getTimestamp("createdAt").toString() + " - "
						+ rs.getString("authorUserName") + ": " + rs.getString("actionText"));
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return actions;
	}

/*******
 * <p> Method: boolean removeRequest(Request r)</p>
 *
 * <p> Description: Permanently removes a request from the database.</p>
 *
 * @param r is the Request to be removed
 *
 * @return true if the request is removed, else false
 *
 */
	public boolean removeRequest(Request r) {
		String query = "DELETE FROM requestDB WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setInt(1, r.getID());
	        pstmt.executeUpdate();
	        return true;
		} catch (SQLException e) { return false; }
	}

/*******
 * <p> Method: ArrayList<Request> getRequests(boolean closed) </p>
 * 
 * <p> Description: Gets all requests from requestDB filtered by open/closed status.
 * Also loads the closeDescription for each request. </p>
 * 
 * @param closed is a boolean indicating whether to retrieve closed (true) or open (false) requests
 * 
 * @return a list of Request objects, or an empty list if none are found or an error occurs.
 * 
 */
	public ArrayList<Request> getRequests(boolean closed) {
		ArrayList<Request> requests = new ArrayList<Request>();
		String query = "SELECT id, requestTitle, description, authorUserName, closeDescription, linkedRequest FROM requestDB WHERE closed = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setBoolean(1, closed);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Request request = new Request(rs.getInt("id"), getUserFromUserName(rs.getString("authorUserName")),
						rs.getString("requestTitle"), rs.getString("description"),
						closed, rs.getInt("linkedRequest"));
				request.setCloseDescription(rs.getString("closeDescription"));
				requests.add(request);
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return requests;
	}

/*******
 * <p> Method: boolean addFeedback(String sender, String recipient, String postTitle,
 * 		String replyDescription, String message) </p>
 *
 * <p> Description: Stores private feedback for a recipient. Feedback is kept separate
 * from public replies. </p>
 *
 * @param sender is the username of the user sending the feedback
 * @param recipient is the username of the user receiving the feedback
 * @param postTitle is the title of the associated post
 * @param replyDescription is the description of the associated reply
 * @param message is the feedback message content
 *
 * @return true if the insert succeeds, else false
 */
	public boolean addFeedback(String sender, String recipient, String postTitle,
			String replyDescription, String message) {
		String query = "INSERT INTO feedbackDB (sender, recipient, postTitle, replyDescription, message) VALUES (?, ?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, sender);
			pstmt.setString(2, recipient);
			pstmt.setString(3, postTitle);
			pstmt.setString(4, replyDescription);
			pstmt.setString(5, message);
			pstmt.executeUpdate();
			return true;
		} catch (SQLException e) { e.printStackTrace(); }
		return false;
	}

/*******
 * <p> Method: List<Feedback> getFeedbackForUser(String username) </p>
 *
 * <p> Description: Retrieves all private feedback entries addressed to a user,
 * ordered from most recent to oldest. </p>
 *
 * @param username specifies the recipient
 *
 * @return list of Feedback objects (may be empty, never null on success)
 */
	public List<Feedback> getFeedbackForUser(String username) {
		List<Feedback> feedbackList = new ArrayList<Feedback>();
		String query = "SELECT sender, recipient, postTitle, replyDescription, message, createdAt "
				+ "FROM feedbackDB WHERE recipient = ? ORDER BY createdAt DESC";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				feedbackList.add(new Feedback(
						rs.getString("sender"), rs.getString("recipient"),
						rs.getString("postTitle"), rs.getString("replyDescription"),
						rs.getString("message"), rs.getTimestamp("createdAt")));
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return feedbackList;
	}

/*******
 * <p> Method: List<Feedback> getFeedbackSentBy(String username) </p>
 *
 * <p> Description: Retrieves all private feedback entries sent by a user,
 * ordered from most recent to oldest. </p>
 *
 * @param username specifies the sender
 *
 * @return list of Feedback objects (may be empty, never null on success)
 */
	public List<Feedback> getFeedbackSentBy(String username) {
	    List<Feedback> feedbackList = new ArrayList<Feedback>();
	    String query = "SELECT sender, recipient, postTitle, replyDescription, message, createdAt "
	            + "FROM feedbackDB WHERE sender = ? ORDER BY createdAt DESC";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        while (rs.next()) {
	            feedbackList.add(new Feedback(
	                    rs.getString("sender"), rs.getString("recipient"),
	                    rs.getString("postTitle"), rs.getString("replyDescription"),
	                    rs.getString("message"), rs.getTimestamp("createdAt")));
	        }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return feedbackList;
	}

/*******
 * <p> Method: createThread </p>
 *
 * <p> Description: Creates a new discussion thread that students can name and
 * sort their posts by. Thread names are unique. Returns an empty
 * string on success, or an error message describing why the insert failed (e.g.,
 * duplicate name). </p>
 *
 * @param name        the unique name of the thread
 * @param description a brief description of the thread's purpose
 * @param authorUserName the userName of the staff member who created the thread
 *
 * @return empty String on success, otherwise an error message
 */
	public String createThread(String name, String description, String authorUserName) {
		if (threadExists(name)) { return "Error: A thread with that name already exists."; }
		String insert = "INSERT INTO threadDB (name, description, authorUserName) VALUES (?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insert)) {
			pstmt.setString(1, name);
			pstmt.setString(2, description);
			pstmt.setString(3, authorUserName);
			pstmt.executeUpdate();
			return "";
		} catch (SQLException e) { return "Error: " + e.getMessage(); }
	}

/*******
 * <p> Method: getThreads </p>
 *
 * <p> Description: Returns the list of all staff-created discussion thread names
 * in alphabetical order. Used by students to label their posts via a drop-down. </p>
 *
 * @return an ArrayList of thread names, empty if none exist or on error
 */
	public ArrayList<String> getThreads() {
		ArrayList<String> threads = new ArrayList<String>();
		String query = "SELECT name FROM threadDB ORDER BY name ASC";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) { threads.add(rs.getString("name")); }
		} catch (SQLException e) { e.printStackTrace(); }
		return threads;
	}

/*******
 * <p> Method: threadExists </p>
 *
 * <p> Description: Checks whether a thread with the given name is already in the
 * database. Useful for controller-side validation before attempting an insert. </p>
 *
 * @param name the thread name to look up
 * @return true if the thread exists, false otherwise
 */
	public boolean threadExists(String name) {
		String query = "SELECT COUNT(*) AS count FROM threadDB WHERE name = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, name);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) return rs.getInt("count") > 0;
		} catch (SQLException e) { e.printStackTrace(); }
		return false;
	}

/*******
 * <p> Method: getPostsByThread </p>
 *
 * <p> Description: Returns all posts assigned to the given thread, used by the
 * Manage Threads detail page so staff have context before renaming or deleting
 * a thread. </p>
 *
 * @param threadName the thread name to filter posts by
 * @return an ArrayList of Post objects in that thread (empty if none)
 */
	public ArrayList<Post> getPostsByThread(String threadName) {
		ArrayList<Post> result = new ArrayList<Post>();
		String query = "SELECT title, description, authorUserName, thread FROM postDB WHERE thread = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, threadName);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				result.add(new Post(getUserFromUserName(rs.getString("authorUserName")),
					rs.getString("title"), rs.getString("description"), rs.getString("thread")));
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return result;
	}

/*******
 * <p> Method: getThreadDescription </p>
 *
 * <p> Description: Looks up the description for a given thread name. </p>
 *
 * @param name the thread name
 * @return the description string, or an empty string if not found
 */
	public String getThreadDescription(String name) {
		String query = "SELECT description FROM threadDB WHERE name = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, name);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				String d = rs.getString("description");
				return d == null ? "" : d;
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return "";
	}

/*******
 * <p> Method: renameThread </p>
 *
 * <p> Description: Renames a thread and cascades the change to every post that
 * was labeled with the old name. Returns an empty string on success or an error
 * message if the new name is invalid or already taken.</p>
 *
 * @param oldName the current thread name
 * @param newName the new thread name
 * @return empty String on success, otherwise an error message
 */
	public String renameThread(String oldName, String newName) {
		if (newName == null || newName.trim().isEmpty()) { return "Error: New thread name cannot be empty."; }
		if (newName.length() > 60) { return "Error: Thread name is over 60 characters."; }
		if (oldName.equals(newName)) { return ""; }
		if (threadExists(newName)) { return "Error: A thread with that name already exists."; }
		String renameThread = "UPDATE threadDB SET name = ? WHERE name = ?";
		String renamePosts = "UPDATE postDB SET thread = ? WHERE thread = ?";
		try (PreparedStatement t = connection.prepareStatement(renameThread);
			 PreparedStatement p = connection.prepareStatement(renamePosts)) {
			t.setString(1, newName); t.setString(2, oldName); t.executeUpdate();
			p.setString(1, newName); p.setString(2, oldName); p.executeUpdate();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Error: " + e.getMessage();
		}
	}

/*******
 * <p> Method: deleteThread </p>
 *
 * <p> Description: Deletes a thread and every post labeled with it, including
 * each post's replies and read-reply records. </p>
 *
 * @param name the thread name to delete
 * @return empty String on success, otherwise an error message
 */
	public String deleteThread(String name) {
		String deleteReplies     = "DELETE FROM replyDB       WHERE postTitle IN (SELECT title FROM postDB WHERE thread = ?)";
		String deleteReadReplies = "DELETE FROM readRepliesDB WHERE postTitle IN (SELECT title FROM postDB WHERE thread = ?)";
		String deletePosts       = "DELETE FROM postDB        WHERE thread = ?";
		String deleteThread      = "DELETE FROM threadDB      WHERE name = ?";
		try (PreparedStatement r = connection.prepareStatement(deleteReplies);
			 PreparedStatement rr = connection.prepareStatement(deleteReadReplies);
			 PreparedStatement p = connection.prepareStatement(deletePosts);
			 PreparedStatement t = connection.prepareStatement(deleteThread)) {
			r.setString(1, name);  r.executeUpdate();
			rr.setString(1, name); rr.executeUpdate();
			p.setString(1, name);  p.executeUpdate();
			t.setString(1, name);  t.executeUpdate();
			return "";
		} catch (SQLException e) {
			e.printStackTrace();
			return "Error: " + e.getMessage();
		}
	}

/*******
 * <p> Method: ArrayList&lt;Reply&gt; getUserReplies(String username) </p>
 *
 * <p> Description: Gets all replies authored by a specific user from replyDB.</p>
 *
 * @param username is the username of the reply author
 *
 * @return a list of replies authored by the given user, or an empty list if none found.
 */
	public ArrayList<Reply> getUserReplies(String username) {
	    ArrayList<Reply> replies = new ArrayList<Reply>();
	    String query = "SELECT postTitle, description, authorUserName FROM replyDB WHERE authorUserName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        while (rs.next()) {
	            replies.add(new Reply(getUserFromUserName(rs.getString("authorUserName")),
	                rs.getString("postTitle"), rs.getString("description")));
	        }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return replies;
	}

/*******
 * <p> Method: String getPostFeedback(String title) </p>
 *
 * <p> Description: Gets the private feedback text for a specific post given its title.</p>
 *
 * @param title is the title of the post
 *
 * @return the private feedback string stored for that post, or an empty string if not found.
 */
	public String getPostFeedback(String title) {
	    String query = "SELECT feedback FROM postDB WHERE title = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, title);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return rs.getString("privateFeedback"); }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return "";
	}

/*******
 * <p> Method: void updatePostFeedback(String title, String feedback) </p>
 *
 * <p> Description: Updates the private feedback field of a post given the post title
 * and the new feedback text.</p>
 *
 * @param title    is the title of the post to update
 * @param feedback is the new private feedback text to store
 */
	public void updatePostFeedback(String title, String feedback) {
	    String query = "UPDATE postDB SET privateFeedback = ? WHERE title = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, feedback);
	        pstmt.setString(2, title);
	        pstmt.executeUpdate();
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: void deletePostFeedback(String title) </p>
 *
 * <p> Description: Clears the private feedback field of a post by setting it to an empty
 * string. This is called after the staff member confirms the deletion via the confirmation
 * dialog.</p>
 *
 * @param title is the title of the post whose feedback should be cleared
 */
	public void deletePostFeedback(String title) {
		String query = "UPDATE postDB SET privateFeedback = '' WHERE title = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, title);
	        pstmt.executeUpdate();
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: void updatePassword(String username, String password) </p>
 *
 * <p> Description: Update the password of a user given that user's username and the new password.</p>
 *
 * @param username is the username of the user
 *
 * @param password is the new password for the user
 * 
 */
	public void updatePassword(String username, String password) {
	    String query = "UPDATE userDB SET password = ? WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, password);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentPassword = password;
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: String getFirstName(String username) </p>
 *
 * <p> Description: Get the first name of a user given that user's username.</p>
 *
 * @param username is the username of the user
 *
 * @return the first name of a user given that user's username
 * 
 */
	public String getFirstName(String username) {
		String query = "SELECT firstName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return rs.getString("firstName"); }
	    } catch (SQLException e) { e.printStackTrace(); }
		return null;
	}

/*******
 * <p> Method: void updateFirstName(String username, String firstName) </p>
 *
 * <p> Description: Update the first name of a user given that user's username and the new first name.</p>
 *
 * @param username is the username of the user
 *
 * @param firstName is the new first name for the user
 * 
 */
	public void updateFirstName(String username, String firstName) {
	    String query = "UPDATE userDB SET firstName = ? WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, firstName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentFirstName = firstName;
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: String getMiddleName(String username) </p>
 *
 * <p> Description: Get the middle name of a user given that user's username.</p>
 *
 * @param username is the username of the user
 *
 * @return the middle name of a user given that user's username
 * 
 */
	public String getMiddleName(String username) {
		String query = "SELECT MiddleName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return rs.getString("middleName"); }
	    } catch (SQLException e) { e.printStackTrace(); }
		return null;
	}

/*******
 * <p> Method: void updateMiddleName(String username, String middleName) </p>
 *
 * <p> Description: Update the middle name of a user given that user's username and the new middle name.</p>
 *
 * @param username is the username of the user
 * 
 * @param middleName is the new middle name for the user
 * 
 */
	public void updateMiddleName(String username, String middleName) {
	    String query = "UPDATE userDB SET middleName = ? WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, middleName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentMiddleName = middleName;
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: String getLastName(String username) </p>
 *
 * <p> Description: Get the last name of a user given that user's username.</p>
 *
 * @param username is the username of the user
 *
 * @return the last name of a user given that user's username
 * 
 */
	public String getLastName(String username) {
		String query = "SELECT LastName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return rs.getString("lastName"); }
	    } catch (SQLException e) { e.printStackTrace(); }
		return null;
	}

/*******
 * <p> Method: void updateLastName(String username, String lastName) </p>
 *
 * <p> Description: Update the last name of a user given that user's username and the new last name.</p>
 *
 * @param username is the username of the user
 * 
 * @param lastName is the new last name for the user
 * 
 */
	public void updateLastName(String username, String lastName) {
	    String query = "UPDATE userDB SET lastName = ? WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, lastName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentLastName = lastName;
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: String getPreferredFirstName(String username) </p>
 *
 * <p> Description: Get the preferred first name of a user given that user's username.</p>
 *
 * @param username is the username of the user
 *
 * @return the preferred first name of a user given that user's username
 * 
 */
	public String getPreferredFirstName(String username) {
		String query = "SELECT preferredFirstName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return rs.getString("preferredFirstName"); }
	    } catch (SQLException e) { e.printStackTrace(); }
		return null;
	}

/*******
 * <p> Method: void updatePreferredFirstName(String username, String preferredFirstName) </p>
 *
 * <p> Description: Update the preferred first name of a user given that user's username and
 * 		the new preferred first name.</p>
 *
 * @param username is the username of the user
 * 
 * @param preferredFirstName is the new preferred first name for the user
 * 
 */
	public void updatePreferredFirstName(String username, String preferredFirstName) {
	    String query = "UPDATE userDB SET preferredFirstName = ? WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, preferredFirstName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentPreferredFirstName = preferredFirstName;
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: String getEmailAddress(String username) </p>
 *
 * <p> Description: Get the email address of a user given that user's username.</p>
 *
 * @param username is the username of the user
 *
 * @return the email address of a user given that user's username
 * 
 */
	public String getEmailAddress(String username) {
		String query = "SELECT emailAddress FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return rs.getString("emailAddress"); }
	    } catch (SQLException e) { e.printStackTrace(); }
		return null;
	}

/*******
 * <p> Method: void updateEmailAddress(String username, String emailAddress) </p>
 *
 * <p> Description: Update the email address of a user given that user's username and
 * 		the new email address.</p>
 *
 * @param username is the username of the user
 * 
 * @param emailAddress is the new email address for the user
 * 
 */
	public void updateEmailAddress(String username, String emailAddress) {
	    String query = "UPDATE userDB SET emailAddress = ? WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, emailAddress);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentEmailAddress = emailAddress;
	    } catch (SQLException e) { e.printStackTrace(); }
	}

/*******
 * <p> Method: boolean getUserAccountDetails(String username) </p>
 *
 * <p> Description: Get all the attributes of a user given that user's username and populate
 * 		the current user fields of this class.</p>
 *
 * @param username is the username of the user
 *
 * @return true if the get is successful, else false
 * 
 */
	public boolean getUserAccountDetails(String username) {
		String query = "SELECT * FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();			
			rs.next();
	    	currentUsername = rs.getString(2);
	    	currentPassword = rs.getString(3);
	    	currentFirstName = rs.getString(4);
	    	currentMiddleName = rs.getString(5);
	    	currentLastName = rs.getString(6);
	    	currentPreferredFirstName = rs.getString(7);
	    	currentEmailAddress = rs.getString(8);
	    	currentAdminRole = rs.getBoolean(9);
	    	currentStudent = rs.getBoolean(10);
	    	currentStaff = rs.getBoolean(11);
	    	currentOneTimePassword = rs.getString(12);
			return true;
	    } catch (SQLException e) { return false; }
	}

/*******
 * <p> Method: boolean updateUserRole(String username, String role, String value) </p>
 *
 * <p> Description: Update a specified role for a specified user and set the corresponding
 * 		current user attribute.</p>
 *
 * @param username is the username of the user
 * 
 * @param role is a string that specifies the role to update ("Admin", "Student", or "Staff")
 *
 * @param value is a string specifying "true" or "false" for the role
 *
 * @return true if the update was successful, else false
 * 
 */
	public boolean updateUserRole(String username, String role, String value) {
		if (role.compareTo("Admin") == 0) {
			String query = "UPDATE userDB SET adminRole = ? WHERE userName = ?";
			try (PreparedStatement pstmt = connection.prepareStatement(query)) {
				pstmt.setString(1, value); pstmt.setString(2, username);
				pstmt.executeUpdate();
				currentAdminRole = value.compareTo("true") == 0;
				return true;
			} catch (SQLException e) { return false; }
		}
		if (role.compareTo("Student") == 0) {
			String query = "UPDATE userDB SET Student = ? WHERE userName = ?";
			try (PreparedStatement pstmt = connection.prepareStatement(query)) {
				pstmt.setString(1, value); pstmt.setString(2, username);
				pstmt.executeUpdate();
				currentStudent = value.compareTo("true") == 0;
				return true;
			} catch (SQLException e) { return false; }
		}
		if (role.compareTo("Staff") == 0) {
			String query = "UPDATE userDB SET Staff = ? WHERE userName = ?";
			try (PreparedStatement pstmt = connection.prepareStatement(query)) {
				pstmt.setString(1, value); pstmt.setString(2, username);
				pstmt.executeUpdate();
				currentStaff = value.compareTo("true") == 0;
				return true;
			} catch (SQLException e) { return false; }
		}
		return false;
	}

/*******
* <p> Method: updateOneTimePassword(String username, String otp) </p>
*
* <p> Description: Updates the one time password field for a given user. </p>
*
* @param username specifies the user to update their one time password
* @param otp specifies the one time password to be stored
*
*/
	public void updateOneTimePassword(String username, String otp) {
		String query = "UPDATE userDB SET oneTimePassword = ? WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, otp); pstmt.setString(2, username);
			pstmt.executeUpdate();
			currentOneTimePassword = otp;
		} catch (SQLException e) { e.printStackTrace(); }
	}

/*******
* <p> Method: clearOneTimePassword(String username) </p>
*
* <p> Description: Clears the one time password field for a given user by setting it to null. </p>
*
* @param username specifies the user whose one time password should be cleared
*
*/
	public void clearOneTimePassword(String username) {
		updateOneTimePassword(username, null);	
	}

/*******
* <p> Method: generateOneTimePassword(String username) </p>
*
* <p> Description: Given a username, this method generates a one time password and stores
* it in the given user's one time password field. </p>
*
* @param username specifies the user to generate a one time password for
*
* @return the generated one time password string
*
*/
	public String generateOneTimePassword(String username) {
		String otp = UUID.randomUUID().toString().substring(0,8);
		updateOneTimePassword(username, otp);
		return otp;
	}

	// Attribute getters for the current user

/*******
 * <p> Method: String getCurrentUsername() </p>
 *
 * <p> Description: Get the current user's username.</p>
 *
 * @return the username value is returned
 * 
 */
	public String getCurrentUsername() { return currentUsername; }

/*******
 * <p> Method: String getCurrentPassword() </p>
 *
 * <p> Description: Get the current user's password.</p>
 *
 * @return the password value is returned
 * 
 */
	public String getCurrentPassword() { return currentPassword; }

/*******
 * <p> Method: String getCurrentFirstName() </p>
 *
 * <p> Description: Get the current user's first name.</p>
 *
 * @return the first name value is returned
 * 
 */
	public String getCurrentFirstName() { return currentFirstName; }

/*******
 * <p> Method: String getCurrentMiddleName() </p>
 *
 * <p> Description: Get the current user's middle name.</p>
 *
 * @return the middle name value is returned
 * 
 */
	public String getCurrentMiddleName() { return currentMiddleName; }

/*******
 * <p> Method: String getCurrentLastName() </p>
 *
 * <p> Description: Get the current user's last name.</p>
 *
 * @return the last name value is returned
 * 
 */
	public String getCurrentLastName() { return currentLastName; }

/*******
 * <p> Method: String getCurrentPreferredFirstName() </p>
 *
 * <p> Description: Get the current user's preferred first name.</p>
 *
 * @return the preferred first name value is returned
 * 
 */
	public String getCurrentPreferredFirstName() { return currentPreferredFirstName; }

/*******
 * <p> Method: String getCurrentEmailAddress() </p>
 *
 * <p> Description: Get the current user's email address.</p>
 *
 * @return the email address value is returned
 * 
 */
	public String getCurrentEmailAddress() { return currentEmailAddress; }

/*******
 * <p> Method: boolean getCurrentAdminRole() </p>
 *
 * <p> Description: Get the current user's Admin role attribute.</p>
 *
 * @return true if this user plays an Admin role, else false
 * 
 */
	public boolean getCurrentAdminRole() { return currentAdminRole; }

/*******
 * <p> Method: boolean getCurrentStudent() </p>
 *
 * <p> Description: Get the current user's Student role attribute.</p>
 *
 * @return true if this user plays a Student role, else false
 * 
 */
	public boolean getCurrentStudent() { return currentStudent; }

/*******
 * <p> Method: boolean getCurrentStaff() </p>
 *
 * <p> Description: Get the current user's Staff role attribute.</p>
 *
 * @return true if this user plays a Staff role, else false
 * 
 */
	public boolean getCurrentStaff() { return currentStaff; }

/*******
 * <p> Method: String getCurrentOneTimePassword() </p>
 *
 * <p> Description: Get the current user's one time password.</p>
 *
 * @return the one time password value is returned
 * 
 */
	public String getCurrentOneTimePassword() { return currentOneTimePassword; }

/*******
 * <p> Debugging method</p>
 *
 * <p> Description: Debugging method that dumps the userDB table to the console.</p>
 *
 * @throws SQLException if there is an issue accessing the database.
 *
 */
	public void dump() throws SQLException {
		String query = "SELECT * FROM userDB";
		ResultSet resultSet = statement.executeQuery(query);
		ResultSetMetaData meta = resultSet.getMetaData();
		while (resultSet.next()) {
			for (int i = 0; i < meta.getColumnCount(); i++) {
				System.out.println(meta.getColumnLabel(i + 1) + ": " + resultSet.getString(i + 1));
			}
			System.out.println();
		}
		resultSet.close();
	}

/*******
 * <p> Method: void closeConnection()</p>
 *
 * <p> Description: Closes the database statement and connection.</p>
 *
 */
	public void closeConnection() {
		try { if(statement!=null) statement.close(); } catch(SQLException se2) { se2.printStackTrace(); }
		try { if(connection!=null) connection.close(); } catch(SQLException se) { se.printStackTrace(); }
	}

/*******
 * <p> Method: boolean removeUser(String username)</p>
 *
 * <p> Description: Permanently removes a user from the database.</p>
 *
 * @param username is the username of the user to remove
 *
 * @return true if the user is removed, else false
 *
 */
	public boolean removeUser(String username) {
		String query = "DELETE FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        pstmt.executeUpdate();
	        return true;
		} catch (SQLException e) { return false; }
	}

/*******
 * <p> Method: List<String[]> getAllInvitations() </p>
 * 
 * <p> Description: Gets all the invitation codes; each record is returned as a string array
 * containing the invitation code, email address, role, and expiration time.</p>
 * 
 * @return a list of String arrays, each containing the code, emailAddress, role, and
 *         expirationTime. Returns an empty list if there are no invitations or an error occurs.
 * 
 */
	public List<String[]> getAllInvitations() {
		List<String[]> invitations = new ArrayList<>();
		String query = "SELECT code, emailAddress, role, expirationTime FROM InvitationCodes";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				String[] row = new String[4];
				row[0] = rs.getString("code");
				row[1] = rs.getString("emailAddress");
				row[2] = rs.getString("role");
				Timestamp expTime = rs.getTimestamp("expirationTime");
				row[3] = expTime.toString().substring(0, 19);
				invitations.add(row);
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return invitations;
	}

/*******
 * <p> Method: User getUserFromUserName(String username)</p>
 *
 * <p> Description: Creates a User entity from database info for a given username. </p>
 *
 * @param username is the username of the user
 *
 * @return a populated User entity if successful, or null if the user is not found
 *
 */
	public User getUserFromUserName(String username) {
		String query = "SELECT password, firstName, middleName, lastName, preferredFirstName, "
				+ "emailAddress, adminRole, Student, Staff FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        rs.next();
	        User user = new User();
	        user.setUserName(username);
	        user.setPassword(rs.getString("password"));
	        user.setFirstName(rs.getString("firstName"));
	        user.setMiddleName(rs.getString("middleName"));
	        user.setLastName(rs.getString("lastName"));
	        user.setPreferredFirstName(rs.getString("preferredFirstName"));
	        user.setEmailAddress(rs.getString("emailAddress"));
	        user.setAdminRole(rs.getBoolean("adminRole"));
	        user.setStudentUser(rs.getBoolean("Student"));
	        user.setStaffUser(rs.getBoolean("Staff"));
	        return user;
		} catch (SQLException e) { return null; }
	}

/*******
 * <p> Method: ArrayList<Post> getPosts() </p>
 * 
 * <p> Description: Gets all the posts as stored in postDB.</p>
 * 
 * @return a list of posts, each containing the author, title, description, thread, grade,
 *         and feedback. Returns an empty list if there are no posts or an error occurs.
 * 
 */
	public ArrayList<Post> getPosts() {
		ArrayList<Post> posts = new ArrayList<Post>();
		String query = "SELECT title, description, authorUserName, thread, grade, feedback FROM postDB";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Post post = new Post(getUserFromUserName(rs.getString("authorUserName")),
					rs.getString("title"), rs.getString("description"), rs.getString("thread"));
				post.setGrade(rs.getInt("grade"));
				post.setFeedback(rs.getString("feedback"));
				posts.add(post);
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return posts;
	}

/*******
 * <p> Method: ArrayList<Post> getPosts(ArrayList<String> keyWords) </p>
 * 
 * <p> Description: Gets all the posts as stored in postDB that match any of the given
 * keywords. The search checks the post title, description, and author username
 * (case-insensitive). Each matching post is added at most once.</p>
 * 
 * @param keyWords is the list of keywords to search for
 * 
 * @return a list of posts matching the keywords, or an empty list if none are found
 *         or an error occurs.
 * 
 */
	public ArrayList<Post> getPosts(ArrayList<String> keyWords) {
	    ArrayList<Post> posts = new ArrayList<Post>();
	    String query = "SELECT title, description, authorUserName, thread, grade, feedback FROM postDB";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        ResultSet rs = pstmt.executeQuery();
	        while (rs.next()) {
	            boolean hasAdded = false;
	            Post post = new Post(getUserFromUserName(rs.getString("authorUserName")),
	                rs.getString("title"), rs.getString("description"), rs.getString("thread"));
	            post.setGrade(rs.getInt("grade"));
	            post.setFeedback(rs.getString("feedback"));
	            for (int i = 0; i < keyWords.size(); ++i) {
	                String lowerdesc = post.getDescription().toLowerCase();
	                String lowertitle = post.getTitle().toLowerCase();
	                String lowerauthor = post.getAuthor().getUserName().toLowerCase();
	                if ((lowerdesc.contains(keyWords.get(i)) || lowertitle.contains(keyWords.get(i)) ||
	                        lowerauthor.contains(keyWords.get(i))) && !hasAdded) {
	                    posts.add(post);
	                    hasAdded = true;
	                }
	            }
	        }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return posts;
	}

/*******
 * <p> Method: ArrayList<Post> getUserPosts(String username) </p>
 * 
 * <p> Description: Gets all posts authored by a specific user.</p>
 * 
 * @param username is the author's username to filter by
 * 
 * @return a list of posts by this user, or an empty list if none are found or an error occurs.
 * 
 */
	public ArrayList<Post> getUserPosts(String username) {
	    ArrayList<Post> posts = new ArrayList<Post>();
	    String query = "SELECT title, description, authorUserName, thread, grade, feedback FROM postDB WHERE authorUserName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        while (rs.next()) {
	            Post post = new Post(getUserFromUserName(rs.getString("authorUserName")),
	                rs.getString("title"), rs.getString("description"), rs.getString("thread"));
	            post.setGrade(rs.getInt("grade"));
	            post.setFeedback(rs.getString("feedback"));
	            posts.add(post);
	        }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return posts;
	}

/*******
 * <p> Method: ArrayList<Reply> getReplies() </p>
 * 
 * <p> Description: Gets all the replies as stored in replyDB.</p>
 * 
 * @return a list of replies, each containing the author, post title, and description.
 *         Returns an empty list if there are no replies or an error occurs.
 * 
 */
	public ArrayList<Reply> getReplies() {
		ArrayList<Reply> replies = new ArrayList<Reply>();
		String query = "SELECT postTitle, description, authorUserName FROM replyDB";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				replies.add(new Reply(getUserFromUserName(rs.getString("authorUserName")),
					rs.getString("postTitle"), rs.getString("description")));
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return replies;
	}

/*******
 * <p> Method: ArrayList<Reply> getReplies(String postTitle) </p>
 * 
 * <p> Description: Gets all replies associated with a specific post title.</p>
 * 
 * @param postTitle is the title of the post to filter replies by
 * 
 * @return a list of replies for the given post, or an empty list if none are found
 *         or an error occurs.
 * 
 */
	public ArrayList<Reply> getReplies(String postTitle) {
		ArrayList<Reply> replies = new ArrayList<Reply>();
		String query = "SELECT postTitle, description, authorUserName FROM replyDB";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (postTitle.compareTo(rs.getString("postTitle")) == 0) {
					replies.add(new Reply(getUserFromUserName(rs.getString("authorUserName")),
						rs.getString("postTitle"), rs.getString("description")));
				}
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return replies;
	}

/*******
 * <p> Method: ArrayList<Reply> getReplies(ArrayList<String> keyWords) </p>
 * 
 * <p> Description: Gets all the replies as stored in replyDB, filtered by keywords matched
 * against reply descriptions. Each matching reply is added at most once.</p>
 * 
 * @param keyWords is the list of keywords to match against reply descriptions
 * 
 * @return a list of matching replies, or an empty list if none are found or an error occurs.
 * 
 */
	public ArrayList<Reply> getReplies(ArrayList<String> keyWords) {
		ArrayList<Reply> replies = new ArrayList<Reply>();
		String query = "SELECT postTitle, description, authorUserName FROM replyDB";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				boolean hasAdded = false;
				Reply reply = new Reply(getUserFromUserName(rs.getString("authorUserName")),
					rs.getString("postTitle"), rs.getString("description"));
				for (int i = 0; i < keyWords.size(); ++i) {
					if (reply.getDescription().contains(keyWords.get(i)) && !hasAdded) {
						replies.add(reply);
						hasAdded = true;
					}
				}
			}
		} catch (SQLException e) { e.printStackTrace(); }
		return replies;
	}

/*******
 * <p> Method: int countPostsByKeyword(String keyword) </p>
 *
 * <p> Description: Returns the number of posts whose title or description
 *      contain the given keyword (case-insensitive). This method does not
 *      create Post objects, avoiding ReplyList initialization issues.</p>
 *
 * @param keyword the search term to match against post titles and descriptions
 *
 * @return the number of matching posts
 */
	public int countPostsByKeyword(String keyword) {
	    String query = "SELECT COUNT(*) AS count FROM postDB WHERE LOWER(title) LIKE ? OR LOWER(description) LIKE ?";
	    String search = "%" + keyword.toLowerCase() + "%";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, search);
	        pstmt.setString(2, search);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) { return rs.getInt("count"); }
	    } catch (SQLException e) { e.printStackTrace(); }
	    return 0;
	}
}