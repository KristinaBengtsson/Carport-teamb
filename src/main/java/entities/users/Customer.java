package entities.users;

import enums.UserType;

public class Customer extends User {

    public Customer(int userId, String name, String email, String password, String phoneNumber, String address) {
        super(userId, name, email, password, phoneNumber, address, UserType.CUSTOMER);
    }

    public Customer(String name, String email, String password, String phoneNumber, String address) {
        super(name, email, password, phoneNumber, address, UserType.CUSTOMER);
    }


    public Customer(int userId, String name, String email, String password, String phoneNumber, String address, UserType userType) {
        super(userId, name, email, password, phoneNumber, address, userType);
    }
}
