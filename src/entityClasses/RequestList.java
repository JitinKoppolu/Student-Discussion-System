package entityClasses;

import java.util.ArrayList;

import database.Database;

/*******
 * <p> Title: RequestList Class </p>
 * 
 * <p> Description: This RequestList class represents a list of requests entity in the system.
 * It contains the list of appropriate requests and whether or not the stored requests are 
 * open or closed. </p>
 * 
 * @author Joshua Whipple
 * 
 * 
 */

public class RequestList {
	/**
	 * These are the private attributes for this entity object
	 */
	/**
	 * requests is the ArrayList of stored requests, either open or closed
	 */
	private ArrayList<Request> requests;
	/**
	 * closed stores whether the stored requests are open or closed
	 */
    private boolean closed;
    /**
     * db is the Database connection that the methods use
     */
	private Database db;
    
    /*****
     * <p> Method: RequestList() </p>
     * 
     * <p> Description: This constructor is used to list requests depending on the closed status of the requests. </p>
     * 
     * @param db is the Database connection that will be used by this class' methods
     * @param closed determines whether or not this list consists of all open or closed requests
     */
    public RequestList(Database db, boolean closed) {
    	this.closed = closed;
    	this.db = db;
    	this.requests = db.getRequests(closed);
    }
    
    /*****
     * <p> Method: void update() </p>
     * 
     * <p> Description: This method updates the list of requests using the db attribute. </p>
     * 
     */
    public void update() { this.requests = db.getRequests(closed); }
    
    /*****
     * <p> Method: Request getRequest() </p>
     * 
     * <p> Description: This getter returns a specific request from a set of parameters. </p>
     * 
     * @param title is the String title of the request
     * @param description is the String description of the request
     * @param author is the User that authored this request
     * 
     * @return the specific request
     * 
     */
    // Gets the a specific request.
    public Request getRequest(String title, String description, User author) {
    	Request current;
    	for (int i = 0; i < requests.size(); ++i) {
    		current = requests.get(i);
    		System.out.println(current.getTitle() + " " + current.getDescription() + " " + current.getAuthor().getUserName());
    		System.out.println(title + " " + description + " " + author.getUserName());
    		System.out.println(current.getTitle().compareTo(title));
    		System.out.println(current.getDescription().compareTo(description));
    		System.out.println(current.getAuthor().getUserName().compareTo(author.getUserName()));
    		if ((current.getTitle().compareTo(title) == 0) && (current.getDescription().compareTo(description) == 0) 
    				&& (current.getAuthor().getUserName().compareTo(author.getUserName()) == 0)) {
    			return current;
    		}
    	}
    	return null;
    }
    
    /*****
     * <p> Method: ArrayList<Request> getRequests() </p>
     * 
     * <p> Description: This getter returns the list of requests. </p>
     * 
     * @return the stored ArrayList of requests
     * 
     */
    // Gets the current list of requests.
    public ArrayList<Request> getRequests() { return requests; }
    
    /*****
     * <p> Method: boolean getClosed() </p>
     * 
     * <p> Description: This getter returns the closed status of the listed requests. </p>
     * 
     * @return boolean of closed status of listed requests.
     * 
     */
    // Gets the closed status of the listed requests.
    public boolean getClosed() { return closed; }   
    
    /*****
     * <p> Method: int getCount() </p>
     * 
     * <p> Description: This getter returns the number of listed requests. </p>
     * 
     * @return integer of the count of requests
     * 
     */
    // Gets the closed status of the listed requests.
    public int getCount() { return requests.size(); }
}
