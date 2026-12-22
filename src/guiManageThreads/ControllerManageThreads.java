package guiManageThreads;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

/*******
 * <p> Title: ControllerManageThreads Class. </p>
 *
 * <p> Description: Controller for the Manage Threads list page and detail page.
 * Provides actions to open a thread's detail view, renaming and deleting a thread. </p>
 *
 * @author Annie Payne
 */
public class ControllerManageThreads {

    /**********
     * Opens the detail view for the given thread name.
     */
    protected static void openThread(String threadName) {
        ModelManageThreads.selectedThread = threadName;
        ViewManageThreads.displayThreadDetail(
                ViewManageThreads.theStage,
                ViewManageThreads.theUser,
                threadName);
    }

    /**********
     * Prompts for a new name and renames the currently selected thread, cascading
     * the change to every post that used the old name. Returns to the list view on
     * success.
     */
    protected static void performRename(String oldName) {
        TextInputDialog dialog = new TextInputDialog(oldName);
        dialog.setTitle("Rename Thread");
        dialog.setHeaderText("Rename \"" + oldName + "\"");
        dialog.setContentText("New thread name:");
        Optional<String> result = dialog.showAndWait();

        if (!result.isPresent()) return;

        String newName = result.get().trim();
        String error = ViewManageThreads.theDatabase.renameThread(oldName, newName);
        if (error.isEmpty()) {
            Alert ok = new Alert(AlertType.INFORMATION,
                    "Thread renamed. All posts using the old name now use the new name.");
            ok.setHeaderText("Thread Renamed");
            ok.showAndWait();
            ViewManageThreads.displayManageThreads(
                    ViewManageThreads.theStage,
                    ViewManageThreads.theUser);
        } else {
            Alert fail = new Alert(AlertType.ERROR, error);
            fail.setHeaderText("Rename Failed");
            fail.showAndWait();
        }
    }

    /**********
     * Confirms then deletes the currently selected thread along with every post
     * (and their replies) that was labeled with this thread. Returns to the list
     * view on success.
     */
    protected static void performDelete(String name, int affectedPosts) {
        Alert confirm = new Alert(AlertType.CONFIRMATION,
                "This will delete the \"" + name + "\" thread and permanently "
                + "delete " + affectedPosts + " post(s) (and all their replies). Continue?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Delete Thread and Its Posts?");
        Optional<ButtonType> choice = confirm.showAndWait();
        if (!choice.isPresent() || choice.get() != ButtonType.OK) return;

        String error = ViewManageThreads.theDatabase.deleteThread(name);
        if (error.isEmpty()) {
            Alert ok = new Alert(AlertType.INFORMATION,
                    "Thread and its posts have been deleted.");
            ok.setHeaderText("Thread Deleted");
            ok.showAndWait();
            ViewManageThreads.displayManageThreads(
                    ViewManageThreads.theStage,
                    ViewManageThreads.theUser);
        } else {
            Alert fail = new Alert(AlertType.ERROR, error);
            fail.setHeaderText("Delete Failed");
            fail.showAndWait();
        }
    }

    protected static void performReturnToList() {
        ViewManageThreads.displayManageThreads(
                ViewManageThreads.theStage,
                ViewManageThreads.theUser);
    }

    protected static void performReturnToStaffHome() {
        guiStaff.ViewStaffHome.displayStaffHome(
                ViewManageThreads.theStage,
                ViewManageThreads.theUser);
    }

    protected static void performLogout() {
        guiUserLogin.ViewUserLogin.displayUserLogin(ViewManageThreads.theStage);
    }

    protected static void performQuit() {
        System.exit(0);
    }
}
