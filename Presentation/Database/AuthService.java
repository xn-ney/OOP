package inventory.model;

public class AuthService {
    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public User authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        User user = userDAO.findByUsername(username.trim());
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
}
