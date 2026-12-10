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

    // Skal en regel ændres efter snak med vejleder, ændres den her og ikke inde i metoderne.
    public static final int RAFTER_SPACING = 00;          // cm mellem spærene (CP01 siger max 60)
    public static final int FRONT_OVERHANG = 00;         // cm fra forkant til første stolpe
    public static final int BACK_OVERHANG = 00;           // cm fra sidste stolpe til bagkant
    public static final int MAX_POST_DISTANCE = 00;      // cm max mellem to stolper
    public static final int POST_BURIED = 00;             // cm stolpen graves ned i jorden
    public static final int ROOF_PANEL_COVER_WIDTH = 00; // cm en tagplade dækker i bredden efter overlap
    public static final int ROOF_PANEL_OVERLAP = 00;      // cm overlap, hver gang tagplader samles på langs

    // Typerne svarer til CHECK-constrainten på material.type
    public static final String POST = "post";
    public static final String TIMBER = "timber";
    public static final String FASCIA_BOARD = "fascia_board";
    public static final String ROOF_PANEL = "roof_panel";

    private final List<Material> materials;

    public PartsListCalculator(List<Material> materials) {
        this.materials = materials;
    }

    //Antal og mål: små metoder, så de er nemme at unit-teste

    public int calcPostsPerSide(int length) {
        return 0;
    }

    public int calcPosts(int length) {
        return 0;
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

    //Det korteste brædt, der er mindst minLength langt, så der spildes mindst muligt træ
    private Material shortestThatFits(String type, int minLength) {
        return null;
    }

    private Material longestOfType(String type) {
        return null;
    }
}