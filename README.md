# Student Discussion System

A JavaFX desktop app for class discussions, with separate home pages for students, staff and admins. Data is stored in a local H2 database.

This was a five-person team project for CSE 360. It extends a starter application written by Prof. Lynn Robert Carter.

## My contributions (Venkata Koppolu)

- **Private feedback and inbox:** staff can send private feedback on a post or reply, and users can read what they have received. Staff also see what they have sent.
- **Feedback management:** staff can edit or delete the feedback on a post, with a confirmation before deleting.
- **User list:** a table of all users in the system.
- **Rubrics:** staff can create, view, edit and delete grading rubrics.
- **Keyword search:** find posts by keyword, with reply and unread counts. Shared work with a teammate.
- **Tests:** rubrics, grading, one-time passwords, invitation codes, email and username validation.

Teammates are credited in the `@author` tags of the source files.

## Other features

- Discussion threads, posts and replies, with read/unread tracking
- Requests from staff to admins, which can be closed and reopened
- Student activity page for staff
- Accounts with multiple roles, invitation codes and one-time passwords

## Running it

The project is set up for Eclipse with Java 25. It needs these libraries:

- JavaFX 25
- H2 database
- JUnit 5

1. Import the folder into Eclipse as an existing project.
2. Create Eclipse user libraries for JavaFX and H2, matching the names in `.classpath`.
3. Run `applicationMain.FoundationsMain`.

On first launch, the app asks you to create an admin account. The database is saved in your home folder as `FoundationDatabase`.

## Credits

The starter application is copyright Lynn Robert Carter. His notices are kept in the source files.
