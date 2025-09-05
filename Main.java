import javax.swing.SwingUtilities;
import model.*;
import view.*;
import utils.*;
import validator.*;


public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ChessPieceForm form = new ChessPieceForm();
            form.setVisible(true);
        });
    }
}