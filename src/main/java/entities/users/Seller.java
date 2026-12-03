package entities.users;

import enums.UserType;

public class Seller extends User {

    public Seller(int userId, String name, String email, String phoneNumber, String address, String password, UserType userType) {
        super(userId, name, email, phoneNumber, address, password, userType);
    }
}
