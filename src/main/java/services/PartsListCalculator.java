package services;

import entities.materials.Material;
import entities.orders.Carport;
import entities.orders.PartsList;
import entities.orders.PartsListLine;

import java.util.ArrayList;
import java.util.List;

// US-5: beregner styklisten ud fra carportens mål og materialerne fra databasen.
// Klassen snakker ikke selv med databasen. Den får materialerne ind i konstruktøren,
// så vi kan unit-teste den med en hjemmelavet liste uden database.
public class PartsListCalculator {

    // Skal en regel ændres efter snak med Signe, ændres den her og ikke inde i metoderne.
    public static final int FRONT_OVERHANG = 100;         // cm fra forkant til første stolpe
    public static final int BACK_OVERHANG = 30;          // cm fra sidste stolpe til bagkant
    public static final int MAX_POST_DISTANCE = 310;      // cm max mellem to stolper
    public static final int RAFTER_SPACING = 0;         // cm mellem spærene (CP01 siger max 60)

    public static final int POST_BURIED = 0;             // cm stolpen graves ned i jorden
    public static final int ROOF_PANEL_COVER_WIDTH = 0; // cm en tagplade dækker i bredden efter overlap
    public static final int ROOF_PANEL_OVERLAP = 0;      // cm overlap, hver gang tagplader samles på langs

    private final List<Material> materials;

    //Lader OrderService hente fra MaterialMapper istedet, på denne måde kan vi nemt køre unit tests.
    public PartsListCalculator(List<Material> materials) {
        this.materials = materials;
    }

    //Antal og mål: små metoder, så de er nemme at unit-teste

    //Udregner stolper per side side som vi så ganger med 2 senere for at få totale antal stolper
    public int calcPostsPerSide(int length){
        //Samlet distance når man trækker overskud af remmen fra
        int distanceBetweenFirstAndLastPost = length - FRONT_OVERHANG - BACK_OVERHANG;
        //Tjekker hvor mange gange max for stolpe distance går op i distancen mellem de to yderste stolper
        //  hvis distancen er mindre en grænsen så får vi et tal mellem nul og 1
        int gaps = divideAndRoundUp(distanceBetweenFirstAndLastPost, MAX_POST_DISTANCE);
        if (gaps < 1) {
            //hvis tallet er mindre end ét så sørger vi for at vi som minimum altid har et gap.
            gaps = 1;
        }
        //Antallet af stolper vil altid bare være antallet af mellemrum + 1
        return gaps + 1;
    }

    public int calcPosts(int length) {
        return calcPostsPerSide(length) * 2;
    }

    //Hvor stolperne står (cm fra forkanten)
    public List<Integer> calcPostPositions(int length) {
        return null;
    }

    public int calcRafters(int length) {
        return 0;
    }

    public int calcPostLength(int height) {
        return 0;
    }

    public int calcRoofPanelsAcross(int width) {
        return 0;
    }

    //Hvor mange lige store stykker en strækning skal deles i, når det længste brædt er maxLength
    public int calcPieces(int distance, int maxLength) {
        return 0;
    }

    //Remmen deles i stykker, og hver samling skal ligge midt over en stolpe
    public List<Integer> calcBeamPieces(int length, int maxLength) {
        return null;
    }

    public int calcRoofPanelPieces(int length, int maxLength) {
        return 0;
    }

    // *** Selve styklisten ***

    public PartsList calculate(Carport carport) {
        PartsList partsList = new PartsList();

        addPosts(partsList, carport);
        addBeams(partsList, carport);
        addRafters(partsList, carport);
        addFascia(partsList, carport);
        addRoofPanels(partsList, carport);

        partsList.calculateTotalPrice();
        return partsList;
    }

    private void addPosts(PartsList partsList, Carport carport) {
    }

    private void addBeams(PartsList partsList, Carport carport) {
    }

    private void addRafters(PartsList partsList, Carport carport) {
    }

    private void addFascia(PartsList partsList, Carport carport) {
    }

    private void addRoofPanels(PartsList partsList, Carport carport) {
    }

    //Deler en strækning i lige store stykker og vælger det korteste brædt, der dækker ét stykke.
    // times = hvor mange gange strækningen findes (fx 2 sider)
    private void addEqualPieces(PartsList partsList, String type, int distance, int times, String description) {
    }

    private void addOrIncrease(PartsList partsList, Material material, int quantity, String description) {

    }

    // *** Find det rigtige materiale ***

    private List<Material> materialsOfType(String type) {
        return null;
    }

    private int divideAndRoundUp(int total, int step) {
        return (int) Math.ceil((double) total / step);
    }

    //Det korteste brædt, der er mindst minLength langt, så der spildes mindst muligt træ
    private Material shortestThatFits(String type, int minLength) {
        return null;
    }

    private Material longestOfType(String type) {
        return null;
    }
}