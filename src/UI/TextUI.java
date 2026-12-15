
package UI;

import irrgarten.Directions;
import irrgarten.GameState;
import java.util.Scanner;


public class TextUI implements UI{
    
    private static Scanner in = new Scanner(System.in);
    
    private char readChar() {
        while (true) {
            String s = in.nextLine().trim();
            if (!s.isEmpty()) {
                return Character.toLowerCase(s.charAt(0));
            }
            System.out.print("Introduce w, a, s o d: ");
        }
    }

    @Override
    public Directions nextMove() {
        System.out.print("Where? (w/a/s/d): ");
        
        Directions direction = Directions.DOWN;
        boolean gotInput = false;
        
        while (!gotInput) {
            char c = readChar();
            switch(c) {
                case 'w':
                    System.out.print(" UP\n");
                    direction = Directions.UP;
                    gotInput = true;
                    break;
                case 's':
                    System.out.print(" DOWN\n");
                    direction = Directions.DOWN;
                    gotInput = true;
                    break;
                case 'd':
                    System.out.print("RIGHT\n");
                    direction = Directions.RIGHT;
                    gotInput = true;
                    break;
                case 'a':
                    System.out.print(" LEFT\n");
                    direction = Directions.LEFT;
                    gotInput = true;    
                    break;
            }
        }    
        return direction;
    }
    
    @Override
    public void showGame(GameState gameState) {
        System.out.println("LABERINTO:\n");
        System.out.println(gameState.getLabyrinth());

        System.out.println("JUGADORES:");
        System.out.println(gameState.getPlayers());

        System.out.println("MONSTRUOS:");
        System.out.println(gameState.getMonsters());

        System.out.println("TURNO ACTUAL:");
        System.out.println("Current player index: " + gameState.getCurrentPlayer());

        System.out.println("HAY GANADOR?");
        System.out.println(gameState.getWinner() ? "¡¡HAY GANADOR!!" : "No hay ganador...");

        System.out.println("LOG (último paso)");
        String log = gameState.getLog();
        if (log == null || log.isEmpty()) {
            System.out.println("[sin eventos en este turno]");
        } else {
            System.out.println(log + "fin de este showGame");
        }
    }

    
}
