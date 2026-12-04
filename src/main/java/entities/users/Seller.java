package entities.users;

import enums.UserType;

public class Seller extends User {

    public Seller(int userId, String name, String email, String password, String phoneNumber, String address) {
        super(userId, name, email, password, phoneNumber, address, UserType.SELLER);
    }

    public Seller(String name, String email, String password, String phoneNumber, String address) {
        super(name, email, password, phoneNumber, address, UserType.SELLER);
    }

    // protected: kun admin subklasse kan bruge dem og sende en dens egen UserType videre
    protected Seller(int userId, String name, String email, String password, String phoneNumber, String address, UserType userType) {
        super(userId, name, email, password, phoneNumber, address, userType);
    }

    protected Seller(String name, String email, String password, String phoneNumber, String address, UserType userType) {
        super(name, email, password, phoneNumber, address, userType);
    }
}