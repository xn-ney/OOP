package inventory.service;

// ---------- imports ----------
import inventory.dao.UserDAO;
import inventory.model.Role;
import inventory.model.User;

// ---------- login session management ----------
public class AuthService {
    private final UserDAO userDAO = new UserDAO();
    private User currentUser;

    public boolean login(String username, String password) {
        try {
            User user = userDAO.findByUsername(username);
            if (user != null && user.getPassword().equals(password)) {
                currentUser = user;
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public void logout() {
        currentUser = null;
    }

    // ---------- role checks ----------
    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == Role.ADMIN;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : null;
    }

    public Role getCurrentRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }
}
