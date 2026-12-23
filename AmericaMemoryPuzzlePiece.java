
import greenfoot.*;

public class AmericaMemoryPuzzlePiece extends Actor
{
    public static final int TV = 1;
    public static final int COMPUTER = 2;
    public static final int COMIC_BOOK = 3;
    public static final int MOSQUE = 4;
    public static final int PCTI = 5;

    public static final int PUZZLE_WIDTH = 240;
    public static final int PUZZLE_HEIGHT = 150;

    private static final int PIECE_RED = 65;
    private static final int PIECE_GREEN = 125;
    private static final int PIECE_BLUE = 210;

    private int slotLeft;
    private int slotTop;

    public AmericaMemoryPuzzlePiece(int memoryType)
    {
        drawPiece(memoryType);
    }

    public int getSlotX(int puzzleCenterX)
    {
        int puzzleLeft = puzzleCenterX - PUZZLE_WIDTH / 2;

        return puzzleLeft + slotLeft +
               getImage().getWidth() / 2;
    }

    public int getSlotY(int puzzleCenterY)
    {
        int puzzleTop = puzzleCenterY - PUZZLE_HEIGHT / 2;

        return puzzleTop + slotTop +
               getImage().getHeight() / 2;
    }

    private void drawPiece(int memoryType)
    {
        String fileName = "";

        int boxX = 0;
        int boxY = 0;
        int boxWidth = 0;
        int boxHeight = 0;

        if (memoryType == TV)
        {
            fileName = "PuzzlePieceTV.png";
            slotLeft = 163;
            slotTop = 0;

            boxX = 5;
            boxY = 7;
            boxWidth = 50;
            boxHeight = 42;
        }
        else if (memoryType == COMPUTER)
        {
            fileName = "PuzzlePieceCarStickers.png";
            slotLeft = 165;
            slotTop = 75;

            boxX = 4;
            boxY = 27;
            boxWidth = 38;
            boxHeight = 29;
        }
        else if (memoryType == COMIC_BOOK)
        {
            fileName = "PuzzlePieceBook.png";
            slotLeft = 104;
            slotTop = 0;

            boxX = 12;
            boxY = 7;
            boxWidth = 52;
            boxHeight = 27;
        }
        else if (memoryType == MOSQUE)
        {
            fileName = "PuzzlePiecePrayerMat.png";
            slotLeft = 106;
            slotTop = 16;

            boxX = 27;
            boxY = 27;
            boxWidth = 33;
            boxHeight = 40;
        }
        else if (memoryType == PCTI)
        {
            fileName = "PuzzlePieceSoccerBall.png";
            slotLeft = 119;
            slotTop = 85;

            boxX = 23;
            boxY = 27;
            boxWidth = 34;
            boxHeight = 34;
        }

        GreenfootImage piece = new GreenfootImage(fileName);

        recolorPiece(piece);

        GreenfootImage icon = new GreenfootImage(58, 58);

        if (memoryType == TV)
            drawTVMemory(icon);
        else if (memoryType == COMPUTER)
            drawComputerMemory(icon);
        else if (memoryType == COMIC_BOOK)
            drawComicMemory(icon);
        else if (memoryType == MOSQUE)
            drawMosqueMemory(icon);
        else if (memoryType == PCTI)
            drawPCTIMemory(icon);

        icon = trimToContent(icon);

        double scale = Math.min(
            (double) boxWidth / icon.getWidth(),
            (double) boxHeight / icon.getHeight()
        );

        int iconWidth = Math.max(
            1, (int)Math.round(icon.getWidth() * scale)
        );

        int iconHeight = Math.max(
            1, (int)Math.round(icon.getHeight() * scale)
        );

        icon.scale(iconWidth, iconHeight);

        int x = boxX + (boxWidth - iconWidth) / 2;
        int y = boxY + (boxHeight - iconHeight) / 2;

        piece.drawImage(icon, x, y);

        setImage(piece);
    }

    private void recolorPiece(GreenfootImage image)
    {
        for (int y = 0; y < image.getHeight(); y++)
        {
            for (int x = 0; x < image.getWidth(); x++)
            {
                Color c = image.getColorAt(x, y);

                if (c.getAlpha() == 0)
                    continue;

                if (c.getRed() <= 110)
                {
                    double shade =
                        (c.getRed() + c.getGreen() + c.getBlue())
                        / 3.0 / 62.0;

                    shade = Math.max(0.94, Math.min(1.05, shade));

                    image.setColorAt(x, y, new Color(
                        (int)Math.min(255, PIECE_RED * shade),
                        (int)Math.min(255, PIECE_GREEN * shade),
                        (int)Math.min(255, PIECE_BLUE * shade),
                        c.getAlpha()
                    ));
                }
                else
                {
                    image.setColorAt(x, y, new Color(
                        (int)(c.getRed() * 0.78),
                        (int)(c.getGreen() * 0.78),
                        (int)(c.getBlue() * 0.78),
                        c.getAlpha()
                    ));
                }
            }
        }
    }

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
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        if (maxX < 0)
            return image;

        GreenfootImage trimmed = new GreenfootImage(
            maxX - minX + 1,
            maxY - minY + 1
        );

