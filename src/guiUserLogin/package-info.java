/**
 * Package: guiUserLogin
 * 
 * Purpose:
 * Implements the Model-View-Controller (MVC) architecture for user
 * authentication and login functionality. Allows users to securely
 * access the system and be directed to the appropriate role-based interface.
 * 
 * User Stories Supported:
 * - As a user, I can log in using my credentials.
 * - As a user with one role, I am taken directly to my role’s home screen.
 * - As a user with multiple roles, I can select which role to use after logging in.
 * - As a user, I can log out to end my session or switch roles.
 * 
 * MVC Design:
 * - ModelUserLogin: Represents user authentication data and credentials
 * - ViewUserLogin: Displays the login interface and input fields
 * - ControllerUserLogin: Handles authentication, validation, and navigation
 * 
 * Rationale:
 * Ensures secure access control, proper session management, and seamless
 * navigation based on user roles.
 */
package guiUserLogin;