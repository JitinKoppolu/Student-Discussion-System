package entityClasses;

import java.util.ArrayList;

/*******
 * <p> Title: ReplyList Class </p>
 * 
 * <p> Description: This ReplyList class represents a list of reply entity in the system, or all the replies as the
 *  result of a search. It contains the list of appropriate replies and any search terms used. </p>
 * 
 * @author Joshua Whipple
 * 
 * 
 */

public class ReplyList {
	/*
	 * These are the private attributes for this entity object
	 */
	private ArrayList<Reply> replies;
    private ArrayList<String> keyWords;
    
    /*****
     * <p> Method: ReplyList() </p>
     * 
     * <p> Description: This constructor is used to list replies with no search restrictions. </p>
     */
    public ReplyList() {
    	this.replies = applicationMain.FoundationsMain.database.getReplies();
    }
    
    /*****
     * <p> Method: ReplyList(String author, String title, String description) </p>
     * 
     * <p> Description: This constructor is used to list replies with one or more search restrictions. </p>
     * 
     * @param keyWord specifies the list's search restrictions
     * 
     */
    public ReplyList(String keyWord) {
    	// Split keyWord into its different keywords
    	String[] keyWords = keyWord.split(",");
    	
    	// Add the keyWords to this lists keywords
    	for (int i = 0; i < keyWords.length; ++i) {
    		this.keyWords.add(keyWords[i].strip());
    	}
    	
    	this.replies = applicationMain.FoundationsMain.database.getReplies(this.keyWords);
    }
    
    /*****
     * <p> Method: ArrayList\<Reply\> getReplies() </p>
     * 
     * <p> Description: This getter returns the list of replies. </p>
     * 
     * @return the stored ArrayList of replies
     * 
     */
    // Gets the current list of replies.
    public ArrayList<Reply> getReplies() { return replies; }
    
    /*****
     * <p> Method: void getRepliesForPost(String postTitle) </p>
     * 
     * <p> Description: This method updates the reply list to hold all replies for specific post. </p>
     * 
     */
    // Gets the current list of replies.
    public void getRepliesForPost(String postTitle) { 
    	this.replies = applicationMain.FoundationsMain.database.getReplies(postTitle);
    }
    
    /*****
     * <p> Method: int getReplyCount() </p>
     * 
     * <p> Description: This getter returns the number of replies. </p>
     * 
     * @return the number of replies
     * 
     */
    // Gets the current list of replies.
    public int getReplyCount() { return replies.size(); }
    
    
    /*****
     * <p> Method: Reply getReplyCount(int index) </p>
     * 
     * <p> Description: This getter returns a single reply from an index. </p>
     * 
     * @return the reply stored at the appropriate index
     * 
     */
    // Gets the current list of replies.
    public Reply getReply(int index) { return replies.get(index); }
    
    /*****
     * <p> Method: ArrayList\<String\> getKeyWords() </p>
     * 
     * <p> Description: This getter returns the list of keywords. </p>
     * 
     * @return the stored ArrayList of keywords
     * 
     */
    // Gets the current list of keywords.
    public ArrayList<String> getKeyWords() { return keyWords; }
    
    /*****
     * <p> Method: int getKeyWordsCount() </p>
     * 
     * <p> Description: This getter returns the number of keywords. </p>
     * 
     * @return a count of current keywords
     * 
     */
    // Gets the current number of keywords.
    public int getKeyWordsCount() { return keyWords.size(); }
    
}
