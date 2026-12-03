package services;

import entities.users.Customer;
import entities.users.User;
import exceptions.DatabaseException;
import exceptions.IllegalUserDataException;
import persistence.ConnectionPool;
import persistence.UserMapper;

public class UserService {

    private ConnectionPool connectionPool;
    private UserMapper userMapper;

    public UserService(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.userMapper = new UserMapper(connectionPool);
    }




    public User createUser(User user) throws DatabaseException {


        return user;
    }

    public User createUser(String name, String email, String phoneNumber, String password, String address) throws IllegalUserDataException, DatabaseException {
        validateEmail(email);
        validatePhoneNumber(phoneNumber);
        validatePassword(password);

        return userMapper.createUser(new Customer(name, email, phoneNumber, password, address));

    }

    public void validateEmail(String email) throws IllegalUserDataException {
        if (email == null || !email.contains("@")) {
            throw new IllegalUserDataException("Indtast en gyldig email.");
        }
    }

    public void validatePhoneNumber(String phoneNumber) throws IllegalUserDataException {
        if (phoneNumber == null || !phoneNumber.matches("\\d{8}")) {
            throw new IllegalUserDataException("Telefonnummer skal bestå af præcis 8 cifre.");
        }
    }

    public void validatePassword(String password) throws IllegalUserDataException {
        if (password == null || password.length() < 8) {
            throw new IllegalUserDataException("Adgangskoden skal have mindst 8 tegn.");
        }
    }
}
