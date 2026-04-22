/**
 * POJO Class for a User Account in the system.
 */
public class User {
    private String enrollmentNumber;
    private String password;
    private String role; // "Student", "Staff", or "Admin"
    private String phoneNumber; // NEW Field for WhatsApp integration!

    public User(String enrollmentNumber, String password, String role, String phoneNumber) {
        this.enrollmentNumber = enrollmentNumber;
        this.password = password;
        this.role = role;
        this.phoneNumber = phoneNumber;
    }

    public String getEnrollmentNumber() {
        return enrollmentNumber;
    }

    public void setEnrollmentNumber(String enrollmentNumber) {
        this.enrollmentNumber = enrollmentNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
