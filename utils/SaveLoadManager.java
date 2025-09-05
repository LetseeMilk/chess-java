package utils;

import model.ChessPiece;
import model.Position;
import java.io.*;
import java.util.List;
import java.util.ArrayList;

public class SaveLoadManager {

    public static void saveGame(List<ChessPiece> pieces, String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (ChessPiece piece : pieces) {
                writer.println(piece.getName() + "," + 
                               piece.getPosition().getX() + "," + piece.getPosition().getY() + "," + piece.getColor());
            }
            System.out.println("Jeu sauvegarde avec succes dans " + filePath);
        } catch (IOException e) {
            e.printStackTrace();    
            System.out.println("Erreur lors de la sauvegarde.");
        }
    }

    public static List<ChessPiece> loadGame(String filePath) {
        List<ChessPiece> pieces = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    try {
                        String name = parts[0].trim();
                        int x = Integer.parseInt(parts[1].trim());
                        char y = parts[2].trim().charAt(0);
                        String color = parts[3].trim();
                        
                        // Validation supplementaire
                        if (x >= 1 && x <= 8 && y >= 'a' && y <= 'h' && 
                            (color.equals("Blanc") || color.equals("Noir"))) {
                            Position position = new Position(x, y);
                            pieces.add(new ChessPiece(name, position, color));
                        }
                    } catch (Exception e) {
                        System.err.println("Ligne ignorée (format invalide): " + line);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return pieces;
    }
}