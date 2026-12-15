package irrgarten;

public class Weapon extends CombatElement{
    public Weapon(float power, int uses){
        super(power, uses);
    }
    public float attack(){
        return super.produceEffect();
    }
    @Override
    public String toString(){
        String formato = "W";
        formato += super.toString();
        return formato;    
    }
} 