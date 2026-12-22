/**
 * Package: guiUpdatePost
 * 
 * Purpose:
 * Implements the Model-View-Controller (MVC) architecture for updating
 * existing posts in the Student Discussion System. Allows users to modify
 * post titles, descriptions, and threads.
 * 
 * User Stories Supported:
 * - As a student, I can edit/update my posts.
 * - As a student, I can post to different threads (default = "General").
 * - As a student, I can ensure my post title remains unique when updating.
 * 
 * MVC Design:
 * - ModelUpdatePost: Represents editable post data
 * - ViewUpdatePost: Displays the user interface for editing posts
 * - ControllerUpdatePost: Handles validation, updates, and database interactions
 * 
 * Rationale:
 * Ensures data consistency and integrity while allowing users to refine
 * and improve their posts after creation.
 */
package guiUpdatePost;