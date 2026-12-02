package entities.users;

import enums.UserType;

public class Seller extends User {

    public Seller(int sellerId, UserType userType, String password, String address, String phoneNumber, String name) {
        super(sellerId, userType, password, address, phoneNumber, name);
    }
}
