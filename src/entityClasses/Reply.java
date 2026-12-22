package entityClasses;

/*******
 * <p> Title: Reply Class </p>
 * 
 * <p> Description: This Reply class represents a reply entity in the system. It contains the reply's
 *  details such as author and description. </p>
 * 
 * @author Joshua Whipple
 * 
 * 
 */

public class Reply {
	/*
	 * These are the private attributes for this entity object
	 */
	private User author;
	private String postTitle;
    private String description;
    
    /*****
     * <p> Method: Reply() </p>
     * 
     * <p> Description: This default constructor is not used in this system. </p>
     */
    public Reply() {
    	
    }
    
    /*****
     * <p> Method: Reply(String author, String description) </p>
     * 
     * <p> Description: This constructor is used to establish reply entity objects. </p>
     * 
     * @param author specifies the author account for this reply
     * 
     * @param postTitle specifies the title of the post this reply is attached to
     * 
     * @param description specifies the reply's main text for this reply
     * 
     */
    public Reply(User author, String postTitle, String description) {
    	this.author = author;
    	this.postTitle = postTitle;
    	this.description = description;
    }
    
    /*****
     * <p> Method: void setAuthor(User author) </p>
     * 
     * <p> Description: This setter defines the author attribute. </p>
     * 
     * @param author is a User that specifies the account posting this reply.
     * 
     */
    // Sets the author account of this reply
    public void setAuthor(User author) {
    	this.author = author;
    }
    
    /*****
     * <p> Method: void setPostTitle(String postTitle) </p>
     * 
     * <p> Description: This setter defines the post title attribute. </p>
     * 
     * @param postTitle is a String that specifies the post title attached to this reply.
     * 
     */
    // Sets the post title this reply is replied to
    public void setPostTitle(String postTitle) {
    	this.postTitle = postTitle;
    }
    
    /*****
     * <p> Method: void setDescription(String description) </p>
     * 
     * <p> Description: This setter defines the description attribute. </p>
     * 
     * @param description is a String that specifies the main text of this reply.
     * 
     */
    // Sets the description of this reply
    public void setDescription(String description) {
    	this.description = description;
    }
    
    /*****
     * <p> Method: User getAuthor() </p>
     * 
     * <p> Description: This getter returns the author. </p>
     * 
     * @return a User of the author account
     * 
     */
    // Gets the current value of the author.
    public User getAuthor() { return author; }
    
    /*****
     * <p> Method: String getPostTitle() </p>
     * 
     * <p> Description: This getter returns the post title. </p>
     * 
     * @return a String of the post title
     * 
     */
    // Gets the current value of the description.
    public String getPostTitle() { return postTitle; }
    
    /*****
     * <p> Method: String getDescription() </p>
     * 
     * <p> Description: This getter returns the description. </p>
     * 
     * @return a String of the description
     * 
     */
    // Gets the current value of the description.
    public String getDescription() { return description; }
    
}
