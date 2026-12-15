package irrgarten;
import java.util.ArrayList;
import java.util.Iterator;

public class Player extends LabyrinthCharacter {
    private static final int MAX_WEAPONS = 2;
    private static final int MAX_SHIELDS = 3;
    private static final int INITIAL_HEALTH = 10;
    private static final int HITS2LOSE = 3;

    private char number;
    private int consecutiveHits = 0;
    private ArrayList<Weapon> weapons;
    private ArrayList<Shield> shields;
    private ShieldCardDeck shieldCardDeck;
    private WeaponCardDeck weaponCardDeck;

    public Player(char number, float intelligence, float strength){
        super("Player #" + number, intelligence, strength, INITIAL_HEALTH);
        this.number = number;
        this.weapons = new ArrayList<>();
        this.shields = new ArrayList<>();
        shieldCardDeck = new ShieldCardDeck();
        weaponCardDeck = new WeaponCardDeck();
    }
    public Player(Player other){
        super(other);
        this.number = other.number;
        this.consecutiveHits = other.consecutiveHits;
        this.weapons = new ArrayList<>();
        for(Weapon weapon: other.weapons){
            this.weapons.add(weapon);
        }
        this.shields = new ArrayList<>();
        for(Shield shield: other.shields){
            this.shields.add(shield);
        }
        shieldCardDeck =  other.shieldCardDeck;
        weaponCardDeck = other.weaponCardDeck;   
    }
    public void resurrect(){
        this.weapons = new ArrayList<>();
        this.shields = new ArrayList<>();
        setHealth(INITIAL_HEALTH);
        resetHits();
    }
    public char getNumber(){
        return number;
    }
    public Directions move(Directions direction,ArrayList<Directions> validMoves){
        Directions res;
        int size = validMoves.size();
        boolean contained = validMoves.contains(direction);
        if(size > 0 && !contained){
            res = validMoves.get(0);
        }else{
            res = direction;
        }
        return res;
    }
    @Override
    public float attack(){
        return super.getStrength() + sumWeapons();
    }
    @Override
    public boolean defend(float receivedAttack){
        return manageHit(receivedAttack);
    }
    public void receiveReward(){
        int wReward = Dice.weaponsReward();
        int sReward = Dice.shieldsReward();
        for(int i = 0; i < wReward;i++){
            Weapon wnew = newWeapon();
            receiveWeapon(wnew);
        }
        for(int i = 0; i < sReward;i++){
            Shield snew = newShield();
            receiveShield(snew);
        }
        int extraHealth = Dice.healthReward();
        setHealth(extraHealth + super.getHealth());
    }
    private void receiveWeapon(Weapon w){
        Iterator<Weapon> iterator = weapons.iterator();
        while(iterator.hasNext()){
            Weapon wi = iterator.next();
            boolean discard = wi.discard();
            if(discard){
                iterator.remove();
            }
        }
        int size = weapons.size();
        if(size < MAX_WEAPONS){
            weapons.add(w);
        }
    }
    private void receiveShield(Shield s){
        Iterator<Shield> iterator = shields.iterator();
        while(iterator.hasNext()){
            Shield si = iterator.next();
            boolean discard = si.discard();
            if(discard){
                iterator.remove();
            }
        }
        int size = shields.size();
        if(size < MAX_SHIELDS){
            shields.add(s);
        }
    }
    private Weapon newWeapon(){
        return weaponCardDeck.nextCard();
    }
    private Shield newShield(){
        return shieldCardDeck.nextCard();
    }
    protected float sumWeapons(){
        float sum = 0;
        for(Weapon w: weapons){
            sum += w.attack();
        }
        return sum;
    }
    protected float sumShields(){
        float sum = 0;
        for(Shield s: shields){
            sum += s.protect();
        }
        return sum;
    }
    protected float defensiveEnergy(){
        return super.getIntelligence() + sumShields();
    }
    private boolean manageHit(float receivedAttack){
        boolean lose;
        float defense = defensiveEnergy();
        if(defense < receivedAttack){
            gotWounded();
            incConsecutiveHits();
        }else{
            resetHits();
        }
        if(consecutiveHits == HITS2LOSE || dead()){
            resetHits();
            lose = true;
        }else{
            lose = false;
        }
        return lose;
    }
    private void resetHits(){
        consecutiveHits = 0;
    }
    private void incConsecutiveHits(){
        consecutiveHits++;
    }
    @Override
    public String toString(){
        String formato = super.toString();
        formato += "Weapons: " + weapons.toString() + " " +
               "Shields: " + shields.toString() + "\n";
        return formato;
    }
}
