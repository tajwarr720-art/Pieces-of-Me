
import greenfoot.*;

public class MemoryPuzzlePiece extends Actor
{
    // MEMORY TYPES
    public static final int TV = 1;
    public static final int CAR_STICKERS = 2;
    public static final int BOOK = 3;
    public static final int PRAYER_MAT = 4;
    public static final int SOCCER_BALL = 5;

    // SIZE OF THE LARGE PUZZLE IMAGE (MemoryPuzzle.png)
    public static final int PUZZLE_WIDTH = 240;
    public static final int PUZZLE_HEIGHT = 150;

    // PIECE COLORS
    private Color gold = new Color(205, 165, 85);

    // COLOR OF THE SMALL MEMORY PIECES (warm cream, so they stand out on the green puzzle)
    // Change these three numbers (0 - 255) if you want a different color.
    private static final int PIECE_RED = 42;
    private static final int PIECE_GREEN = 150;
    private static final int PIECE_BLUE = 78;

    // WHERE THIS PIECE'S IMAGE STARTS INSIDE THE 240 x 150 PUZZLE
    // (top-left corner of the piece image, measured from the puzzle's top-left corner)
    private int slotLeft = 0;
    private int slotTop = 0;

    // CREATE A MEMORY PUZZLE PIECE
    public MemoryPuzzlePiece(int memoryType)
    {
        drawPiece(memoryType);
    }

    // WORLD X WHERE THIS PIECE FITS, when the large puzzle is centered at puzzleCenterX
    public int getSlotX(int puzzleCenterX)
    {
        int puzzleLeft = puzzleCenterX - PUZZLE_WIDTH / 2;
        return puzzleLeft + slotLeft + getImage().getWidth() / 2;
    }

    // WORLD Y WHERE THIS PIECE FITS, when the large puzzle is centered at puzzleCenterY
    public int getSlotY(int puzzleCenterY)
    {
        int puzzleTop = puzzleCenterY - PUZZLE_HEIGHT / 2;
        return puzzleTop + slotTop + getImage().getHeight() / 2;
    }

    // LOAD THE MATCHING PUZZLE SHAPE AND DRAW THE MEMORY INSIDE IT
    private void drawPiece(int memoryType)
    {
        String fileName = "";

        // The "box" is the safe area inside the piece (measured from the piece image's
        // top-left corner) where the illustration fits without touching the gold outline.
        int boxX = 0;
        int boxY = 0;
        int boxWidth = 0;
        int boxHeight = 0;

        if (memoryType == TV)
        {
            fileName = "PuzzlePieceTV.png";
            slotLeft = 0;   slotTop = 0;
            boxX = 5;       boxY = 7;       boxWidth = 50;  boxHeight = 42;
        }
        else if (memoryType == CAR_STICKERS)
        {
            fileName = "PuzzlePieceCarStickers.png";
            slotLeft = 0;   slotTop = 75;
            boxX = 4;       boxY = 27;      boxWidth = 38;  boxHeight = 29;
        }
        else if (memoryType == BOOK)
        {
            fileName = "PuzzlePieceBook.png";
            slotLeft = 60;  slotTop = 0;
            boxX = 40;      boxY = 3;       boxWidth = 17;  boxHeight = 17;
        }
        else if (memoryType == PRAYER_MAT)
        {
            fileName = "PuzzlePiecePrayerMat.png";
            slotLeft = 46;  slotTop = 16;
            boxX = 27;      boxY = 27;      boxWidth = 33;  boxHeight = 40;
        }
        else if (memoryType == SOCCER_BALL)
        {
            fileName = "PuzzlePieceSoccerBall.png";
            slotLeft = 44;  slotTop = 85;
            boxX = 23;      boxY = 27;      boxWidth = 34;  boxHeight = 34;
        }

        // LOAD THE ORIGINAL JIGSAW SHAPE
        GreenfootImage piece = new GreenfootImage(fileName);

        // GIVE THE PIECE ITS OWN COLOR SO IT STANDS OUT ON THE LARGE PUZZLE
        recolorPiece(piece);

        // CREATE THE MEMORY ILLUSTRATION
        GreenfootImage icon = new GreenfootImage(58, 58);

        if (memoryType == TV)
        {
            drawTV(icon);
        }
        else if (memoryType == CAR_STICKERS)
        {
            drawCarStickers(icon);
        }
        else if (memoryType == BOOK)
        {
            drawBook(icon);
        }
        else if (memoryType == PRAYER_MAT)
        {
            drawPrayerMat(icon);
        }
        else if (memoryType == SOCCER_BALL)
        {
            drawSoccerBall(icon);
        }

        // CUT AWAY THE EMPTY BORDER AROUND THE ILLUSTRATION
        icon = trimToContent(icon);

        // SHRINK/GROW IT TO FIT THE SAFE BOX (keeping its proportions)
        double scale = Math.min((double) boxWidth / icon.getWidth(),
                                (double) boxHeight / icon.getHeight());
        int iconWidth = Math.max(1, (int) Math.round(icon.getWidth() * scale));
        int iconHeight = Math.max(1, (int) Math.round(icon.getHeight() * scale));
        icon.scale(iconWidth, iconHeight);

        // CENTER IT INSIDE THE SAFE BOX
        int x = boxX + (boxWidth - iconWidth) / 2;
        int y = boxY + (boxHeight - iconHeight) / 2;

        piece.drawImage(icon, x, y);

        setImage(piece);
    }

