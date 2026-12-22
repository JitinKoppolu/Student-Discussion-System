package guiCreateThread;

import entityClasses.User;

/*******
 * <p> Title: ControllerCreateThread Class. </p>
 *
 * <p> Description: Controller for the Create Thread page. Validates the thread
 * name and description, persists the thread via the Database, and handles
 * navigation actions. </p>
 *
 * @author Annie Payne
 *
 */
public class ControllerCreateThread {

    /**********
     * Validates the thread fields and, on success, inserts it into the database.
     *
     * @param author      the staff user creating the thread
     * @param name        the thread name entered by the user
     * @param description the thread description entered by the user
     *
     * @return empty String on success, otherwise a user-facing error message
     */
    protected static String createThread(User author, String name, String description) {
        if (name == null || name.trim().isEmpty()) {
            return "Error: Thread name cannot be empty.";
        }
        if (name.length() > 60) {
            return "Error: Thread name is over 60 characters.";
        }
        if (description == null) description = "";
        if (description.length() > 4000) {
            return "Error: Thread description is over 4000 characters.";
        }
        if (ViewCreateThread.theDatabase.threadExists(name.trim())) {
            return "Error: A thread with that name already exists.";
        }

        return ViewCreateThread.theDatabase.createThread(
                name.trim(), description, author.getUserName());
    }

    protected static void performReturn() {
        guiStaff.ViewStaffHome.displayStaffHome(
                ViewCreateThread.theStage,
                ViewCreateThread.theUser);
    }

    protected static void performLogout() {
        guiUserLogin.ViewUserLogin.displayUserLogin(ViewCreateThread.theStage);
    }

    protected static void performQuit() {
        System.exit(0);
    }
}
