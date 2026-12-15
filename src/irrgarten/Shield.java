package irrgarten;

public class Shield extends CombatElement{
    public Shield(float protection, int uses){
        super(protection, uses);
    }
    public float protect(){
        return super.produceEffect();
    }
    @Override
    public String toString(){
        String formato = "S";
        formato += super.toString();
        return formato;
    }
}