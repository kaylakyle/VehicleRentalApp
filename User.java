import java.security.MessageDigest; 
import java.security.NoSuchAlgorithmException;

class User {
    private final String username;
    private String passwordHash;
    private Role role;
    private int failedAttempts = 0;
    private boolean locked = false;

    public User(String username, String password, Role role) {
        this.username = username;
        this.passwordHash = hash(password);
        this.role = role;
    }

    // Overloaded constructor for loading from CSV
    public User(String username, String passwordHash, Role role, int failedAttempts, boolean locked) {
        this.username = username;
        this.passwordHash = passwordHash; 
        this.role = role;
        this.failedAttempts = failedAttempts;
        this.locked = locked;
    }

    public String getUsername(){ return username; }
    public Role getRole(){ return role; }
    public void setRole(Role r){ this.role=r; }
    public boolean isLocked(){ return locked; }

    // Check username + password
    public boolean check(String u, String p){
        if(locked) return false;
        if(username.equals(u) && passwordHash.equals(hash(p))) {
            resetFailedAttempts();
            return true;
        } else {
            incrementFailedAttempts();
            return false;
        }
    }

    // Reset password and unlock account
    public void resetPassword(String newPass){
        this.passwordHash = hash(newPass);
        resetFailedAttempts();
    }

    //  New: public method for profile manager to update password
    public void setPassword(String newPassword) {
        this.passwordHash = hash(newPassword);
        resetFailedAttempts(); // unlock after change
    }

    public void incrementFailedAttempts() {
        failedAttempts++;
        if(failedAttempts >= 3) {
            locked = true;
        }
    }

    public void resetFailedAttempts() {
        failedAttempts = 0;
        locked = false;
    }

    private String hash(String p){
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashed = md.digest(p.getBytes());
            StringBuilder sb = new StringBuilder();
            for(byte b: hashed) sb.append(String.format("%02x", b));
            return sb.toString();
        }catch(NoSuchAlgorithmException e){ throw new RuntimeException(e); }
    }

    // Save in consistent order
    public String toCsv(){
        return String.join(",", 
            username, 
            passwordHash, 
            role.name(), 
            String.valueOf(failedAttempts), 
            String.valueOf(locked));
    }

    // Load in the same order
    public static User fromCsv(String line){
        String[] p = line.split(",");
        String username = p[0];
        String passwordHash = p[1];
        Role role = Role.valueOf(p[2]);
        int failedAttempts = Integer.parseInt(p[3]);
        boolean locked = Boolean.parseBoolean(p[4]);
        return new User(username, passwordHash, role, failedAttempts, locked);
    }
}
