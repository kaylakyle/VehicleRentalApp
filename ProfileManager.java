import java.util.Map;

public class ProfileManager {
    private final RentalService service;

    public ProfileManager(RentalService service) {
        this.service = service;
    }

    public void updatePassword(String username, String newPass) {
        Map<String, User> users = service.getUsers();
        User u = users.get(username);
        if(u == null) throw new IllegalArgumentException("User not found");
        u.setPassword(newPass); // simple setter
    }

    public void resetPassword(String username, String newPass) {
        updatePassword(username, newPass); // same logic for admin
    }
}