    // CHANGE THE GREEN INSIDE OF THE PIECE TO THE NEW COLOR (the gold outline is kept)
    private void recolorPiece(GreenfootImage image)
    {
        for (int y = 0; y < image.getHeight(); y++)
        {
            for (int x = 0; x < image.getWidth(); x++)
            {
                Color c = image.getColorAt(x, y);

                if (c.getAlpha() == 0)
                {
                    continue;   // empty space around the piece
                }

                if (c.getRed() <= 110)
                {
                    // INSIDE OF THE PIECE: new color, keeping the original light/dark shading
                    double shade = (c.getRed() + c.getGreen() + c.getBlue()) / 3.0 / 62.0;
                    shade = Math.max(0.94, Math.min(1.05, shade));

                    image.setColorAt(x, y, new Color(
                        (int) Math.min(255, PIECE_RED * shade),
                        (int) Math.min(255, PIECE_GREEN * shade),
                        (int) Math.min(255, PIECE_BLUE * shade),
                        c.getAlpha()));
                }
                else
                {
                    // GOLD OUTLINE: slightly darker, so the piece edge is easy to see
                    image.setColorAt(x, y, new Color(
                        (int) (c.getRed() * 0.78),
                        (int) (c.getGreen() * 0.78),
                        (int) (c.getBlue() * 0.78),
                        c.getAlpha()));
                }
            }
        }
    }

    // REMOVE THE TRANSPARENT BORDER AROUND AN ILLUSTRATION
    private GreenfootImage trimToContent(GreenfootImage image)
    {
        int minX = image.getWidth();
        int minY = image.getHeight();
        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < image.getHeight(); y++)
        {
            for (int x = 0; x < image.getWidth(); x++)
            {
                if (image.getColorAt(x, y).getAlpha() > 0)
                {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                }
            }
        }

        // NOTHING DRAWN, SO KEEP THE IMAGE AS IT IS
        if (maxX < 0)
        {
            return image;
        }

        GreenfootImage trimmed = new GreenfootImage(maxX - minX + 1, maxY - minY + 1);
        trimmed.drawImage(image, -minX, -minY);
        return trimmed;
    }

    // TV FOOTBALL MATCH MEMORY
    private void drawTV(GreenfootImage image)
    {
        image.setColor(new Color(15, 20, 20));
        image.fillRect(14, 17, 36, 25);

        image.setColor(new Color(35, 105, 55));
        image.fillRect(17, 20, 30, 19);

        image.setColor(new Color(210, 225, 190));
        image.drawLine(32, 20, 32, 39);
        image.drawOval(27, 25, 10, 10);

        image.setColor(new Color(255, 220, 35));
        image.fillRect(21, 25, 5, 7);

        image.setColor(new Color(35, 75, 175));
        image.fillRect(21, 32, 5, 4);

        image.setColor(Color.WHITE);
        image.fillOval(37, 30, 5, 5);

        image.setColor(Color.BLACK);
        image.fillOval(38, 31, 2, 2);

        image.setColor(gold);
        image.fillRect(27, 43, 10, 2);
        image.fillRect(30, 45, 4, 2);
    }

    // CAR STICKERS MEMORY
    private void drawCarStickers(GreenfootImage image)
    {
        drawMiniCar(image, 14, 19, new Color(195, 45, 40));
        drawMiniCar(image, 33, 19, new Color(45, 95, 190));
        drawMiniCar(image, 14, 34, new Color(45, 145, 75));
        drawMiniCar(image, 33, 34, new Color(235, 190, 45));
    }

    // DRAW A SMALL CAR
    private void drawMiniCar(GreenfootImage image,
                             int x, int y, Color carColor)
    {
        image.setColor(carColor);
        image.fillRect(x, y + 4, 14, 5);
        image.fillRect(x + 3, y + 1, 8, 5);

        image.setColor(new Color(170, 210, 220));
        image.fillRect(x + 5, y + 2, 4, 3);

        image.setColor(Color.BLACK);
        image.fillOval(x + 2, y + 7, 4, 4);
        image.fillOval(x + 10, y + 7, 4, 4);
    }

    // GREEN BOOK MEMORY
    private void drawBook(GreenfootImage image)
    {
        image.setColor(new Color(20, 85, 40));
        image.fillRect(16, 18, 28, 27);

        image.setColor(new Color(245, 235, 205));
        image.fillRect(20, 20, 22, 22);

        image.setColor(new Color(40, 135, 65));
        image.fillRect(16, 17, 23, 24);

        image.setColor(new Color(15, 65, 30));
        image.fillRect(16, 17, 4, 24);

        image.setColor(gold);
        image.drawRect(22, 22, 13, 14);
        image.drawLine(25, 27, 32, 27);
        image.drawLine(25, 30, 32, 30);
    }

    // PRAYER MAT MEMORY
    private void drawPrayerMat(GreenfootImage image)
    {
        image.setColor(new Color(35, 115, 75));
        image.fillRect(17, 17, 24, 29);

        image.setColor(gold);
        image.drawRect(19, 19, 20, 25);

        image.drawLine(22, 29, 29, 21);
        image.drawLine(29, 21, 36, 29);

        image.drawLine(24, 29, 29, 24);
        image.drawLine(29, 24, 34, 29);

        image.drawLine(22, 35, 36, 35);
        image.drawLine(22, 39, 36, 39);
    }

    // SOCCER BALL MEMORY
    private void drawSoccerBall(GreenfootImage image)
    {
        image.setColor(Color.BLACK);
        image.fillOval(17, 17, 28, 28);

        image.setColor(Color.WHITE);
        image.fillOval(19, 19, 24, 24);

        image.setColor(Color.BLACK);
        image.fillPolygon(
            new int[] {31, 36, 35, 29, 27},
            new int[] {24, 27, 33, 33, 27},
            5
        );

        image.fillOval(21, 23, 5, 5);
        image.fillOval(37, 23, 5, 5);
        image.fillOval(22, 36, 5, 5);
        image.fillOval(36, 36, 5, 5);
    }
}