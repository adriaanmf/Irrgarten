package irrgarten;

import java.util.ArrayList;

public class FuzzyPlayer extends Player{
    public FuzzyPlayer(Player other){
        super(other);
    }
    @Override
    public Directions move(Directions direction, ArrayList<Directions> validMoves){
        if (validMoves == null || validMoves.isEmpty()) {
            return direction;
        }
        Directions preferred = super.move(direction, validMoves);
        return Dice.nextStep(preferred, validMoves, getIntelligence());
    }
    @Override
    public float attack(){
        return super.sumWeapons() + Dice.intensity(getStrength());
    }
    @Override
    protected float defensiveEnergy(){
        return super.sumShields() + Dice.intensity(getIntelligence());
    }
    @Override
    public String toString(){
        return "Fuzzy" + super.toString();
    }
}  