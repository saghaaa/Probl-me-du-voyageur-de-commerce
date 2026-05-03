import java.util.*;

public class App {
    
    public static void main(String[] args) {
    /*
        // test sur le fichier GEO.csv
        System.out.println("\n\t\t Test sur le fichier GEO.csv");
        Graphe gGeo = new Graphe();
        gGeo.chargerDepuisCSV("GEO.csv");

        if (!gGeo.getNoeuds().isEmpty()) {
            gGeo.complet(); // On crée les arcs entre les villes
            
            System.out.println("\nResultat Glouton :");
            afficherResultat(gGeo, gGeo.Glouton());
            
            System.out.println("\nResultat MST :");
            afficherResultat(gGeo, gGeo.MST_TSP());
            
            System.out.println("\nResultat MM :");
            afficherResultat(gGeo, gGeo.MM_TSP());
        }
    */
    
        // manipuler la taille de graphe
        int[] tailles = {10, 100, 1000}; 
        int repetitions = 10; 

        System.out.println("\t\tTROISIEME PARTIE : TESTS EXPERIMENTAUX");

        for (int taille : tailles) {
            System.out.println("\n\tGraphe de taille N = " + taille +" :");
            
            // Test 1 : Graphe Complet
            testerAlgorithmes(taille, repetitions, true, 0);
            
            // Test 2 : Graphe Partiel
            testerAlgorithmes(taille, repetitions, false, 5);
        }
    }

    // lance le teste des algorithems
    private static void testerAlgorithmes(int taille, int repetitions, boolean estComplet, int k) {
        String type = estComplet ? "COMPLET" : "PARTIEL (k=" + k + ")";
        System.out.println("Test sur graphe " + type + " (" + repetitions + " repetitions) :");

        double tempsMoyenGlouton = 0, distMoyenneGlouton = 0;
        double tempsMoyenMST = 0, distMoyenneMST = 0;
        double tempsMoyenMM = 0, distMoyenneMM = 0;

        for (int i = 0; i < repetitions; i++) {
            Graphe g = new Graphe();
            for (int n = 1; n <= taille; n++) g.addNoeud(n);
            g.positionner(); // Coordonnees aleatoires
            
            if (estComplet) g.complet();
            else g.partiel(k);

            long debut, fin;

            // 2. Test Glouton
            debut = System.currentTimeMillis();
            List<Noeud> chGlouton = g.Glouton();
            fin = System.currentTimeMillis();
            tempsMoyenGlouton += (fin - debut);
            distMoyenneGlouton += calculerDistance(g, chGlouton);

            // 3. Test MST
            debut = System.currentTimeMillis();
            List<Noeud> chMST = g.MST_TSP();
            fin = System.currentTimeMillis();
            tempsMoyenMST += (fin - debut);
            distMoyenneMST += calculerDistance(g, chMST);

            // 4. Test MM (Christofides)
            debut = System.currentTimeMillis();
            List<Noeud> chMM = g.MM_TSP();
            fin = System.currentTimeMillis();
            tempsMoyenMM += (fin - debut);
            distMoyenneMM += calculerDistance(g, chMM);
        }

        // affichage des resultats
        System.out.printf("  GLOUTON : Temps = %5.1f ms , Distance = %7.2f\n", (tempsMoyenGlouton/repetitions), (distMoyenneGlouton/repetitions));
        System.out.printf("  MST     : Temps = %5.1f ms , Distance = %7.2f\n", (tempsMoyenMST/repetitions), (distMoyenneMST/repetitions));
        System.out.printf("  MM      : Temps = %5.1f ms , Distance = %7.2f\n", (tempsMoyenMM/repetitions), (distMoyenneMM/repetitions));
        System.out.println();
    }

    // calcule la longueur d'un circuit trouver
    private static double calculerDistance(Graphe g, List<Noeud> chemin) {
        if (chemin == null || chemin.size() < 2) return 0.0;
        double total = 0;
        for (int i = 0; i < chemin.size() - 1; i++) {
            total += g.distance(chemin.get(i), chemin.get(i + 1));
        }
        return total;
    }

    // affiche le resultat
    private static void afficherResultat(Graphe g, List<Noeud> chemin) {
        if (chemin == null || chemin.isEmpty()) return;

        double distanceTotale = 0;
        System.out.print("Chemin : ");

        // Une seule boucle pour afficher ET calculer la distance
        for (int i = 0; i < chemin.size() - 1; i++) {
            System.out.print(chemin.get(i).id + " -> ");
            distanceTotale += g.distance(chemin.get(i), chemin.get(i + 1));
        }

        // Affiche le tout dernier noeud du chemin et la distance finale
        System.out.println(chemin.get(chemin.size() - 1).id);
        System.out.printf("Distance totale = %.2f \n", distanceTotale);
    }

}