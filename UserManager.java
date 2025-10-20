import java.util.HashMap;
import java.util.Map;

public class UserManager {
    private final Map<String, User> usernameToUser = new HashMap<>();

    public synchronized boolean register(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        if (usernameToUser.containsKey(username)) {
            return false;
        }
        usernameToUser.put(username, new User(username, password));
        return true;
    }

    public synchronized User login(String username, String password) {
        User user = usernameToUser.get(username);
        if (user == null) return null;
        return user.getPassword().equals(password) ? user : null;
    }
}
