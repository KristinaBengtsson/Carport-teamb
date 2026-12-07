package services;

import exceptions.IllegalUserDataException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private final OrderService orderService = new OrderService(null);

    //Tests ad bredde
    @Test
    void widthBelowMinIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(300,199,300));
    }

    @Test
    void widthAtAllowedLowpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(300,200,300));
    }

    @Test
    void widthAtAllowedHighpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(300,600,300));
    }

    @Test
    void widthAboveMaxIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(300,601,300));
    }

    //Tests af højde
    @Test
    void heightBelowMinIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(300,400,249));
    }

    @Test
    void heightAtAllowedLowpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(300,400,250));
    }

    @Test
    void heightAtAllowedHighpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(300,400,450));
    }

    @Test
    void heightAboveMaxIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(300,400,451));
    }

    //Tests af længde
    @Test
    void lengthBelowMinIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(249,400,300));
    }

    @Test
    void lengthAtAllowedLowpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(250,400,300));
    }

    @Test
    void lengthAtAllowedHighpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(600,400,300));
    }

    @Test
    void lengthAboveMaxIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(601,400,300));
    }
}