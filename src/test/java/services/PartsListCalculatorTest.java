package services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import entities.materials.*;
import entities.orders.Carport;
import entities.orders.PartsList;
import entities.orders.PartsListLine;

import java.util.List;

//Skal sætte TestDatabase klasse op ligesom i Cupcake som giver boilerplate koden for ConnectionPool og
// SQL statements så vi ikke behøver at skrive det i alle filer og nemt kan udskifte det

class PartsListCalculatorTest {
    private List<Material> materials;
    private PartsListCalculator calculator;

    @BeforeEach
    void setUp() {
    }

    // Har oprettet tomme metoder for unit test indtil vi finder ud af hvilke tal det er vi gerne vil bruge


    @Test
    @Disabled("Ikke implementeret endnu")
        // *VIGTIGT* Skift bogstaverne ud i metode navnene for tal når vi har de tal vi gerne vil bruge
    void raftersFor780Gives15() {
    }

    @Test
    @Disabled("Ikke implementeret endnu")
        // *VIGTIGT* Skift bogstaverne ud i metode navnene for tal når vi har de tal vi gerne vil bruge
    void raftersFor550Gives11() {
    }

    @Test
    @Disabled("Ikke implementeret endnu")
        // Skal tjekke om programmet faktisk tilføjer en stolpe ligeså snart vi går over max distance
    void postsOneCmOverMaxDistanceAddsAPost() {
    }

    // Tester om stoplpen faktisk er gravet under jorden
    @Test
    @Disabled("Ikke implementeret endnu")
    void postLengthIsHeightPlus90() {
    }

    @Test
    @Disabled("Ikke implementeret endnu")
        // Tester udregningen af samlet kostpris baseret på stykliste
    void costPriceIsQuantityTimesPrice() {
    }


}