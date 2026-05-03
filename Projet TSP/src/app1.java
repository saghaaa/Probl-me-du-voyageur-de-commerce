import java.io.File;
import java.util.*;

public class App {
    
    public static void main(String[] args) {
        Graphe g = new Graphe();

        chargerGrapheDepuisCSV(g, "2D.csv");

        // generation aleatoire si le fichier est vide.
        if (g.getNoeuds().isEmpty()) {
            System.out.println("Fichier 2D.csv introuvable ou vide. Génération de 10 nœuds aléatoires...");
            for (int i = 1; i <= 10; i++) {
                g.addNoeud(i);
            }
            g.positionner(); // coordonnées aleatoires
        }

        g.complet();
        System.out.println("Graphe cree avec " + g.getNoeuds().size() + " noeuds.\n");

        // 3. Tests comparatifs des 3 algorithmes
        
        System.out.println("\n Algorithme Glouton (Plus Proche Voisin) ");
        List<Noeud> cheminGlouton = g.Glouton();
        afficherResultat(g, cheminGlouton);

        System.out.println("\n Algorithme MST (Arbre Couvrant Minimal) ");
        List<Noeud> cheminMST = g.MST_TSP();
        afficherResultat(g, cheminMST);

        System.out.println("\n Algorithme MM (Minimal Matching / Christofides) ");
        List<Noeud> cheminMM = g.MM_TSP();
        afficherResultat(g, cheminMM);
    }
    
    @SuppressWarnings({"UseSpecificCatch", "ConvertToTryWithResources"})
    private static void chargerGrapheDepuisCSV(Graphe g, String fichierCSV) {
        try {
            File file = new File(fichierCSV);
            if (!file.exists()) return;

            Scanner sc = new Scanner(file);
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(";");
                if (parts.length < 3) continue;

                try {
                    int id = Integer.parseInt(parts[0]);
                    double x = Double.parseDouble(parts[1]);
                    double y = Double.parseDouble(parts[2]);

                    g.addNoeud(id);
                    Noeud n = g.getNoeud(id);
                    n.abs = x;
                    n.ord = y;
                } catch (NumberFormatException e) {
                    System.out.println("Ligne ignorée : " + line);
                }
            }
            sc.close();
        } catch (Exception e) {
            System.out.println("Erreur lecture fichier : " + e.getMessage());
        }
    }

    private static void afficherResultat(Graphe g, List<Noeud> chemin) {
        if (chemin == null || chemin.isEmpty()) {
            System.out.println("Aucun chemin trouvé.");
            return;
        }

        System.out.print("Chemin du vdc : ");
        for (int i = 0; i < chemin.size(); i++) {
            System.out.print(chemin.get(i).id);
            if (i < chemin.size() - 1) {
                System.out.print(" -> ");
            }
        }
        System.out.println();

       double total = 0;
        for (int i = 0; i < chemin.size() - 1; i++) {
            total += g.distance(chemin.get(i), chemin.get(i + 1));
        }

        System.out.println("\tDistance totale = " + String.format("%.2f", total));
    }
}