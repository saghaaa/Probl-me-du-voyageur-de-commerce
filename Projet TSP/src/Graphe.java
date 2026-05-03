import java.util.*;

public class Graphe {
    private LinkedList<Noeud> noeuds;
    private HashMap<Integer, Noeud> hmap;

    public Graphe() {
        noeuds = new LinkedList<>();
        hmap = new HashMap<>();
    }

    public void addNoeud(int n) {
        if (!hmap.containsKey(n)) {
            Noeud nouveau = new Noeud(n);
            noeuds.add(nouveau);
            hmap.put(n, nouveau);
        }
    }

    public Noeud getNoeud(int n) {
        return hmap.get(n);
    }

    public List<Noeud> getNoeuds() {
        return noeuds;
    }

    public void addArc(int x, int y, int poids) {
        addNoeud(x);
        addNoeud(y);
        Noeud source = getNoeud(x);
        Noeud cible = getNoeud(y);
        if (source != null && !source.hasSuccesseur(y)) {
            source.succ.add(new Arc(source, cible, poids));
        }
    }

    //Algorithme de Kruskal
   public List<Arc> kruskal() {

    List<Arc> edges = new ArrayList<>();

    // recuperer toutes les aretes sans doublons
    for (Noeud n : noeuds) {
        for (Arc a : n.succ) {
            if (a.source.id < a.cible.id) {
                edges.add(a);
            }
        }
    }

    // trier par poids
    edges.sort(Comparator.comparingDouble(a -> a.poids));

    // Union-Find
    HashMap<Noeud, Noeud> parent = new HashMap<>();
    for (Noeud n : noeuds) {
        parent.put(n, n);
    }

    List<Arc> mst = new ArrayList<>();

    for (Arc a : edges) {

        Noeud root1 = find(parent, a.source);
        Noeud root2 = find(parent, a.cible);

        if (root1 != root2) {
            mst.add(a);
            parent.put(root1, root2);
        }
    }

    return mst;
}

    //methode union-find
    private Noeud find(HashMap<Noeud, Noeud> parent, Noeud n) {
        if (parent.get(n) == n) return n;
        return find(parent, parent.get(n));
    }

    //La methode positionner
    public void positionner(){
        for(Noeud n :noeuds){
            n.abs = Math.round(Math.random() * 100.0)/100.0;
            n.ord = Math.round(Math.random() * 100.0)/100.0;
        }
    }

    // methodes distance 
    public double distance(Noeud a , Noeud b ){
        double dx = a.abs -b.abs;
        double dy = a.ord -b.ord;
        return Math.sqrt(dx * dx + dy * dy);
    }

    //methode distanceHaversine
    public double distanceHaversine(Noeud a, Noeud b) {

        double R = 6371; // rayon de la Terre en km

        double lat1 = Math.toRadians(a.abs);
        double lon1 = Math.toRadians(a.ord);
        double lat2 = Math.toRadians(b.abs);
        double lon2 = Math.toRadians(b.ord);

        double dlat = lat2 - lat1;
        double dlon = lon2 - lon1;

        double h = Math.sin(dlat / 2) * Math.sin(dlat / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(dlon / 2) * Math.sin(dlon / 2);

        double c = 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h));

