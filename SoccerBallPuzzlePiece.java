
import greenfoot.*;

public class SoccerBallPuzzlePiece extends Actor
{
    public SoccerBallPuzzlePiece()
    {
        drawPuzzlePiece();
    }

    // DRAW A SMALL SOCCER-BALL JIGSAW PIECE
    private void drawPuzzlePiece()
    {
        GreenfootImage image = new GreenfootImage(76, 76);

        Color gold = new Color(205, 160, 75);
        Color green = new Color(43, 88, 54);
        Color cream = new Color(245, 230, 190);
        Color black = new Color(45, 38, 30);

        // OUTER JIGSAW SHAPE
        int[] x = {
            10, 28, 28, 32, 36, 40, 44, 44,
            62, 62, 68, 68, 62, 62, 44, 44,
            40, 36, 32, 28, 28, 10, 10, 4,
            4, 10
        };

        int[] y = {
            12, 12, 6, 2, 2, 6, 12, 12,
            12, 28, 28, 40, 40, 62, 62, 50,
            50, 54, 50, 50, 62, 62, 44, 44,
            28, 28
        };

        image.setColor(gold);
        image.fillPolygon(x, y, x.length);

        // GREEN CENTER
        image.setColor(green);
        image.fillRect(15, 17, 43, 39);

        // SOCCER BALL
        image.setColor(cream);
        image.fillOval(25, 24, 24, 24);

        image.setColor(black);

        image.fillPolygon(
            new int[] {37, 42, 40, 34, 32},
            new int[] {29, 33, 39, 39, 33},
            5
        );

        image.fillOval(27, 29, 5, 5);
        image.fillOval(43, 29, 5, 5);
        image.fillOval(28, 40, 5, 5);
        image.fillOval(42, 40, 5, 5);

        // INNER GOLD BORDER
        image.setColor(new Color(255, 220, 145));
        image.drawRect(15, 17, 43, 39);

        setImage(image);
    }
}
