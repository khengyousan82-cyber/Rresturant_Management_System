package model;

/** A user account used to sign in to the restaurant system. */
public class User {
    private long id;
    private final String name;
    private final String email;
    private final String password;
    private final String role;

    public User(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public User(long id, String name, String email, String password, String role) {
        this(name, email, password, role);
        this.id = id;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
}
