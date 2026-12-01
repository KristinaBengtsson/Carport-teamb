package entities;

import enums.UserType;

public class Seller extends User {

    public Seller(int userId, UserType userType, String password, String address, String phoneNumber, String name) {
        super(userId, userType, password, address, phoneNumber, name);
    }
}
