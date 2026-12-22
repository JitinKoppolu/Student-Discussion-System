package guiCreateThread;

import entityClasses.User;

/*******
 * <p> Title: ModelCreateThread Class. </p>
 *
 * <p> Description: Represents the data model for the Create Thread feature.
 * A thread is a named category created by a staff member that students use to
 * label and sort their posts. </p>
 *
 * <p> User Stories Supported:
 * - As a staff member, I can create discussion threads with which students can
 *   label and sort their posts by.
 * </p>
 *
 * @author Annie Payne
 *
 */
public class ModelCreateThread {

    private User author;
    private String name;
    private String description;

    public ModelCreateThread(User author, String name, String description) {
        this.author = author;
        this.name = name;
        this.description = description;
    }

    public User getAuthor() { return author; }
    public String getName() { return name; }
    public String getDescription() { return description; }
}
