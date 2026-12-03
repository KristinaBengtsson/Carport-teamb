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



    public User createUser(String name, String email, String password, String phoneNumber, String address) throws IllegalUserDataException, DatabaseException {
        validateName(name);
        validateEmail(email);
        validatePassword(password);
        validatePhoneNumber(phoneNumber);

        try {
            if (userMapper.userExists(email)){
                throw new IllegalUserDataException("Bruger med denne email findes allerede.");
            }

            return userMapper.createUser(new Customer(name, email, password, phoneNumber, address));

        } catch (DatabaseException e) {
            throw new RuntimeException(e);
        } catch (IllegalUserDataException e) {
            throw new IllegalUserDataException("Kunne ikke oprette brugeren..");
        }

    }



    public void validateEmail(String email) throws IllegalUserDataException {
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new IllegalUserDataException("Indtast en gyldig email.");
        }
    }

    private void validateName(String name) throws IllegalUserDataException {
        if (name == null || name.isBlank()) {
            throw new IllegalUserDataException("Indtast dit navn.");
        }
    }

    public void validatePassword(String password) throws IllegalUserDataException {
        if (password == null || password.length() < 8) {
            throw new IllegalUserDataException("Adgangskoden skal have mindst 8 tegn.");
        }
    }

    public void validatePhoneNumber(String phoneNumber) throws IllegalUserDataException {
        if (phoneNumber == null || !phoneNumber.matches("\\d{8}")) {
            throw new IllegalUserDataException("Telefonnummer skal bestå af præcis 8 cifre.");
        }
    }



}

