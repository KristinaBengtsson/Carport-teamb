package entities.users;

import enums.UserType;

public abstract class User {

    private int userId;
    private String name;
    private String phoneNumber;
    private String address;
    private String password;
    private UserType userType;

    public User(int userId, UserType userType, String password, String address, String phoneNumber, String name) {
        this.userId = userId;
        this.userType = userType;
        this.password = password;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.name = name;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUserType(UserType userType) {
        this.userType = userType;
    }

}
