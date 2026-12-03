package entities.users;

import enums.UserType;

public class Admin extends Seller {

    public Admin(int userId, String name, String email, String password, String phoneNumber, String address) {
        super(userId, name, email, password, phoneNumber, address, UserType.ADMIN);
    }

    public Admin(String name, String email, String password, String phoneNumber, String address) {
        super(name, email, password, phoneNumber, address, UserType.ADMIN);
    }


}
