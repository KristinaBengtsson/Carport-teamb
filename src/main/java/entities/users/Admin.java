package entities.users;

import enums.UserType;

public class Admin extends Seller {

    public Admin(int adminId, UserType userType, String password, String address, String phoneNumber, String name) {
        super(adminId, userType, password, address, phoneNumber, name);
    }
}
