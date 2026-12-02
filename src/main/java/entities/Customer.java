package entities;

import enums.UserType;

public class Customer extends User {

    public Customer(int userId, UserType userType, String password, String address, String phoneNumber, String name) {
        super(userId, userType, password, address, phoneNumber, name);
    }
}
