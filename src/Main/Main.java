package Main;

import UI.GuiUI;
import controller.Controller;
import irrgarten.Game;

/**
 * Punto de entrada principal de la aplicación Irrgarten (modo gráfico Swing).
 *
 * @author Adrián Moreno Frías
 */
public class Main {
    public static void main(String[] args){
        Game g1 = new Game(2);
        GuiUI ui1 = new GuiUI();
        Controller c1 = new Controller(g1, ui1);
        c1.play();
    }
}
