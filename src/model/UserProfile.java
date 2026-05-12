package model;

import java.io.Serializable;

public class UserProfile implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userName;
    private String goal;

    public UserProfile() {}

    public UserProfile(String userName, String goal) {
        this.userName = userName;
        this.goal = goal;
    }

    public boolean isInitialized() {
        return userName != null && !userName.trim().isEmpty();
    }

    public String getUserName() { return userName; }
    public String getGoal() { return goal; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setGoal(String goal) { this.goal = goal; }
}
