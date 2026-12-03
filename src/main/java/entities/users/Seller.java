package entities.users;

import enums.UserType;

public class Seller extends User {

    public Seller(int userId, String name, String email, String password, String phoneNumber, String address, UserType userType) {
        super(userId, name, email, password, phoneNumber, address, UserType.SELLER);
    }

    public Seller(String name, String email, String password, String phoneNumber, String address, UserType userType) {
        super(name, email, password, phoneNumber, address, UserType.SELLER);
    }


}