        trimmed.drawImage(image, -minX, -minY);

        return trimmed;
    }

    // AMERICA TV MEMORY
    private void drawTVMemory(GreenfootImage image)
    {
        image.setColor(new Color(25, 30, 38));
        image.fillRect(9, 12, 40, 29);

        image.setColor(new Color(45, 105, 175));
        image.fillRect(12, 15, 34, 23);

        image.setColor(new Color(35, 145, 85));
        image.fillRect(14, 29, 30, 7);

        image.setColor(Color.WHITE);
        image.drawLine(29, 15, 29, 37);

        // WORLD CUP TROPHY
        image.setColor(new Color(245, 195, 55));
        image.fillOval(23, 17, 12, 11);
        image.fillRect(27, 27, 4, 6);
        image.fillRect(24, 33, 10, 3);

        image.setColor(new Color(180, 135, 35));
        image.drawOval(23, 17, 12, 11);

        image.setColor(new Color(90, 90, 95));
        image.fillRect(25, 42, 8, 3);
        image.fillRect(28, 45, 3, 5);
    }

    // COMPUTER MEMORY
    private void drawComputerMemory(GreenfootImage image)
    {
        image.setColor(new Color(35, 38, 45));
        image.fillRect(8, 10, 42, 30);

        image.setColor(new Color(80, 165, 210));
        image.fillRect(12, 14, 34, 22);

        image.setColor(new Color(30, 85, 155));
        image.fillRect(12, 27, 34, 9);

        // PIXELATED GAME LANDSCAPE
        image.setColor(new Color(70, 180, 100));
        image.fillRect(14, 28, 9, 8);
        image.fillRect(23, 23, 8, 13);
        image.fillRect(31, 29, 12, 7);

        image.setColor(new Color(245, 220, 120));
        image.fillOval(35, 16, 6, 6);

        image.setColor(new Color(100, 100, 110));
        image.fillRect(25, 40, 9, 5);
        image.fillRect(19, 45, 21, 3);

        image.setColor(new Color(190, 195, 205));
        image.drawRect(8, 10, 41, 29);
    }

    // SPIDER-MAN COMIC MEMORY
    private void drawComicMemory(GreenfootImage image)
    {
        image.setColor(new Color(155, 25, 35));
        image.fillRect(13, 6, 33, 47);

        image.setColor(new Color(235, 225, 205));
        image.fillRect(17, 10, 25, 39);

        image.setColor(new Color(190, 35, 40));
        image.fillRect(18, 11, 23, 18);

        image.setColor(new Color(35, 65, 145));
        image.fillRect(18, 29, 23, 18);

        // SPIDER-MAN MASK
        image.setColor(new Color(190, 25, 35));
        image.fillOval(23, 13, 14, 17);

        image.setColor(Color.WHITE);
        image.fillOval(25, 19, 4, 5);
        image.fillOval(32, 19, 4, 5);

        image.setColor(Color.BLACK);
        image.drawLine(27, 19, 25, 23);
        image.drawLine(34, 19, 36, 23);

        // SMALL SPIDER EMBLEM
        image.setColor(Color.BLACK);
        image.fillOval(27, 34, 6, 6);
        image.drawLine(30, 34, 30, 29);
        image.drawLine(27, 36, 22, 33);
        image.drawLine(33, 36, 38, 33);
        image.drawLine(27, 38, 23, 42);
        image.drawLine(33, 38, 37, 42);
    }

    // MOSQUE / PRAYER MEMORY
    private void drawMosqueMemory(GreenfootImage image)
    {
        // RED PRAYER MAT
        image.setColor(new Color(125, 30, 40));
        image.fillRect(17, 15, 24, 34);

        image.setColor(new Color(225, 185, 100));
        image.drawRect(19, 17, 20, 30);
        image.drawRect(21, 19, 16, 26);

        // MIHRAB ARCH
        image.drawLine(22, 33, 22, 25);
        image.drawLine(22, 25, 29, 20);
        image.drawLine(29, 20, 36, 25);
        image.drawLine(36, 25, 36, 33);

        image.drawLine(23, 35, 35, 35);
        image.drawLine(23, 39, 35, 39);
        image.drawLine(23, 43, 35, 43);
    }

    // PCTI SCHOOL MEMORY
    private void drawPCTIMemory(GreenfootImage image)
    {
        image.setColor(new Color(165, 95, 70));
        image.fillRect(8, 19, 43, 26);

        image.setColor(new Color(28, 66, 140));
        image.fillRect(6, 16, 47, 6);

        image.setColor(Color.WHITE);
        image.fillRect(13, 25, 8, 9);
        image.fillRect(25, 25, 8, 9);
        image.fillRect(38, 25, 8, 9);

        image.setColor(new Color(95, 160, 205));
        image.fillRect(15, 27, 4, 5);
        image.fillRect(27, 27, 4, 5);
        image.fillRect(40, 27, 4, 5);

        image.setColor(new Color(45, 45, 50));
        image.fillRect(25, 35, 10, 10);

        image.setColor(new Color(240, 205, 90));
        image.fillRect(23, 46, 14, 3);
    }
}
