package entities.users;

import enums.UserType;

public class Admin extends Seller {

    public Admin(int userId, String name, String email, String phoneNumber, String address, String password, UserType userType) {
        super(userId, name, email, phoneNumber, address, password, userType);
    }

    public Admin(String name, String email, String phoneNumber, String address, String password) {
        super(name, email, phoneNumber, address, password);
    }
}
