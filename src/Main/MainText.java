package Main;

import UI.TextUI;
import controller.Controller;
import irrgarten.Game;

public class MainText {
    public static void main(String[] args){
        Game g1 = new Game(2);
        TextUI ui1 = new TextUI();
        Controller c1 = new Controller(g1, ui1);
        c1.play();
    }
}
