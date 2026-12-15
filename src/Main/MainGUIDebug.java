package Main;

import irrgarten.Directions;
import irrgarten.Game;
import java.util.concurrent.TimeUnit;
import UI.GuiUI;

public class MainGUIDebug {
    public static void main(String[] args) throws InterruptedException{
        Game game = new Game(2); // 2 jugadores
        GuiUI vista = new GuiUI();
        vista.showGame(game.getGameState());
        TimeUnit.SECONDS.sleep(5);
        game.nextStep(Directions.LEFT);
        vista.showGame(game.getGameState());
    }
}