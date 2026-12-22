package entityClasses;

import java.sql.Timestamp;

/*******
 * <p> Title: Feedback Class </p>
 * 
 * <p> Description: Represents private feedback between staff and recipients. This is kept
 * separate from public replies and threads. </p>
 * 
 * @author Venkata Koppolu
 * @version 1.00		2026-04-13 Initial version
 */
public class Feedback {

	private String sender;
	private String recipient;
	private String postTitle;
	private String replyDescription;
	private String message;
	private Timestamp createdAt;
	
	/*****
	 * <p> Method: Feedback() </p>
	 * 
	 * <p> Description: Default constructor is unused. </p>
	 */
	public Feedback() {
	}
	
	/*****
	 * <p> Method: Feedback(String sender, String recipient, String postTitle,
	 * 		String replyDescription, String message, Timestamp createdAt) </p>
	 * 
	 * <p> Description: Constructs a feedback entity. </p>
	 */
	public Feedback(String sender, String recipient, String postTitle,
			String replyDescription, String message, Timestamp createdAt) {
		this.sender = sender;
		this.recipient = recipient;
		this.postTitle = postTitle;
		this.replyDescription = replyDescription;
		this.message = message;
		this.createdAt = createdAt;
	}
	
	public String getSender() { return sender; }
	public String getRecipient() { return recipient; }
	public String getPostTitle() { return postTitle; }
	public String getReplyDescription() { return replyDescription; }
	public String getMessage() { return message; }
	public Timestamp getCreatedAt() { return createdAt; }
}
