package validator;

public class InputValidator {
    public static String validateInput(String pieceName, String xCoordStr, String yCoordStr, String color) {
        if (pieceName == null || xCoordStr == null || yCoordStr == null || color == null) {
            return "Erreur: Tous les champs doivent être sélectionnés.";
        }
        return null; 
    }
}