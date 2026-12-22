package emailRecognizer;

public class EmailRecognizer {
	/**
	 * <p> Title: FSM-translated EmailRecognizer. </p>
	 * 
	 * <p> Description: A demonstration of the mechanical translation of Finite State Machine 
	 * diagram into an executable Java program using the Email Recognizer. The code 
	 * detailed design is based on a while loop with a select list</p>
	 * 
	 * @author Joshua Whipple
	 * 
	 * @version 1.00		2026-02-05	Initial baseline derived from the UserName Recognizer
	 * 
	 */

	/**********************************************************************************************
	 * 
	 * Result attributes to be used for GUI applications where a detailed error message and a 
	 * pointer to the character of the error will enhance the user experience.
	 * 
	 */

	public static String emailRecognizerErrorMessage = "";	// The error message text
	public static String emailRecognizerInput = "";			// The input being processed
	private static int state = 0;						// The current state value
	private static int nextState = 0;					// The next state value
	private static String inputLine = "";				// The input line
	private static char currentChar;					// The current character in the line
	private static int currentCharNdx;					// The index of the current character
	private static boolean running;						// The flag that specifies if the FSM is 
														// running
	private static int emailSize = 0;			// A numeric value may not exceed 16 characters
	
	private static boolean atSignSeen;
	
	// Private method to move to the next character within the limits of the input line
	private static void moveToNextCharacter() {
		currentCharNdx++;
		if (currentCharNdx < inputLine.length())
			currentChar = inputLine.charAt(currentCharNdx);
		else {
			currentChar = ' ';
			running = false;
		}
	}

