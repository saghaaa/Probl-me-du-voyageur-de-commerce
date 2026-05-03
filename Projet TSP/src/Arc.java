public class Arc {
    Noeud source; // Changé en package-private pour l'accès facile
    Noeud cible;
    double poids; // Le coût (v) de l'arête

    public Arc(Noeud x, Noeud y, double poids) {
        this.source = x;
        this.cible = y;
        this.poids = poids;
    }

    @Override
    public String toString() {
        return source.id + " --(" + poids + ")--> " + cible.id;
    }
    
}
