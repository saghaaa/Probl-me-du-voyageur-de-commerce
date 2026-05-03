import java.util.LinkedList;
import java.util.Objects;

public class Noeud {
    int id;
    double abs;
    double ord;
    boolean mark;
    LinkedList<Arc> succ;

    public Noeud(int id) {
        this.id = id;
        this.abs = 0;
        this.ord = 0;
        this.mark = false;
        this.succ = new LinkedList<>();
    }

    public String toString() {
        String s = "Noeud:" + id +"("+abs+","+ord+ ") successeurs: ";
        for (Arc a : succ) {
            s += a.cible.id + " ";
        }
        return s;
    }

    public boolean hasSuccesseur(int j) {
        for (Arc arc : succ) {
            if (arc.cible.id == j) return true;
        }
        return false;
    }
//pour evieter les bugs avec les hset
    @Override
    //cette methode sert a definire si 2 noeuds sont consideres identique 
public boolean equals(Object o) {
    if (this == o) return true;//indetique
    if (!(o instanceof Noeud)) return false;//pas compatible 
    Noeud n = (Noeud) o;
    return id == n.id;// 2 noeud sont egeaux si leur id est identique 
}

@Override
public int hashCode() {
    return Objects.hash(id);
}
//ces 2 dernieres methodes sert a eviter les doublons dans DFS et MST
}