	/**********
	 * This method is a mechanical transformation of a Finite State Machine diagram into a Java
	 * method.
	 * 
	 * @param input		The input string for the Finite State Machine
	 * @return			An output string that is empty if every things is okay or it is a String
	 * 						with a helpful description of the error
	 */
	public static String checkForValidEmail(String input) {
		// Check to ensure that there is input to process
		if(input.length() <= 0) {
			return "The input is empty";
		}
		
		// The local variables used to perform the Finite State Machine simulation
		state = 0;							// This is the FSM state number
		inputLine = input;					// Save the reference to the input line as a global
		currentCharNdx = 0;					// The index of the current character
		currentChar = input.charAt(0);		// The current character from above indexed position

		// The Finite State Machines continues until the end of the input is reached or at some 
		// state the current character does not match any valid transition to a next state

		emailRecognizerInput = input;	// Save a copy of the input
		running = true;						// Start the loop
		atSignSeen = false;                 // Initialize atSignSeen
		nextState = -1;						// There is no next state
		
		// This is the place where semantic actions for a transition to the initial state occur
		
		emailSize = 0;					// Initialize the email size

		// The Finite State Machines continues until the end of the input is reached or at some 
		// state the current character does not match any valid transition to a next state
		while (running) {
			System.out.println(currentChar);
			// The switch statement takes the execution to the code for the current state, where
			// that code sees whether or not the current character is valid to transition to a
			// next state
			switch (state) {
			case 0: 
				// State 0 has 1 valid transition that is addressed by an if statement.
				
				// The current character is checked against A-Z, a-z. If any are matched
				// the FSM goes to state 1
				
				// A-Z, a-z, 0-9 -> State 1
				if ((currentChar >= 'A' && currentChar <= 'Z' ) ||		// Check for A-Z
						(currentChar >= 'a' && currentChar <= 'z' ) ||
						(currentChar >= '0' && currentChar <= '9')) {	// Check for a-z	
					nextState = 1;
					
					// Count the character 
					emailSize++;
				}
				// If it is none of those characters, the FSM halts
				else 
					running = false;
				
				if (emailSize > 50)
					running = false;
				// The execution of this state is finished
				break;
			
			case 1: 
				// State 1 has three valid transitions,
				//  0: an @ that transitions to state 0, only if it is the first @
				//	1: a A-Z, a-z, 0-9 that transitions back to state 1
				//  2: a dash (minus), underscore, period that transitions to state 2 

				
				// @ -> State 0
				if (currentChar == '@' && !atSignSeen) {
					nextState = 0;
					atSignSeen = true;
					// Count the @ sign
					emailSize++;
				}
				// A-Z, a-z, 0-9 -> State 1
				else if ((currentChar >= 'A' && currentChar <= 'Z' ) ||		// Check for A-Z
						(currentChar >= 'a' && currentChar <= 'z' ) ||	// Check for a-z
						(currentChar >= '0' && currentChar <= '9' )) {	// Check for 0-9
					nextState = 1;
					
					// Count the character
					emailSize++;
				}
				// -, _, . -> State 2
				else if ((currentChar == '-') ||							// Check for -
							(currentChar == '_') ||							// Check for _
							(currentChar == '.')) {							// Check for .
					nextState = 2;
					
					// Count the special character
					emailSize++;
				}	
				// If it is none of those characters, the FSM halts
				else
					running = false;
				
				// The execution of this state is finished
				// If the size is larger than 16, the loop must stop
				if (emailSize > 50)
					running = false;
				break;			
				
			case 2: 
				// State 2 deals with a character after a special character in the name.
				
				// A-Z, a-z, 0-9 -> State 1
				if ((currentChar >= 'A' && currentChar <= 'Z' ) ||		// Check for A-Z
						(currentChar >= 'a' && currentChar <= 'z' ) ||	// Check for a-z
						(currentChar >= '0' && currentChar <= '9' )) {	// Check for 0-9
					nextState = 1;
					
					// Count the odd digit
					emailSize++;
					
				}
				// If it is none of those characters, the FSM halts
				else 
					running = false;

				// The execution of this state is finished
				// If the size is larger than 16, the loop must stop
				if (emailSize > 50)
					running = false;
				break;			
			}
			
			if (running) {
				// When the processing of a state has finished, the FSM proceeds to the next
				// character in the input and if there is one, it fetches that character and
				// updates the currentChar.  If there is no next character the currentChar is
				// set to a blank.
				moveToNextCharacter();

				// Move to the next state
				state = nextState;

				// Ensure that one of the cases sets this to a valid value
				nextState = -1;
			}
			// Should the FSM get here, the loop starts again
	
		}
		
		// When the FSM halts, we must determine if the situation is an error or not.  That depends
		// of the current state of the FSM and whether or not the whole string has been consumed.
		// This switch directs the execution to separate code for each of the FSM states and that
		// makes it possible for this code to display a very specific error message to improve the
		// user experience.
		
		// This prevents a number of cases where the FSM halts from oversized email in states 0 and 2,
		// giving a faulty errors pertaining to their accepted characters.
		if (emailSize > 50) {
			emailRecognizerErrorMessage = 
				"An email must have no more than 50 characters.\n";
			return emailRecognizerErrorMessage;
		}
		
		// The following code is a slight variation to support just console output.
		switch (state) {
		case 0:
			// State 0 is not a final state, so we can return a very specific error message
			if (emailSize > 1) {
				emailRecognizerErrorMessage = "An email address cannot end with an @.";
				return emailRecognizerErrorMessage;
			}
			else {
				emailRecognizerErrorMessage = "An email must start with A-Z, a-z, 0-9.\n";
				return emailRecognizerErrorMessage;
			}
		case 1:
			// State 1 is a final state.  Check to see if the email length is valid.  If so we
			// we must ensure the whole string has been consumed.

			if (emailSize < 3) {
				// Email is too small
				emailRecognizerErrorMessage = "An email address must have at least 3 characters.\n";
				return emailRecognizerErrorMessage;
			}
			else if (currentCharNdx < input.length()) {
				// There are characters remaining in the input, so the input is not valid
				emailRecognizerErrorMessage = 
					"An email address may only contain the characters A-Z, a-z, 0-9, ., _, -.\n";
				return emailRecognizerErrorMessage;
			}
			else if (!atSignSeen) {
				emailRecognizerErrorMessage =
					"An email address must have an @.";
				return emailRecognizerErrorMessage;
			}
			else if (atSignSeen && nextState == 0) {
				emailRecognizerErrorMessage =
					"An email address can only have one @.";
				return emailRecognizerErrorMessage;
			}
			else {
				// Email is valid
				emailRecognizerErrorMessage = "";
				return emailRecognizerErrorMessage;
			}

		case 2:
			// State 2 is not a final state, so we can return a very specific error message
			emailRecognizerErrorMessage =
				"An email character after a dash (minus), underscore, or period must be A-Z, a-z, 0-9.\n";
			return emailRecognizerErrorMessage;
			
		default:
			// This is for the case where we have a state that is outside of the valid range.
			// This should not happen
			return "";
		}
	}
}