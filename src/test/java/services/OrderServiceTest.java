package services;

import enums.OrderStatus;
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

    @Test
    void statusProcessingApproved(){
        assertDoesNotThrow(()-> orderService.offerValidation(OrderStatus.PROCESSING, 100));
    }

    @Test
    void statusNewRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.offerValidation(OrderStatus.NEW, 100));
    }

    @Test
    void statusPendingRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.offerValidation(OrderStatus.PENDING, 100));
    }

    @Test
    void priceAboveMin(){
        assertDoesNotThrow(()-> orderService.offerValidation(OrderStatus.PROCESSING, 1));
    }

    @Test
    void priceAtMin(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.offerValidation(OrderStatus.PROCESSING, 0));
    }

    @Test
    void priceBelowMin(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.offerValidation(OrderStatus.PROCESSING, -1));
    }

    // Tests af accept/afvis tilbud
    @Test
    void statusProcessingRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.offerResponseValidation(OrderStatus.PROCESSING));
    }

    @Test
    void statusPendingApproved(){
        assertDoesNotThrow(()-> orderService.offerResponseValidation(OrderStatus.PENDING));
    }

    @Test
    void statusAcceptedRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.offerResponseValidation(OrderStatus.ACCEPTED));
    }

    //Test af betaling
    @Test
    void paymentPendingRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.paymentValidation(OrderStatus.PENDING));
    }

    @Test
    void paymentAcceptedApproved(){
        assertDoesNotThrow(()-> orderService.paymentValidation(OrderStatus.ACCEPTED));
    }

    @Test
    void paymentCompletedRejected(){
        assertThrows(IllegalUserDataException.class, ()-> orderService.offerResponseValidation(OrderStatus.COMPLETED));
    }

}