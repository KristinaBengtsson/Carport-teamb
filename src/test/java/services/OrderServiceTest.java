package services;

import exceptions.IllegalUserDataException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private final OrderService orderService = new OrderService();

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
}