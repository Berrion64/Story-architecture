package epic.H9;
import epic.domain.des.Des; import java.util.List; import java.util.ArrayDeque; import java.util.Queue;
/** Dés déterministes pour les tests H9; chaque appel consomme un résultat prédéfini. */
public final class DesFixes implements Des { private final Queue<Integer> jets; public DesFixes(Integer... jets){this.jets=new ArrayDeque<>(List.of(jets));}
 @Override public ResultatDe roll(int nb,int faces,int bonus){List<Integer> resultat=new java.util.ArrayList<>();for(int i=0;i<nb;i++){Integer jet=jets.poll();if(jet==null||jet<1||jet>faces)throw new IllegalStateException("Jet de test manquant ou invalide");resultat.add(jet);}return new ResultatDe(resultat.stream().mapToInt(Integer::intValue).sum()+bonus,resultat,bonus);}}
