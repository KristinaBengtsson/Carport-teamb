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
        materials = List.of(
                // Stolper
                new Post(1, "post", 137.85, 300, 97, 97),
                new Post(2, "post", 165.41, 360, 97, 97),

                // Remme
                new Beam(3, "beam", 179.82, 360, 45, 195),
                new Beam(4, "beam", 254.15, 480, 45, 195),
                new Beam(5, "beam", 479.70, 600, 45, 195),
                new Beam(6, "beam", 575.64, 720, 45, 195),

                // Spær
                new Rafter(7, "rafter", 179.82, 360, 45, 195),
                new Rafter(8, "rafter", 254.15, 480, 45, 195),
                new Rafter(9, "rafter", 479.70, 600, 45, 195),

                // Stern (understern)
                new FasciaBoard(10, "fascia_board", 176.22, 360, 25, 200),
                new FasciaBoard(11, "fascia_board", 264.33, 540, 25, 200),

                // Tagplader
                new RoofPanel(12, "roof_panel", 239.00, 240, 0, 0),
                new RoofPanel(13, "roof_panel", 289.00, 300, 0, 0),
                new RoofPanel(14, "roof_panel", 349.00, 360, 0, 0),
                new RoofPanel(15, "roof_panel", 399.00, 420, 0, 0),
                new RoofPanel(16, "roof_panel", 449.00, 480, 0, 0)
        );

        calculator = new PartsListCalculator(materials);
    }


    @Test
    void raftersFor780Gives15() {
        assertEquals(15, calculator.calcRafters(780));
    }

    @Test
    void raftersFor550Gives11() {
        assertEquals(11, calculator.calcRafters(550));
    }

    @Test
    void postsOneCmOverMaxDistanceAddsAPost() {
        //Tester om vi har 2 stolper lige på grænsen
        // for MAX_POST_DISTANCE + FRONT_OVERHANG + BACK_OVERHANG
        assertEquals(2, calculator.calcPostsPerSide(440));
        //Smider 1 cm oven i grænsen
        assertEquals(3, calculator.calcPostsPerSide(441));
    }

    // Tester om stoplpen faktisk er gravet under jorden
    @Test
    void postLengthIsHeightPlus90() {
        assertEquals(300, calculator.calcPostLength(210));
    }

    @Test
    void costPriceIsQuantityTimesPrice() {
        //Opretter Carport med samme mål som CP01
        Carport carport = new Carport(780, 600, 210);
        PartsList partsList = calculator.calculate(carport);

        //For loop til at tjekke om vores rent faktisk kan regne sum ud
        int totalQuantity = 0;
        double totalPrice = 0;
        for (PartsListLine line : partsList.getLines()){
            totalQuantity += line.getQuantity();
            totalPrice += line.calculateLinePrice();
        }
        //Burde gerne have 47 dele i CP01
        assertEquals(47, totalQuantity);
        //Prisen burde gerne være 16167.54,
        // sørg for at der bliver afrundet ellers fejler testen
        assertEquals(16167.54, totalPrice, 0.01);

        double partsTotalPrice = partsList.getTotalPrice();
        assertEquals(16167.54, partsTotalPrice, 0.01);
    }

    @Test
    void smallCarportNoSplits(){
        Carport carport = new Carport(480, 300, 220);
        PartsList partsList = calculator.calculate(carport);

        // 6 linjer (ingen deling af remme, stern eller tagplader)
        assertEquals(6, partsList.getLines().size());

        // Tjekker specifikt remmen og det samlede antal dele
        int totalQuantity = 0;
        PartsListLine beamLine = null;
        for (PartsListLine line : partsList.getLines()) {
            totalQuantity += line.getQuantity();
            if (line.getMaterial().getType().equals("beam")) {
                beamLine = line;
            }
        }

        assertNotNull(beamLine);
        assertEquals(2, beamLine.getQuantity());
        assertEquals(480, beamLine.getMaterial().getLength());
        assertEquals(24, totalQuantity);
        assertEquals(5347.24, partsList.getTotalPrice(), 0.01);
    }

}