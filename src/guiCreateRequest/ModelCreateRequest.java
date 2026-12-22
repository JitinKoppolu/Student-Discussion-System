package guiCreateRequest;

import entityClasses.Post;
import entityClasses.User;


/*******
 * <p> Title: ModelCreatePost Class. </p>
 * 
 * <p> Description:
 * Represents the data model for the Create Post feature.
 * This class defines the structure of a post being created
 * and serves as an abstraction between the controller and
 * the underlying database layer.
 * </p>
 * 
 * <p> User Stories Supported:
 * - Students can create posts with a title, description, and thread.
 * </p>
 * 
 * <p> Design Rationale:
 * Although most data operations are handled by the Database class,
 * this model class provides a clear separation of concerns in the MVC
 * architecture and can be extended in the future for additional
 * validation or data handling logic.
 * </p>
 * @author Nayana Nona Dinamoni
 * 
 * @version 1.00		2026-02-18 Initial version
 */

public class ModelCreateRequest {

    /**
     * The user creating the post.
     * Source: Provided by the logged-in session (ViewCreatePost.theUser).
     * Rationale: Needed to associate the post with its author.
     */
    private User author;

    /**
     * The title of the post.
     * Source: Entered by user via GUI text field.
     * Rationale: Used to identify and summarize the post.
     */
    private String title;

    /**
     * The description/content of the post.
     * Source: Entered by user via GUI text area.
     * Rationale: Contains the main body of the post.
     */
    private String description;

    /**
     * The thread/category of the post.
     * Source: Selected via dropdown (ComboBox in View).
     * Rationale: Organizes posts into topics (e.g., Homework, Exams).
     */
    private String thread;

    /**
     * Constructs a ModelCreatePost object.
     */
    public ModelCreateRequest(User author, String title, String description, String thread) {
        this.author = author;
        this.title = title;
        this.description = description;
        this.thread = thread;
    }

    // Getters (important for Javadoc completeness)

    public User getAuthor() { return author; }

    public String getTitle() { return title; }

    public String getDescription() { return description; }

    public String getThread() { return thread; }
}