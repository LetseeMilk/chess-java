package view;

import model.ChessPiece;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ChessBoardPanel extends JPanel {
    private int TILE_SIZE = 60;
    private int MARGIN = 20; // Marge pour les coordonnées
    private List<ChessPiece> pieces;
    private ImageIcon[] whitePieces;
    private ImageIcon[] blackPieces;

    private ChessPiece selectedPiece;

    public ChessBoardPanel(List<ChessPiece> pieces) {
        this.pieces = pieces;
        setPreferredSize(new Dimension(8 * TILE_SIZE + 2 * MARGIN,8 * TILE_SIZE + 2 * MARGIN));
        loadPieceImages();
    }

    public int getTileSize() {
        return TILE_SIZE;
    }
    
    public int getMargin() {
        return MARGIN;
    }

    public void loadPieceImages() {
        whitePieces = new ImageIcon[6];
        blackPieces = new ImageIcon[6];
        
        try {
            // Chargement des images blanches
            whitePieces[0] = loadImage("white_pawn.png");
            whitePieces[1] = loadImage("white_rook.png");
            whitePieces[2] = loadImage("white_knight.png");
            whitePieces[3] = loadImage("white_bishop.png");
            whitePieces[4] = loadImage("white_queen.png");
            whitePieces[5] = loadImage("white_king.png");
            
            // Chargement des images noires
            blackPieces[0] = loadImage("black_pawn.png");
            blackPieces[1] = loadImage("black_rook.png");
            blackPieces[2] = loadImage("black_knight.png");
            blackPieces[3] = loadImage("black_bishop.png");
            blackPieces[4] = loadImage("black_queen.png");
            blackPieces[5] = loadImage("black_king.png");
        } catch (IOException e) {
            e.printStackTrace();
            setupFallbackIcons();
        }
    }
        public ImageIcon loadImage(String filename) throws IOException {
     
            String customPath = System.getProperty("user.dir") + "/resources/pieces/" + filename;
            File file = new File(customPath);
            
            if (!file.exists()) {
                throw new IOException("Image non trouvée à l'emplacement:\n" + customPath + 
                                "\nVérifiez que le dossier 'pieces' est bien dans /resources/");
            }
            
            return new ImageIcon(ImageIO.read(file).getScaledInstance(TILE_SIZE, TILE_SIZE, Image.SCALE_SMOOTH));
        }

    public ImageIcon createIcon(String pieceName, Color color) {
        BufferedImage image = new BufferedImage(TILE_SIZE, TILE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
    
        // Fond transparent ou carré clair/foncé si tu veux
        g2.setColor(new Color(0, 0, 0, 0));
        g2.fillRect(0, 0, TILE_SIZE, TILE_SIZE);
    
        drawSymbolShape(g2, pieceName.toUpperCase(), color);
    
        g2.dispose();
        return new ImageIcon(image);
    }
    
    public void drawSymbolShape(Graphics2D g2, String pieceName, Color color) {
        g2.setColor(color);
        int margin = 10;
        int size = TILE_SIZE - 2 * margin;
    
        switch (pieceName) {
            case "PION":
                g2.fillRect(margin + 10, margin + 10, size - 20, size - 20);
                break;
            case "TOUR":
                g2.fillRect(margin, margin, size, size);
                g2.setColor(Color.BLACK);
                g2.drawRect(margin, margin, size, size);
                break;
            case "CAVALIER":
                g2.fillOval(margin, margin, size, size);
                break;
            case "FOU":
                Polygon diamond = new Polygon();
                diamond.addPoint(TILE_SIZE / 2, margin); // haut
                diamond.addPoint(TILE_SIZE - margin, TILE_SIZE / 2); // droite
                diamond.addPoint(TILE_SIZE / 2, TILE_SIZE - margin); // bas
                diamond.addPoint(margin, TILE_SIZE / 2); // gauche
                g2.fillPolygon(diamond);
                break;
            case "DAME":
                g2.fillRoundRect(margin, margin, size, size, 20, 20);
                break;
            case "ROI":
                Polygon triangle = new Polygon();
                triangle.addPoint(TILE_SIZE / 2, margin); // sommet
                triangle.addPoint(TILE_SIZE - margin, TILE_SIZE - margin); // bas droit
                triangle.addPoint(margin, TILE_SIZE - margin); // bas gauche
                g2.fillPolygon(triangle);
                break;
            default:
                g2.drawString("?", TILE_SIZE / 2 - 5, TILE_SIZE / 2 + 5);
        }
    }

    public void drawCoordinates(Graphics g) {
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 14));
    
        // Dessiner les lettres (a-h) en bas
        for (int col = 0; col < 8; col++) {
            String letter = String.valueOf((char)('a' + col));
            g.drawString(letter, 
                       col * TILE_SIZE + TILE_SIZE/2 - 5, 
                       8 * TILE_SIZE + 15);
        }
    
       // Chiffres (1-8) à DROITE - Position modifiée
        for (int row = 0; row < 8; row++) {
        String number = String.valueOf(8 - row);
        g.drawString(number, 8 * TILE_SIZE + 15,row * TILE_SIZE + TILE_SIZE/2 + 5); // position droite Même alignement vertical
        }
    }

    public void setSelectedPiece(ChessPiece piece) {
        this.selectedPiece = piece;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawCoordinates(g);
        
        // Dessiner le plateau
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if ((row + col) % 2 == 0) {
                    g.setColor(new Color(240, 217, 181)); // Clair
                } else {
                    g.setColor(new Color(181, 136, 99)); // Foncé
                }
                g.fillRect(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
        
        // Dessiner les pièces
        for (ChessPiece piece : pieces) {
            drawPiece(g, piece);
        }

        if (selectedPiece != null) {
            int x = (selectedPiece.getPosition().getY() - 'a') * TILE_SIZE;
            int y = (8 - selectedPiece.getPosition().getX()) * TILE_SIZE;
            g.setColor(Color.RED);
            g.drawRect(x, y, TILE_SIZE, TILE_SIZE);
            g.drawRect(x+1, y+1, TILE_SIZE-2, TILE_SIZE-2);
        }
    }

    private void drawPiece(Graphics g, ChessPiece piece) {
        int x = (piece.getPosition().getY() - 'a') * TILE_SIZE;
        int y = (8 - piece.getPosition().getX()) * TILE_SIZE;
        
        ImageIcon icon = piece.getColor().equals("Blanc")   
            ? getWhiteIcon(piece.getName()) 
            : getBlackIcon(piece.getName());
        
        icon.paintIcon(this, g, x, y);
    }

    private ImageIcon getWhiteIcon(String name) {
        switch(name.toUpperCase()) {
            case "PION": return whitePieces[0];
            case "TOUR": return whitePieces[1];
            case "CAVALIER": return whitePieces[2];
            case "FOU": return whitePieces[3];
            case "DAME": return whitePieces[4];
            case "ROI": return whitePieces[5];
            default: return whitePieces[0];
        }
    }

    private ImageIcon getBlackIcon(String name) {
        switch(name.toUpperCase()) {
            case "PION": return blackPieces[0];
            case "TOUR": return blackPieces[1];
            case "CAVALIER": return blackPieces[2];
            case "FOU": return blackPieces[3];
            case "DAME": return blackPieces[4];
            case "ROI": return blackPieces[5];
            default: return blackPieces[0];
        }
    }

    public void updatePieces(List<ChessPiece> newPieces) {
        this.pieces = newPieces;
        repaint();
    }
    private void setupFallbackIcons() {
        whitePieces = new ImageIcon[6];
        blackPieces = new ImageIcon[6];
        
        // Symboles comme solution de repli
        String[] whiteSymbols = {"♙", "♖", "♘", "♗", "♕", "♔"};
        String[] blackSymbols = {"♟", "♜", "♞", "♝", "♛", "♚"};
        
        for (int i = 0; i < 6; i++) {
            whitePieces[i] = createTextIcon(whiteSymbols[i], Color.WHITE);
            blackPieces[i] = createTextIcon(blackSymbols[i], Color.BLACK);
        }
    }
    
    private ImageIcon createTextIcon(String symbol, Color color) {
        BufferedImage img = new BufferedImage(TILE_SIZE, TILE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        
        // Fond transparent
        g2.setColor(new Color(0, 0, 0, 0));
        g2.fillRect(0, 0, TILE_SIZE, TILE_SIZE);
        
        // Dessin du symbole
        g2.setColor(color);
        g2.setFont(new Font("SansSerif", Font.PLAIN, TILE_SIZE-15));
        FontMetrics fm = g2.getFontMetrics();
        int x = (TILE_SIZE - fm.stringWidth(symbol)) / 2;
        int y = ((TILE_SIZE - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(symbol, x, y);
        
        g2.dispose();
        return new ImageIcon(img);
    }
    public void removeCapturedPiece(ChessPiece piece) {
        repaint(); 
    }
}