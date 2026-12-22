/**
 * Package: guiSearchKeywords
 * 
 * Purpose:
 * Implements the Model-View-Controller (MVC) architecture for searching
 * posts using keywords. Displays matching posts along with reply counts
 * and unread indicators.
 * 
 * User Stories Supported:
 * - As a student, I can search for posts using keywords.
 * - As a student, I can view posts matching specified keywords.
 * - As a student, I can see reply counts and unread replies.
 * - As a student, I can avoid rereading posts I have already seen.
 * 
 * MVC Design:
 * - ModelSearchKeywords: Represents filtered post data retrieved from the database
 * - ViewSearchKeywords: Displays search results and handles user interface elements
 * - ControllerSearchKeywords: Processes search input, validation, and navigation logic
 * 
 * Rationale:
 * Improves usability and efficiency by enabling students to quickly locate
 * relevant discussions and track unread activity.
 */
package guiSearchKeywords;