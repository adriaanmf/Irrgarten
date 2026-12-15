package irrgarten;

import java.util.ArrayList;
import java.util.Collections;

public abstract class CardDeck<T extends CombatElement>{
    private ArrayList<T> cardDeck;

    public CardDeck(){
        cardDeck = new ArrayList<>();
    }

    protected abstract void addCards();
    protected void addCard(T card){
        cardDeck.add(card);
    }
    public T nextCard(){
        if(cardDeck.isEmpty()){
            addCards();
            Collections.shuffle(cardDeck);
        }
        T res = cardDeck.get(0);
        cardDeck.remove(0);
        return res;
    }
}