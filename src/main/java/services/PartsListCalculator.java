package services;

import entities.materials.Material;
import entities.orders.Carport;
import entities.orders.PartsList;
import entities.orders.PartsListLine;
import jakarta.servlet.http.Part;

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
    public static final int RAFTER_SPACING = 55;         // cm mellem spærene (CP01 siger max 60)
    public static final int POST_BURIED = 90;             // cm stolpen graves ned i jorden
    public static final int ROOF_PANEL_COVER_WIDTH = 100; // cm en tagplade dækker i bredden efter overlap
    public static final int ROOF_PANEL_OVERLAP = 20;      // cm overlap, hver gang tagplader samles på langs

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


    public int calcRafters(int length) {
        return (length / RAFTER_SPACING) + 1;
    }

    public int calcPostLength(int height) {
        return height + POST_BURIED;
    }

    public int calcRoofPanelsAcross(int width) {
        return divideAndRoundUp(width, ROOF_PANEL_COVER_WIDTH);
    }

    // *** Selve styklisten ***

    public PartsList calculate(Carport carport) {
        PartsList partsList = new PartsList();

        //smider partsList og carport ind i metoderne så de ved hvad de skal tilføje til og hente fra
        addPosts(partsList, carport);
        addBeams(partsList, carport);
        addRafters(partsList, carport);
        addFascia(partsList, carport);
        addRoofPanels(partsList, carport);

        //Sørger for at partsList har en udregnet total pris inden vi giver den tilbage
        partsList.calculateTotalPrice();
        return partsList;
    }

    private void addPosts(PartsList partsList, Carport carport) {
        //Kalder på vores stolpe metoder som vi lavede tidligere
        int neededLength = calcPostLength(carport.getHeight());
        int totalPosts = calcPosts(carport.getLength());

        Material post = findShortest("post", neededLength);
        partsList.addLine(new PartsListLine(post, totalPosts, "Stolper nedgraves 90 cm i jord"));
    }

    private void addBeams(PartsList partsList, Carport carport) {
        int length = carport.getLength();
        int longestBeam = findLongest("beam");
        String description = "Remme i sider, sadles ned i stolper";

        //Starter med at se om vi kan passe en remme for hele carportens længde
        if (length <= longestBeam){
            //Find korteste spærtræ/remme der gør jobbet
            Material beam = findShortest("beam", length);
            partsList.addLine(new PartsListLine(beam, 2, description));
            return;
        }

        //Hvis en remme ikke er nok så sammenkobbel to remmer
        int splitAtPost = findPostToJoinBeamOn(length, longestBeam);
        Material firstBeam = findShortest("beam", splitAtPost);
        Material secondBeam = findShortest("beam", length - splitAtPost);

        //Hvis de to remmer er samme længde så kan vi bare tilføje 4 af den samme
        if (firstBeam == secondBeam){
            partsList.addLine(new PartsListLine(firstBeam, 4, description));
        //Ellers så tilføj dem individuelt
        } else {
            partsList.addLine(new PartsListLine(firstBeam, 2, description));
            partsList.addLine(new PartsListLine(secondBeam, 2, description));
        }
    }

    private void addRafters(PartsList partsList, Carport carport) {
        //Udregner antallet af spær som vi har brug for ud fra vores carport længde ved hjælp af metode vi lavede tidligere
        int totalRafters = calcRafters(carport.getLength());
        //Find det korteste spærtræ som passer til vores mål
        Material rafter = findShortest("rafter", carport.getWidth());

        //Indsætter bare vores værdier
        partsList.addLine(new PartsListLine(rafter, totalRafters, "Spær, monteres på rem"));
    }

    private void addFascia(PartsList partsList, Carport carport) {
        addFasciaForTwoSides(partsList, carport.getWidth(), "Sternbrædder til for- og bagende");
        addFasciaForTwoSides(partsList, carport.getLength(), "Sternbrædder til siderne");
    }

    private void addFasciaForTwoSides(PartsList partsList, int sideLength, String description){
        int longestBoard = findLongest("fascia_board");

        //Hvis carportens sidelængde er mindre end det længste sterntræ/brædt så kan vi bare finde det korteste og tilføje en for hver side
        if (sideLength <= longestBoard){
            Material board = findShortest("fascia_board", sideLength);
            partsList.addLine(new PartsListLine(board, 2, description));
        } else {
            //Hvis vi har brug for flere så lad os lave et clean split og tilføje dem for hver side
            int halfFascia = divideAndRoundUp(sideLength, 2);
            Material board = findShortest("fascia_board", halfFascia);
            partsList.addLine(new PartsListLine(board, 4, description));
        }

    }



    private void addRoofPanels(PartsList partsList, Carport carport) {
        int length = carport.getLength();
        int panelsAcross = calcRoofPanelsAcross(carport.getWidth());
        int longestPanel = findLongest("roof_panel");
        String description = "Tagplader monteres på spær";

        //Hvis vi kan finde et panel der passer perfekt så bruger vi bare den
        if (length <= longestPanel) {
            Material panel = findShortest("roof_panel", length);
            partsList.addLine(new PartsListLine(panel, panelsAcross, description));
        //ELlers så bruger vi to paneler og sørger for at de følger overlapningsreglen
        } else {
            int totalLengthWithOverlap = length + ROOF_PANEL_OVERLAP;
            int onePanelLength = divideAndRoundUp(totalLengthWithOverlap, 2);
            Material panel = findShortest("roof_panel", onePanelLength);
            partsList.addLine(new PartsListLine(panel, panelsAcross * 2, description));
        }
    }

    //Deler en strækning i lige store stykker og vælger det korteste brædt, der dækker ét stykke.
    // times = hvor mange gange strækningen findes (fx 2 sider)
    private void addEqualPieces(PartsList partsList, String type, int distance, int times, String description) {
    }

    private void addOrIncrease(PartsList partsList, Material material, int quantity, String description) {

    }

    // *** Hjælpe metoder ***

    //Brugest til at finde den stolpe som vi kan smide remme nr 2 på hvis den første ikke er lang nok
    private int findPostToJoinBeamOn(int length, int longestBeam){
        //gaps er bare antallet af stolper - 1
        int gaps = calcPostsPerSide(length) - 1;
        int distanceBetweenFirstAndLastPost = length - FRONT_OVERHANG - BACK_OVERHANG;
        int bestPostPosition = 0;

        //For loop der kører indtil vi finder den sidste stolpe for den længst rem
        for (int i = 0; i <= gaps; i++){
            //Nuværende stolpe som vi er på
            int postPosition = FRONT_OVERHANG + (distanceBetweenFirstAndLastPost * i) / gaps;
            //Opdater bestPostPosition med den stolpe vi har fundet
            if (postPosition <= longestBeam) {
                bestPostPosition = postPosition;
            }
        }
        return bestPostPosition;
    }

    //Dividerer og runder op til nærmeste hele tal.
    private int divideAndRoundUp(int total, int step) {
        return (int) Math.ceil((double) total / step);
    }

    //Det korteste brædt, der er mindst minLength langt, så der spildes mindst muligt træ
    private Material findShortest(String type, int neededLength) {
        Material shortestMaterial = null;

        for (Material material : materials){
            //Tjek om det er den rigtige type materiale
            boolean isRightType = material.getType().equals(type);
            //Tjek om den er lang nok
            boolean isLongEnough = material.getLength() >= neededLength;

            if (isRightType && isLongEnough) {
                if (shortestMaterial == null || material.getLength() < shortestMaterial.getLength()){
                    shortestMaterial = material;
                }
            }
        }

        if(shortestMaterial == null){
            throw new IllegalStateException("Mangler " + type + " på mindst " + neededLength + " cm");
        }
        return shortestMaterial;
    }

    //Finder længeste materiale ud fra type
    private int findLongest(String type) {
        int longest = 0;
        //Loop igennem vores materiale liste, tjek om materiale type passer. Hvis det gør så hold styr på hvad den længste er
        for (Material material : materials){
            if (material.getType().equals(type) && material.getLength() > longest){
                longest = material.getLength();
            }
        }

        //Burde meget gerne ikke ske men hvis det gør så har vi en exception for at håndtere det
        if (longest == 0){
            throw new IllegalStateException("Ingen materialer af typen " + type);
        }
        return longest;
    }
}