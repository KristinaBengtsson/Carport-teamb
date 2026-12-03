package entities.users;

import enums.UserType;

public class Customer extends User {

    public Customer(int userId, String name, String email, String phoneNumber, String address, String password, UserType userType) {
        super(userId, name, email, phoneNumber, address, password, userType);
    }

    public Customer(String name, String email, String phoneNumber, String address, String password) {
        super(name, email, phoneNumber, address, password);
    }

}
