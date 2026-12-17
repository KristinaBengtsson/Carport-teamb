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

       // trim() fjerner mellemrum før/efter mail og toLowerCase() gør email til små bogstaver
        if (email != null) {
            email = email.trim().toLowerCase();
        }

        validateName(name);
        validateEmail(email);
        // validerer password inden encryption
        validatePassword(password);
        validatePhoneNumber(phoneNumber);
        // opdatere password med encryption så vi kan kaste det ned i databasen istedet
        password = PasswordUtil.hashPassword(password);


        if (userMapper.userExists(email)){
            throw new IllegalUserDataException("Bruger med denne email findes allerede.");
            }

        return userMapper.createUser(new Customer(name, email, password, phoneNumber, address));
    }


    public User login(String email, String password) throws IllegalUserDataException, DatabaseException {
        if (email == null || password == null) {
            throw new IllegalUserDataException("Forkert e-mail eller adgangskode.");
        }
        email = email.trim().toLowerCase();

        User user = userMapper.getUserByMail(email);

        if (user != null){
            String dbPassword = user.getPassword();
            if (PasswordUtil.checkPassword(password, dbPassword)){
                return user;
            }
        }
        throw new IllegalUserDataException("Forkert e-mail eller adgangskode.");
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

        boolean hasLetter = false;
        boolean hasDigit= false;

        // toCharArray() deler adgangskoden op i enkelte tegn og loopen kigger på et tegn ad gangen
        for (char c: password.toCharArray()){
            if (Character.isLetter(c)){
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }

        if (!hasLetter || !hasDigit) {
            throw new IllegalUserDataException("Adgangskoden skal indeholde mindst ét bogstav og mindst et tal.");
        }

    }

    public void validatePhoneNumber(String phoneNumber) throws IllegalUserDataException {

        if (phoneNumber == null || !phoneNumber.matches("\\d{8}")) {
            throw new IllegalUserDataException("Telefonnummer skal indeholde præcis 8 cifre.");
        }
    }



}

