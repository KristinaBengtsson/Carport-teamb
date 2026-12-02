package entities.users;

import enums.UserType;

public class Customer extends User {

    public Customer(int customerId, UserType userType, String password, String address, String phoneNumber, String name) {
        super(customerId, userType, password, address, phoneNumber, name);
    }
}
