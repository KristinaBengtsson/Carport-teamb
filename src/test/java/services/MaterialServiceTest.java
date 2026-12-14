package services;

import exceptions.IllegalUserDataException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MaterialServiceTest {


    @Test
    void emptyPriceIsRejected() {
        assertThrows(IllegalUserDataException.class, () -> MaterialService.parsePrice(" "));
    }

    @Test
    void zeroIsRejected() {
        assertThrows(IllegalUserDataException.class, () -> MaterialService.parsePrice("0"));
    }

    @Test
    void negativeNumberIsRejected() {
        assertThrows(IllegalUserDataException.class, () -> MaterialService.parsePrice("-10"));
    }

    @Test
    void textIsRejected() {
        assertThrows(IllegalUserDataException.class, () -> MaterialService.parsePrice("abc"));
    }

    @Test
    void invalidMaterialIdRejected() {
        MaterialService materialService = new MaterialService(null);
        assertThrows(IllegalUserDataException.class, () -> materialService.updatePrice("abcd","200"));
    }

    @Test
    void commaConvertsToPeriod() {
        assertEquals(250.0, MaterialService.parsePrice("250,0"));
    }

    @Test
    void validPriceIsAccepted() {
        assertEquals(150.0, MaterialService.parsePrice("150.0"));
    }










}