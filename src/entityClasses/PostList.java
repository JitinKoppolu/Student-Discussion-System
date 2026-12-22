package entityClasses;

import java.util.ArrayList;

/*******
 * <p> Title: PostList Class </p>
 * 
 * <p> Description: This PostList class represents a list of posts entity in the system, or all the posts as the
 *  result of a search. It contains the list of appropriate posts and any search terms used. </p>
 * 
 * @author Joshua Whipple
 * 
 * 
 */

public class PostList {
	/*
	 * These are the private attributes for this entity object
	 */
	private ArrayList<Post> posts;
    private ArrayList<String> keyWords;
    
    /*****
     * <p> Method: PostList() </p>
     * 
     * <p> Description: This constructor is used to list posts with no search restrictions. </p>
     */
    public PostList() {
    	this.posts = applicationMain.FoundationsMain.database.getPosts();
    }
    
    /*****
     * <p> Method: PostList(String keyWord) </p>
     * 
     * <p> Description: This constructor is used to list posts with one or more search restrictions. </p>
     * 
     * @param keyWord specifies the list's search restrictions
     * 
     */
    public PostList(String keyWord) {
    	// Split keyWord into its different keywords
    	
    	this.keyWords = new ArrayList<>();
    	
    	String[] keyWords = keyWord.split(",");
    	
    	// Add the keyWords to this lists keywords
    	for (int i = 0; i < keyWords.length; ++i) {
    		String k = keyWords[i].strip().toLowerCase();
    		if(!k.isEmpty()) {
    		this.keyWords.add(k);}
    	}
    	
    	this.posts = applicationMain.FoundationsMain.database.getPosts(this.keyWords);
    }
    
    public PostList (User author) {
    	this.posts = applicationMain.FoundationsMain.database.getUserPosts(author.getUserName());
    }
    
    /*****
     * <p> Method: ArrayList\<Post\> getPosts() </p>
     * 
     * <p> Description: This getter returns the list of posts. </p>
     * 
     * @return the stored ArrayList of posts
     * 
     */
    // Gets the current list of posts.
    public ArrayList<Post> getPosts() { return posts; }
    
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
