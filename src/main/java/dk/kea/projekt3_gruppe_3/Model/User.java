package dk.kea.projekt3_gruppe_3.Model;

public class User {
    private int userId;
    private String password;
    private String name;
    private Role role;

    // Ansvarlig Nico
    public User(int userId, String password, String name, Role role) {
        this.userId = userId;
        this.password = password;
        this.name = name;
        this.role = role;
    }

    // Ansvarlig Philip
    public User() {

    }

    public int getUserId() {
        return userId;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}