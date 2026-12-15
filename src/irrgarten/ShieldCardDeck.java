package irrgarten;

public class ShieldCardDeck extends CardDeck<Shield>{
    @Override
    protected void addCards(){
        int numero = 20;
        for (int i=0; i<numero; i++){
            Shield escudo = new Shield(Dice.shieldPower(), Dice.usesLeft());
            addCard(escudo);
        }
    }
}
