package irrgarten;
import java.util.ArrayList;

public class Labyrinth {
    private static final char BLOCK_CHAR = 'X';
    private static final char EMPTY_CHAR = '-';
    private static final char MONSTER_CHAR = 'M';
    private static final char COMBAT_CHAR = 'C';
    private static final char EXIT_CHAR = 'E';
    private static final int ROW = 0;
    private static final int COL = 1;
    
    private int nRows;
    private int nCols;
    private int exitRow;
    private int exitCol;
    private Monster[][] monsters;
    private Player[][] players;
    private char[][] labyrinth;

    public Labyrinth(int nRows, int nCols, int exitRow, int exitCol){
        this.nRows = nRows;
        this.nCols = nCols;
        this.exitRow = exitRow;
        this.exitCol = exitCol;

        this.monsters = new Monster[nRows][nCols];
        this.players = new Player[nRows][nCols];
        this.labyrinth = new char[nRows][nCols];

        for (int i = 0; i < nRows; i++) {
            for (int j = 0; j < nCols; j++) {
                labyrinth[i][j] = EMPTY_CHAR;
            }
        }

        if (posOK(exitRow, exitCol)) {
            labyrinth[exitRow][exitCol] = EXIT_CHAR;
        }
    }

    public void spreadPlayers(ArrayList<Player> players){
        for(Player p : players){
            int[] pos = randomEmptyPos();
            putPlayer2D(-1,-1,pos[ROW],pos[COL],p);
        } 
    }
    public boolean haveAWinner(){
        if(!posOK(exitRow,exitCol)) return false;
        return players[exitRow][exitCol] != null;
    }
    public void addMonster(int row,int col,Monster monster){
        if(posOK(row, col) && emptyPos(row, col)){
            labyrinth[row][col] = MONSTER_CHAR;
            monster.setPos(row, col);
            monsters[row][col] = monster;
        }
    }
    public Monster putPlayer(Directions direction,Player player){
        int oldRow = player.getRow();
        int oldCol = player.getCol();
        int[] newPos = dir2Pos(oldRow, oldCol, direction);
        Monster monster = putPlayer2D(oldRow,oldCol,newPos[ROW],newPos[COL],player);
        return monster;
    }
    public void addBlock(Orientation orientation,int startRow,int startCol,int length){
        int incRow, incCol;
        if(orientation == Orientation.VERTICAL){
            incRow = 1;
            incCol = 0;
        }else{
            incRow = 0;
            incCol = 1;
        }
        int currRow = startRow;
        int currCol = startCol;
        while(length > 0){
            if(posOK(currRow, currCol) && emptyPos(currRow, currCol) && length > 0){
                labyrinth[currRow][currCol] = BLOCK_CHAR;
                length -= 1;
            }
            currRow += incRow;
            currCol += incCol;
            if(!posOK(currRow,currCol)) length = 0;
        }
    }
    public ArrayList<Directions> validMoves(int row,int col){
        ArrayList<Directions> output = new ArrayList<>();
        if(canStepOn(row+1, col)){
            output.add(Directions.DOWN);
        }
        if(canStepOn(row-1, col)){
            output.add(Directions.UP);
        }
        if(canStepOn(row, col+1)){
            output.add(Directions.RIGHT);
        }
        if(canStepOn(row, col-1)){
            output.add(Directions.LEFT);
        }
        return output;
    }
    private boolean posOK(int row,int col){
        return (row >= 0 && row < nRows && col >= 0 && col < nCols);
    }
    private boolean emptyPos(int row,int col){
        if (posOK(row, col)) {
            return labyrinth[row][col] == EMPTY_CHAR;
        }
        return false;
    }
    private boolean monsterPos(int row,int col){
        if (posOK(row, col)) {
            return labyrinth[row][col] == MONSTER_CHAR;
        }
        return false;
    }
    private boolean exitPos(int row,int col){
        if (posOK(row, col)) {
            return labyrinth[row][col] == EXIT_CHAR;
        }
        return false;
    }
    private boolean combatPos(int row,int col){
        if (posOK(row, col)) {
            return players[row][col] != null && monsters[row][col] != null && !monsters[row][col].dead();
        }
        return false;
    }
    private boolean canStepOn(int row,int col){
        return posOK(row, col) && (emptyPos(row, col) || monsterPos(row, col) || exitPos(row, col));
    }
    private void updateOldPos(int row,int col){
        if(posOK(row, col)){
            if(combatPos(row,col)){
                labyrinth[row][col] = MONSTER_CHAR;
            }else{
                labyrinth[row][col] = EMPTY_CHAR;
            }
        }
    }
    private int[] dir2Pos(int row,int col,Directions direction){
        int newRow = row;
        int newCol = col;
        
        if(direction == Directions.UP) newRow--;
        else if(direction == Directions.DOWN) newRow++;
        else if(direction == Directions.LEFT) newCol--;
        else if(direction == Directions.RIGHT) newCol++;
        
        return new int[]{newRow, newCol};
    }
    private int[] randomEmptyPos(){
        int maxAttempts = nRows * nCols * 4;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            int r = Dice.randomPos(nRows);
            int c = Dice.randomPos(nCols);
            if (posOK(r, c) && emptyPos(r, c)) {
                return new int[]{r, c};
            }
        }
        for (int r = 0; r < nRows; r++) {
            for (int c = 0; c < nCols; c++) {
                if (emptyPos(r, c)) {
                    return new int[]{r, c};
                }
            }
        }
        throw new IllegalStateException("No empty positions available in the labyrinth.");
    }
    private Monster putPlayer2D(int oldRow,int oldCol,int row,int col,Player player){
        Monster output = null;
        if(canStepOn(row, col)){
            if(posOK(oldRow, oldCol)){
                Player p = players[oldRow][oldCol];
                if(p == player){
                    updateOldPos(oldRow, oldCol);
                    players[oldRow][oldCol] = null;
                }
            }
            boolean monsterPos = monsterPos(row, col);
            if(monsterPos){
                labyrinth[row][col] = COMBAT_CHAR;
                output = monsters[row][col];
            }else{
                if(!exitPos(row, col)){
                    char number = player.getNumber();
                    labyrinth[row][col] = number;
                }
            }
            players[row][col] = player;
            player.setPos(row, col);
        }
        return output;
    }
    public void placeFuzzy(FuzzyPlayer fuzzy){
        if(fuzzy == null) return;

        int r = fuzzy.getRow();
        int c = fuzzy.getCol();
        char num = fuzzy.getNumber();
        if(posOK(r, c)){
            players[r][c] = fuzzy;
            if (!exitPos(r, c)) {
                labyrinth[r][c] = num;
            }
        }
    }

    @Override
    public String toString(){
        StringBuilder res = new StringBuilder();
        for (int r = 0; r < nRows; r++){
            for (int c = 0; c < nCols; c++){
                res.append(labyrinth[r][c]);
                if (c < nCols - 1) {
                    res.append(' ');
                }
            }
            res.append('\n');
        }
        return res.toString();
    }
}