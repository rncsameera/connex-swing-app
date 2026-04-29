package backend;

public class Parent {
    private String id, username, password, name, email, phone;

    public Parent(String id, String username, String password, String name, String email, String phone) {
        this.id = id; this.username = username; this.password = password;
        this.name = name; this.email = email; this.phone = phone;
    }
    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}
