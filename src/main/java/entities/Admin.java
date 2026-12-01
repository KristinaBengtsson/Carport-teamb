package entities;

import enums.UserType;

public class Admin extends User {
    public Admin(int userId, UserType userType, String password, String address, String phoneNumber, String name) {
        super(userId, userType, password, address, phoneNumber, name);
    }
}
