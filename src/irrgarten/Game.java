package irrgarten;

import java.util.ArrayList;

/**
 * Orquesta la lógica principal de la partida de Irrgarten.
 *
 * @author Adrián Moreno Frías
 */
public class Game {
    private static final int MAX_ROUNDS = 10;
    private int currentPlayerIndex;
    private String log;
    private Player currentPlayer;
    private Labyrinth labyrinth;
    private ArrayList<Player> players;
    private ArrayList<Monster> monsters;

    public Game(int nplayers){
        this.players = new ArrayList<>();
        for (int i = 0; i < nplayers; i++) {
            char aux = (char)(i + '0');
            players.add(new Player(aux,Dice.randomIntelligence(), Dice.randomStrength()));
        }
        this.currentPlayerIndex = Dice.whoStarts(nplayers);
        this.currentPlayer = players.get(currentPlayerIndex);
        this.monsters = new ArrayList<>();
        this.log = "";
        labyrinth = new Labyrinth(10,10,9,9);
        configureLabyrinth();
        this.labyrinth.spreadPlayers(this.players);
    }
    public boolean finished(){
        return labyrinth.haveAWinner();
    }
    public boolean nextStep(Directions preferredDirection){
        log = "";
        boolean dead = currentPlayer.dead();
        if(!dead){
            Directions direction = actualDirection(preferredDirection);
            if(direction != preferredDirection){
                logPlayerNoOrders();
            }
            Monster monster = labyrinth.putPlayer(direction,currentPlayer);
            if(monster == null){
                logNoMonster();
            }else{
                GameCharacter winner = combat(monster);
                manageReward(winner);
            }
        }else{
            manageResurrection();
        }
        boolean endGame = finished();
        if(!endGame){
            nextPlayer();
        }
        return endGame;
    }
    public GameState getGameState(){
        return new GameState(this.labyrinth.toString(),
                             this.players.toString(),
                             this.monsters.toString(),
                             this.currentPlayerIndex,
                             this.finished(),
                             this.log);
    }
    private void configureLabyrinth(){
        labyrinth.addBlock(Orientation.HORIZONTAL, 1, 0,5);
        labyrinth.addBlock(Orientation.HORIZONTAL, 5, 2,4);
        labyrinth.addBlock(Orientation.VERTICAL, 2, 0,5);
        int pos1[] = {7,3};
        Monster m1 = new Monster ("m1",Dice.randomIntelligence(),Dice.randomStrength());
        monsters.add(m1);
        labyrinth.addMonster(pos1[0], pos1[1], monsters.get(0));
        int pos2[] = {8,8};
        Monster m2 = new Monster ("m2",Dice.randomIntelligence(),Dice.randomStrength());
        monsters.add(m2);
        labyrinth.addMonster(pos2[0], pos2[1], monsters.get(1));
        int pos3[] = {4,5};
        Monster m3 = new Monster ("m3",Dice.randomIntelligence(),Dice.randomStrength());
        monsters.add(m3);
        labyrinth.addMonster(pos3[0], pos3[1], monsters.get(2));
    }
    
    private void nextPlayer(){
        this.currentPlayerIndex = (this.currentPlayerIndex + 1) % this.players.size();
        this.currentPlayer = this.players.get(this.currentPlayerIndex);
    }
    private Directions actualDirection(Directions preferredDirection){
        int currentRow = currentPlayer.getRow();
        int currentCol = currentPlayer.getCol();
        ArrayList<Directions> validMoves = labyrinth.validMoves(currentRow, currentCol);
        return currentPlayer.move(preferredDirection,validMoves);
    }
    private GameCharacter combat(Monster monster){
        int rounds = 0;
        GameCharacter winner = GameCharacter.PLAYER;
        float playerAttack = currentPlayer.attack();
        boolean lose = monster.defend(playerAttack);
        while(!lose && rounds < MAX_ROUNDS){
            winner = GameCharacter.MONSTER;
            rounds++;
            float monsterAttack = monster.attack();
            lose = currentPlayer.defend(monsterAttack);
            if(!lose){
                playerAttack = currentPlayer.attack();
                winner = GameCharacter.PLAYER;
                lose = monster.defend(playerAttack);
            }
        }
        logRounds(rounds, MAX_ROUNDS);
        return winner;
    }
    private void manageReward(GameCharacter winner){
        if(winner == GameCharacter.PLAYER){
            currentPlayer.receiveReward();
            logPlayerWon();
        }else{
            logMonsterWon();
        }
    }
    private void manageResurrection(){
        boolean resurrect = Dice.resurrectPlayer();
        if(resurrect){
            logResurrected();
            FuzzyPlayer resucitado = new FuzzyPlayer(currentPlayer);
            resucitado.resurrect();
            currentPlayer = resucitado;
            players.set(currentPlayerIndex,resucitado);
            labyrinth.placeFuzzy(resucitado);
        }else{
            logPlayerSkipTurn();
        }
    }
    private void logPlayerWon(){
        log += "El jugador ganó el combate.\n";
    }
    private void logMonsterWon(){
        log += "El monstruo ganó el combate.\n";
    }
    private void logResurrected(){
        log += "El jugador ha resucitado.\n";
    }
    private void logPlayerSkipTurn(){
        log += "El jugador perdió el turno por estar muerto.\n";
    }
    private void logPlayerNoOrders(){
        log += "El jugador no ha seguido las instrucciones.\n";
    }
    private void logNoMonster(){
        log += "El jugador se ha movido a una celda vacía o no ha podido moverse.\n";
    }
    private void logRounds(int rounds,int max){
        log += "Se han producido " + rounds + " rondas de " + max + ".\n";
    }
}
