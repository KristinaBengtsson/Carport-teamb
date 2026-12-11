package services;

import exceptions.IllegalUserDataException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private final OrderService orderService = new OrderService(null);

    //Tests ad bredde
    @Test
    void widthBelowMinIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(400,239,225));
    }

    @Test
    void widthAtAllowedLowpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(400,240,225));
    }

    @Test
    void widthAtAllowedHighpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(400,600,225));
    }

    @Test
    void widthAboveMaxIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(400,601,225));
    }

    //Tests af højde
    @Test
    void heightBelowMinIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(400,400,199));
    }

    @Test
    void heightAtAllowedLowpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(400,400,200));
    }

    @Test
    void heightAtAllowedHighpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(400,400,250));
    }

    @Test
    void heightAboveMaxIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(400,400,251));
    }

    //Tests af længde
    @Test
    void lengthBelowMinIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(239,400,225));
    }

    @Test
    void lengthAtAllowedLowpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(240,400,225));
    }

    @Test
    void lengthAtAllowedHighpointIsApproved(){
        assertDoesNotThrow(()-> orderService.sizeValidation(780,400,225));
    }

    @Test
    void lengthAboveMaxIsRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.sizeValidation(781,400,225));
    }
}