package utils;

import model.User;

/** Holds the signed-in user while the desktop application is open. */
public final class Session {
    private static User currentUser;

    private Session() { }

    public static void signIn(User user) { currentUser = user; }
    public static User getCurrentUser() { return currentUser; }
    public static void signOut() { currentUser = null; }
}
