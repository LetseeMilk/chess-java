import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import model.*;
import utils.SaveLoadManager;
import view.ChessBoardPanel;

public class ChessPieceForm extends JFrame {
    private JComboBox<String> pieceNameCombo;
    private JComboBox<Integer> xCoordCombo;
    private JComboBox<Character> yCoordCombo;
    private JComboBox<String> colorCombo;
    private JTextArea resultArea;
    private JTextArea historyArea;
    private ChessBoardPanel chessBoardPanel;
    private JButton removeButton;
    private ChessPiece selectedPiece = null;
    private JButton moveButton;
    private JTextArea capturedPiecesArea = new JTextArea(5, 20);


    private List<ChessPiece> placedPieces = new ArrayList<>();
    private Set<String> usedPositions = new HashSet<>();
    
    private static final int MAX_PIECES = 32;
    private int[] pieceCounts = new int[12];
    private final int[] MAX_COUNTS = {16, 4, 4, 4, 2, 2};



    private JPanel controlPanel;

    public ChessPieceForm() {
        setTitle("Formulaire Pièce d'Échecs");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

          File savesDir = new File("saves");
            if (!savesDir.exists()) {
                savesDir.mkdir();
            }

       
        chessBoardPanel = new ChessBoardPanel(placedPieces);
        add(chessBoardPanel, BorderLayout.WEST);

   
        controlPanel = new JPanel(new BorderLayout(10, 10));
        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 5, 5));

        JPanel inputPanel = createInputPanel();

        JButton validateButton = new JButton("Valider");
        validateButton.addActionListener(new ValidateButtonListener());
        buttonPanel.add(validateButton);
       
        resultArea = new JTextArea(3, 40);
        resultArea.setEditable(false);

        historyArea = new JTextArea();
        historyArea.setEditable(false);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        topPanel.add(new JScrollPane(resultArea), BorderLayout.SOUTH);
    
        controlPanel.add(topPanel, BorderLayout.NORTH);
        controlPanel.add(new JScrollPane(historyArea), BorderLayout.CENTER);


        add(controlPanel, BorderLayout.CENTER);

        setMinimumSize(new Dimension(900, 600));

       
        JPanel saveLoadPanel = new JPanel(new FlowLayout());

        JButton saveButton = new JButton("Sauvegarder");
        saveButton.addActionListener(new SaveButtonListener());
        buttonPanel.add(saveButton);
    

        JButton loadButton = new JButton("Charger");
        loadButton.addActionListener(new LoadButtonListener());
        buttonPanel.add(loadButton);

       
        controlPanel.add(saveLoadPanel, BorderLayout.SOUTH);

        chessBoardPanel.addMouseListener(new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {
                int col = e.getX() / chessBoardPanel.getTileSize();
                int row = e.getY() / chessBoardPanel.getTileSize();
                
                if (col >= 0 && col < 8 && row >= 0 && row < 8) {
                    char y = (char) ('a' + col);
                    int x = 8 - row;
                    
                    for (ChessPiece piece : placedPieces) {
                        if (piece.getPosition().getX() == x && piece.getPosition().getY() == y) {
                            selectedPiece = piece;
                            chessBoardPanel.setSelectedPiece(piece);
                            resultArea.setText("Pièce sélectionnée: " + piece);
                            return;
                        }
                    }
                    selectedPiece = null;
                    chessBoardPanel.setSelectedPiece(null);
                    resultArea.setText("Aucune pièce sélectionnée");
                }
            }
        });

        JButton substituteButton = new JButton("Substituer");
        substituteButton.addActionListener(new SubstituteButtonListener());
        buttonPanel.add(substituteButton);

        
        capturedPiecesArea.setEditable(false);
        JPanel capturedPanel = new JPanel(new BorderLayout());
        capturedPanel.setBorder(BorderFactory.createTitledBorder("Pièces capturées"));
        capturedPanel.add(new JScrollPane(capturedPiecesArea), BorderLayout.CENTER);

        controlPanel.add(capturedPanel, BorderLayout.SOUTH);
        }
        
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));

       
        panel.add(new JLabel("Nom de la pièce:"));
        String[] pieces = {"Pion", "Tour", "Cavalier", "Fou", "Dame", "Roi"};
        pieceNameCombo = new JComboBox<>(pieces);
        panel.add(pieceNameCombo);

        // Coordonnée X (1-8)
        panel.add(new JLabel("Coordonnée X:"));
        Integer[] xCoords = {1, 2, 3, 4, 5, 6, 7, 8};
        xCoordCombo = new JComboBox<>(xCoords);
        panel.add(xCoordCombo);

        // Coordonnée Y (a-h)
        panel.add(new JLabel("Coordonnée Y:"));
        Character[] yCoords = {'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'};
        yCoordCombo = new JComboBox<>(yCoords);
        panel.add(yCoordCombo);

        // Couleur
        panel.add(new JLabel("Couleur:"));
        String[] colors = {"Blanc", "Noir"};
        colorCombo = new JComboBox<>(colors);
        panel.add(colorCombo);

        return panel;
    }

    private class ValidateButtonListener implements ActionListener {
        
        public void actionPerformed(ActionEvent e) {
            String pieceName = (String) pieceNameCombo.getSelectedItem();
            Integer xCoord = (Integer) xCoordCombo.getSelectedItem();
            Character yCoord = (Character) yCoordCombo.getSelectedItem();
            String color = (String) colorCombo.getSelectedItem();

            String positionStr = yCoord + xCoord.toString();

            if (usedPositions.contains(positionStr)) {
                resultArea.setText("Erreur: Cette position est déjà occupée!");
                return;
            }

            int pieceIndex = getPieceIndex(pieceName);
            if (pieceCounts[pieceIndex] >= MAX_COUNTS[pieceIndex]) {
                resultArea.setText("Erreur: Vous avez déjà placé le maximum de " + pieceName + "s (" + MAX_COUNTS[pieceIndex] + ")");
                return;
            }

            Position position = new Position(xCoord, yCoord);
            ChessPiece piece = new ChessPiece(pieceName, position, color);
            placedPieces.add(piece);
            usedPositions.add(positionStr);
            pieceCounts[pieceIndex]++;

            resultArea.setText("Dernière pièce placée:\n" + piece.toString());
            updateHistory();
            updateAvailableOptions();
            chessBoardPanel.updatePieces(placedPieces);
        }

        private int getPieceIndex(String pieceName) {
            switch(pieceName) {
                case "Pion": return 0;
                case "Tour": return 1;
                case "Cavalier": return 2;
                case "Fou": return 3;
                case "Dame": return 4;
                case "Roi": return 5;
                default: return -1;
            }
        }
    }

    private class SaveButtonListener implements ActionListener {
    public void actionPerformed(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser("saves");
        fileChooser.setDialogTitle("Enregistrer la partie");
        
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers texte (*.txt)", "txt"));
        
        if (fileChooser.showSaveDialog(ChessPieceForm.this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String filePath = file.getAbsolutePath();

            if (!filePath.toLowerCase().endsWith(".txt")) {
                filePath += ".txt";
            }
            
            SaveLoadManager.saveGame(placedPieces, filePath);
            JOptionPane.showMessageDialog(ChessPieceForm.this, "Partie sauvegardée avec succès !");
        }
    }
}
    

 private class LoadButtonListener implements ActionListener {
    public void actionPerformed(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser("saves");
        fileChooser.setDialogTitle("Charger une partie");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers texte (*.txt)", "txt"));
        
        if (fileChooser.showOpenDialog(ChessPieceForm.this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            List<ChessPiece> loadedPieces = SaveLoadManager.loadGame(file.getAbsolutePath());
            
            if (loadedPieces != null) {
                placedPieces = loadedPieces;
                pieceCounts = new int[12];
                usedPositions.clear();
                
                for (ChessPiece piece : placedPieces) {
                    String positionStr = piece.getPosition().getY() + String.valueOf(piece.getPosition().getX());
                    usedPositions.add(positionStr);
                    pieceCounts[getPieceIndex(piece.getName())]++;
                }
                
                chessBoardPanel.updatePieces(placedPieces);
                updateHistory();
                updateAvailableOptions();
                JOptionPane.showMessageDialog(ChessPieceForm.this, "Partie chargée avec succès !");
            }
        }
    }
}


    private void updateHistory() {
        StringBuilder sb = new StringBuilder();
        sb.append("Pièces placées (").append(placedPieces.size()).append("/").append(MAX_PIECES).append("):\n");
        for (ChessPiece piece : placedPieces) {
            sb.append("- ").append(piece.toString()).append("\n");
        }
        historyArea.setText(sb.toString());
    }

    private void updateAvailableOptions() {
        DefaultComboBoxModel<Integer> xModel = new DefaultComboBoxModel<>();
        DefaultComboBoxModel<Character> yModel = new DefaultComboBoxModel<>();

        Set<Integer> addedX = new HashSet<>();
        Set<Character> addedY = new HashSet<>();

        for (int i = 1; i <= 8; i++) {
            for (char c = 'a'; c <= 'h'; c++) {
                String pos = c + String.valueOf(i);
                if (!usedPositions.contains(pos)) {
                    if (!addedX.contains(i)) {
                        xModel.addElement(i);
                        addedX.add(i);
                    }
                    if (!addedY.contains(c)) {
                        yModel.addElement(c);
                        addedY.add(c);
                    }
                }
            }
        }

        xCoordCombo.setModel(xModel);
        yCoordCombo.setModel(yModel);

        DefaultComboBoxModel<String> pieceModel = new DefaultComboBoxModel<>();
        String[] pieces = {"Pion", "Tour", "Cavalier", "Fou", "Dame", "Roi"};

        for (int i = 0; i < pieces.length; i++) {
            if (pieceCounts[i] < MAX_COUNTS[i]) {
                pieceModel.addElement(pieces[i]);
            }
        }

        pieceNameCombo.setModel(pieceModel);
    }

    public int getPieceIndex(String pieceName) {
        if (pieceName == null) return -1;
        
        switch(pieceName.toLowerCase()) {
            case "pion": return 0;
            case "tour": return 1;
            case "cavalier": return 2;
            case "fou": return 3;
            case "dame": return 4;
            case "roi": return 5;
            default: 
                System.err.println("Type de pièce inconnu: " + pieceName);
                return -1;
        }
    }

    private class SubstituteButtonListener implements ActionListener {
        
        public void actionPerformed(ActionEvent e) {
            if (selectedPiece == null) {
                resultArea.setText("Erreur: Aucune pièce sélectionnée!");
                return;
            }
    
            if (!selectedPiece.getName().equalsIgnoreCase("DAME")) {
                resultArea.setText("Erreur: Seule la reine peut être substituée pour le moment!");
                return;
            }
    
            String newPosStr = JOptionPane.showInputDialog(
                "Entrez la nouvelle position pour la reine (ex: a1):");
            
            if (newPosStr == null || newPosStr.isEmpty()) return;
            
            
            if (newPosStr.length() < 2) {
                resultArea.setText("Erreur: Format de position invalide!");
                return;
            }
            
            char newY = newPosStr.charAt(0);
            int newX;
            try {
                newX = Integer.parseInt(newPosStr.substring(1));
            } catch (NumberFormatException ex) {
                resultArea.setText("Erreur: Coordonnée X invalide!");
                return;
            }
            
            if (newX < 1 || newX > 8 || newY < 'a' || newY > 'h') {
                resultArea.setText("Erreur: Position en dehors de l'échiquier!");
                return;
            }
            
            Position currentPos = selectedPiece.getPosition();
            int deltaX = newX - currentPos.getX();
            int deltaY = newY - currentPos.getY();
            int absDeltaX = Math.abs(deltaX);
            int absDeltaY = Math.abs(deltaY);
          
            if ((absDeltaX == 2 && absDeltaY == 1) || (absDeltaX == 1 && absDeltaY == 2)) {
                resultArea.setText("Erreur: La reine ne peut pas se déplacer comme un cavalier!");
                return;
            }
            

            if (!(absDeltaX == absDeltaY || absDeltaX == 0 || absDeltaY == 0)) {
                resultArea.setText("Erreur: Mouvement invalide pour la reine!");
                return;
            }
            
            
            int stepX = Integer.signum(deltaX);
            int stepY = Integer.signum(deltaY);
            int steps = Math.max(absDeltaX, absDeltaY);
            ChessPiece capturedPiece = null;
            
            for (int i = 1; i <= steps; i++) {
                int checkX = currentPos.getX() + i * stepX;
                char checkY = (char)(currentPos.getY() + i * stepY);
                String checkPos = String.valueOf(checkY) + checkX;
                
                for (ChessPiece piece : placedPieces) {
                    if (piece.getPosition().toString().equals(checkPos)) {
                        if (i == steps) {
                            if (piece.getColor().equals(selectedPiece.getColor())) {
                                resultArea.setText("Erreur: Case finale occupée par une pièce alliée!");
                                return;
                            } else {
                                capturedPiece = piece;
                            }
                        } else if (!piece.getColor().equals(selectedPiece.getColor())) {
                            resultArea.setText("Erreur: Pièce ennemie bloque le chemin!");
                            return;
                        }
                    }
                }
            }
        
            if (capturedPiece != null) {
                placedPieces.remove(capturedPiece);
                usedPositions.remove(capturedPiece.getPosition().toString());
                pieceCounts[getPieceIndex(capturedPiece.getName())]--;
           
                capturedPiecesArea.append(capturedPiece + "\n");
                capturedPiecesArea.setCaretPosition(capturedPiecesArea.getDocument().getLength());
            

                chessBoardPanel.removeCapturedPiece(capturedPiece);
            }
            
            usedPositions.remove(currentPos.toString());
            selectedPiece.getPosition().setX(newX);
            selectedPiece.getPosition().setY(newY);
            usedPositions.add(newPosStr);
            
            chessBoardPanel.updatePieces(placedPieces);
            updateHistory();
            resultArea.setText("Reine déplacée à " + newPosStr +(capturedPiece != null ? " (capture effectuée)" : ""));
        }
    }
}
