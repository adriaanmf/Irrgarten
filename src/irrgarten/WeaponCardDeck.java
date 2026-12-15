package irrgarten;

public class WeaponCardDeck extends CardDeck<Weapon>{
    @Override
    protected void addCards(){
        int numero = 20;
        for (int i=0; i<numero; i++){
            Weapon arma = new Weapon(Dice.weaponPower(), Dice.usesLeft());
            addCard(arma);
        }
    }
}