        return R * c;
    }
    
    // methode complet
    public void complet(){
        for(Noeud i : noeuds){
            for(Noeud j : noeuds){
                if(i.id != j.id){
                    double d = distance(i,j);
                    if(i.id < j.id){
                        //sert a eviter les doublons
                        i.succ.add(new Arc(i, j, d));
                        j.succ.add(new Arc(j, i, d));

                    }
                }

            }
        }
    }

    // methode partiel
    public void partiel(int k) {
        for (Noeud i : noeuds) {
            ArrayList<Noeud> voisins = new ArrayList<>(noeuds);
            
            // On retire le noeud 'i' de sa propre liste de voisins
            voisins.remove(i);

            voisins.sort((a, b) ->
                Double.compare(distance(i, a), distance(i, b))
            );

            int connectes = 0;
            
            for (Noeud j : voisins) {
                // des qu'on a relie les k plus proches, on passe au noeud suivant
                if (connectes >= k) break;

                if (!i.hasSuccesseur(j.id)) {
                    double d = distance(i, j);
                    i.succ.add(new Arc(i, j, d));
                    j.succ.add(new Arc(j, i, d)); // Graphe non oriente
                }
                
                connectes++;
            }
        }
    }

    // methode Glouton
    public List<Noeud> Glouton() {
        List<Noeud> chemin = new ArrayList<>();
        Set<Noeud> nonvisites = new HashSet<>(noeuds);

        if (noeuds.isEmpty()) return chemin;

        // depart d'un noeud choisi au hasard
        Noeud courant = noeuds.get(new Random().nextInt(noeuds.size()));
        chemin.add(courant);
        nonvisites.remove(courant);

        boolean cheminPossible = true;

        while (!nonvisites.isEmpty() && cheminPossible) {
            Noeud prochain = null;
            double minDist = Double.MAX_VALUE;

            //recherche du prochain voisin
            for (Arc arc : courant.succ) {
                Noeud voisin = arc.cible;
                
                if (nonvisites.contains(voisin) && arc.poids < minDist) {
                    minDist = arc.poids;
                    prochain = voisin;
                }
            }

            // Si on a trouve un voisin valide
            if (prochain != null) {
                courant = prochain;
                chemin.add(courant);
                nonvisites.remove(courant);
            } else {
                cheminPossible = false;
            }
        }

        if (!chemin.isEmpty()) {
            chemin.add(chemin.get(0));
        }

        return chemin;
    }

    // parcour en profondeur DFS
    private void dfs(Noeud courant,Map<Noeud, List<Noeud>> adj,Set<Noeud> vus,List<Noeud> parcours) {
        vus.add(courant);
        parcours.add(courant);

        for (Noeud voisin : adj.get(courant)) {
            if (!vus.contains(voisin)) {
                dfs(voisin, adj, vus, parcours);
            }
        }
    }

    // metrhode MST 
    public List<Noeud> MST_TSP() {

        //  construire MST
        List<Arc> mst = kruskal();//construction de larbre de recouvrement minimal

        //  construire graphe d’adjacence (chaque noeud avec ca liste de voisins)
        Map<Noeud, List<Noeud>> adj = new HashMap<>();

        for (Noeud n : noeuds) {
            adj.put(n, new ArrayList<>());
        }
        //la on ajoute les connexions dans les deux sens (on obtient un arbre non oriete )
        for (Arc a : mst) {
            adj.get(a.source).add(a.cible);
            adj.get(a.cible).add(a.source);
        }

        //parcours en profondeur 
        List<Noeud> parcours = new ArrayList<>();//chemin
        Set<Noeud> vus = new HashSet<>();//noeud marquer 

        Noeud depart = noeuds.getFirst();
        dfs(depart, adj, vus, parcours); //appelle a la methode dfs 

        // suppression des doublons ( on garde uniquement la premiere visite de chaque noeud)
        List<Noeud> chemin = new ArrayList<>();
        Set<Noeud> dejaVu = new HashSet<>();
    
        for (Noeud n : parcours) {
            //si le noeud nest pas encore ajouter on lajoute au chemin final et le marquer comme deja utiliser 
            if (!dejaVu.contains(n)) {
                chemin.add(n);
                dejaVu.add(n);
            }
        }

        //  fermer le cycle
        chemin.add(chemin.get(0));//ajouter le noeud de depart a la fin de la liste

        return chemin;
    }

    // methode trouverNoeudsImpairs
    private List<Noeud> trouverNoeudsImpairs(List<Arc> mst) {
        Map<Noeud, Integer> degres = new HashMap<>();
        
        // initialisation
        for (Noeud n : noeuds) {
            degres.put(n, 0);
        }
        
        // Compter les aretes pour chaque noeud
        for (Arc a : mst) {
            degres.put(a.source, degres.get(a.source) + 1);
            degres.put(a.cible, degres.get(a.cible) + 1);
        }
        
        // ajout de s noeuda impaires dans la listes impairs
        List<Noeud> impairs = new ArrayList<>();
        for (Map.Entry<Noeud, Integer> entry : degres.entrySet()) {
            if (entry.getValue() % 2 != 0) {
                impairs.add(entry.getKey());
            }
        }
        return impairs;
    }

    // methode couplageGlouton
    private List<Arc> couplageGlouton(List<Noeud> impairs) {
        List<Arc> couplage = new ArrayList<>();
        Set<Noeud> restants = new HashSet<>(impairs);
        
        while (!restants.isEmpty()) {
            // prend un noeud au hasard parmi ceux qui restent
            Noeud u = restants.iterator().next();
            restants.remove(u);
            
            Noeud meilleurVoisin = null;
            double minD = Double.MAX_VALUE;
            
            // cherche le plus proche voisin
            for (Noeud v : restants) {
                double d = distance(u, v);
                if (d < minD) {
                    minD = d;
                    meilleurVoisin = v;
                }
            }
            
            // cree l'arc de couplage
            if (meilleurVoisin != null) {
                couplage.add(new Arc(u, meilleurVoisin, minD));
                restants.remove(meilleurVoisin);
            }
        }
        return couplage;
    }

    // methode minimal matcing ( christophides )
    public List<Noeud> MM_TSP() {
        List<Arc> mst = kruskal();
        List<Noeud> impairs = trouverNoeudsImpairs(mst);
        List<Arc> couplage = couplageGlouton(impairs);
        
        Map<Noeud, List<Noeud>> multiAdj = new HashMap<>();
        for (Noeud n : noeuds) {
            multiAdj.put(n, new ArrayList<>());
        }
        
        for (Arc a : mst) {
            multiAdj.get(a.source).add(a.cible);
            multiAdj.get(a.cible).add(a.source);
        }

        for (Arc a : couplage) {
            multiAdj.get(a.source).add(a.cible);
            multiAdj.get(a.cible).add(a.source);
        }
        
        List<Noeud> parcours = new ArrayList<>();
        Set<Noeud> vus = new HashSet<>();
        
         dfs(noeuds.getFirst(), multiAdj, vus, parcours);
        
        //fermer le cycle en ajoutant le premier neoud ajouter
        parcours.add(parcours.get(0));
        
        return parcours;
    }

    // methode chargerDepuisCSV
    public void chargerDepuisCSV(String nomFichier) {
        try {
            java.io.File file = new java.io.File(nomFichier);
            if (!file.exists()) {
                System.out.println("Le fichier " + nomFichier + " est introuvable.");
                return;
            }

            java.util.Scanner sc = new java.util.Scanner(file);
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                // On ignore l'en-tête "GEO" ou les lignes vides
                if (line.isEmpty() || line.startsWith("GEO")) continue;

                String[] parts = line.split(";");
                if (parts.length >= 3) {
                    int id = Integer.parseInt(parts[0]);
                    double x = Double.parseDouble(parts[1]);
                    double y = Double.parseDouble(parts[2]);

                    this.addNoeud(id);
                    Noeud n = this.getNoeud(id);
                    n.abs = x;
                    n.ord = y;
                }
            }
            sc.close();
            System.out.println("Fichier " + nomFichier + " charge avec succes.");
        } catch (Exception e) {
            System.out.println("Erreur lors du chargement : " + e.getMessage());
        }
    }

}