
import greenfoot.*;

public class MyWorld extends World
{
    public MyWorld()
    {
        // RESTORE ORIGINAL WORLD SIZE
        super(480, 360, 1);

        // SAFETY NET: MAKE SURE THE SOUNDTRACK IS PLAYING (never restarts it)
        BackgroundMusic.start();

        // RESET PROGRESS ONLY WHEN STARTING A NEW GAME
        if (GameProgress.returningFromBackyard)
        {
            GameProgress.returningFromBackyard = false;
        }
        else
        {
            GameProgress.resetProgress();
            GameProgress.gameStarted = true;
        }

        drawRoom();

        // CAR STICKER MEMORY - ONLY ADD IF NOT COLLECTED
        if (!GameProgress.carStickersMemoryCollected)
        {
            addObject(new CarStickers(), 240, 78);
        }

        // TV FOOTBALL MEMORY - ONLY ADD IF NOT COLLECTED
        if (!GameProgress.tvMemoryCollected)
        {
            addObject(new TVMemory(), 236, 27);
        }

        // GREEN BOOK MEMORY - ONLY ADD IF NOT COLLECTED
        if (!GameProgress.bookMemoryCollected)
        {
            addObject(new BookMemory(), 410, 176);
        }

        // MEMORY COUNTER
        addObject(new MemoryCounter(), 75, 20);

        // PLAYER
        addObject(new Player(), 240, 280);

        // DIALOGUE BOX
        addObject(new DialogueBox(), 240, 320);

        // BANGLADESH PUZZLE TRANSITION CONTROLLER
        addObject(new PuzzleTransition(), 240, 180);

        // OBJECT DISPLAY ORDER
        setPaintOrder(
            DialogueBox.class,
            MemoryCounter.class,
            MemoryPuzzlePiece.class,
            MemoryPuzzle.class,
            Player.class,
            PuzzleTransition.class
        );
    }

    // =====================================
    // DRAW ROOM
    // =====================================

    private void drawRoom()
    {
        GreenfootImage bg = new GreenfootImage(480, 360);

        // WOODEN FLOOR
        bg.setColor(new Color(157, 111, 67));
        bg.fill();

        // HORIZONTAL WOODEN PLANKS
        for (int y = 55; y < 360; y += 24)
        {
            if ((y / 24) % 2 == 0)
            {
                bg.setColor(new Color(165, 119, 74));
            }
            else
            {
                bg.setColor(new Color(151, 105, 63));
            }

            bg.fillRect(0, y, 480, 24);

            // PLANK SEPARATION
            bg.setColor(new Color(112, 75, 45));
            bg.drawLine(0, y, 480, y);

            // WOOD GRAIN
            bg.setColor(new Color(180, 137, 91));

            for (int x = 25; x < 480; x += 110)
            {
                bg.drawLine(x, y + 7, x + 35, y + 7);
                bg.drawLine(x + 12, y + 15, x + 48, y + 15);
            }
        }

        // VERTICAL PLANK DIVISIONS
        bg.setColor(new Color(125, 83, 49));

        for (int y = 55; y < 360; y += 48)
        {
            for (int x = 0; x < 480; x += 96)
            {
                bg.drawLine(x, y, x, y + 24);
            }
        }

        // NATURAL WOOD KNOTS
        bg.setColor(new Color(125, 82, 48));
        bg.fillOval(65, 91, 7, 3);
        bg.fillOval(280, 139, 8, 3);
        bg.fillOval(155, 283, 7, 3);
        bg.fillOval(390, 331, 8, 3);

        // =====================================
        // UPPER WALL - TRADITIONAL STRAW WALL
        // =====================================

        bg.setColor(new Color(116, 76, 48));
        bg.fillRect(0, 0, 480, 50);

        bg.setColor(new Color(190, 151, 105));
        bg.fillRect(8, 8, 464, 40);

        // STRAW LAYER
        bg.setColor(new Color(169, 132, 72));
        bg.fillRect(8, 8, 464, 7);

        // STRAW TEXTURE
        bg.setColor(new Color(207, 174, 105));

        for (int x = 12; x < 470; x += 20)
        {
            bg.drawLine(x, 8, x + 7, 15);
        }

        // EXTRA NATURAL STRAW DETAILS
        bg.setColor(new Color(180, 143, 91));

        for (int x = 15; x < 470; x += 32)
        {
            bg.drawLine(x, 19, x + 10, 23);
            bg.drawLine(x + 8, 30, x + 20, 34);
        }

        bg.setColor(new Color(215, 183, 125));

        for (int x = 20; x < 470; x += 40)
        {
            bg.drawLine(x, 25, x + 8, 28);
            bg.drawLine(x + 15, 37, x + 25, 40);
        }

        // =====================================
        // SIDE WALLS
        // =====================================

        bg.setColor(new Color(116, 76, 48));
        bg.fillRect(0, 50, 16, 310);
        bg.fillRect(464, 50, 16, 310);

        bg.setColor(new Color(190, 151, 105));
        bg.fillRect(5, 55, 8, 295);
        bg.fillRect(467, 55, 8, 295);

        // =====================================
        // BOTTOM WALL WITH STAIRCASE EXIT
        // =====================================

        bg.setColor(new Color(116, 76, 48));
        bg.fillRect(0, 345, 190, 15);
        bg.fillRect(290, 345, 190, 15);

        // BLACK STAIRCASE EXIT
        bg.setColor(Color.BLACK);
        bg.fillRect(190, 330, 100, 30);

        bg.setColor(new Color(65, 65, 65));
        bg.fillRect(198, 335, 84, 4);
        bg.fillRect(206, 344, 68, 4);
        bg.fillRect(214, 353, 52, 4);

        // =====================================
        // FURNITURE SHADOWS
        // =====================================

        bg.setColor(new Color(65, 42, 28, 65));
        bg.fillOval(95, 96, 290, 20);

        bg.setColor(new Color(65, 42, 28, 65));
        bg.fillOval(28, 260, 105, 25);

        bg.setColor(new Color(65, 42, 28, 65));
        bg.fillOval(335, 195, 110, 24);

        bg.setColor(new Color(65, 42, 28, 65));
        bg.fillOval(360, 250, 65, 20);

        // =====================================
        // LARGE LIGHT-BROWN WOODEN CABINET
        // =====================================

        bg.setColor(new Color(100, 65, 39));
        bg.fillRect(90, 45, 300, 60);

        bg.setColor(new Color(177, 127, 76));
        bg.fillRect(94, 47, 292, 54);

        bg.setColor(new Color(205, 157, 101));
        bg.fillRect(94, 47, 292, 5);

        // CABINET DOORS
        bg.setColor(new Color(143, 96, 54));
        bg.fillRect(100, 55, 90, 39);
        bg.fillRect(195, 55, 90, 39);
        bg.fillRect(290, 55, 90, 39);

        // DOOR OUTLINES
        bg.setColor(new Color(91, 59, 36));
        bg.drawRect(100, 55, 90, 39);
        bg.drawRect(195, 55, 90, 39);
        bg.drawRect(290, 55, 90, 39);

        // CABINET HANDLES
        bg.setColor(new Color(220, 183, 115));
        bg.fillRect(142, 72, 5, 5);
        bg.fillRect(237, 72, 5, 5);
        bg.fillRect(332, 72, 5, 5);

        // =====================================
        // OLD SQUARE GRAY TELEVISION
        // =====================================

        bg.setColor(new Color(91, 62, 40));
        bg.fillRect(188, 43, 104, 5);

        bg.setColor(new Color(100, 101, 96));
        bg.fillRect(199, 10, 82, 36);

        bg.setColor(new Color(151, 151, 142));
        bg.fillRect(202, 12, 76, 31);

        bg.setColor(new Color(55, 57, 56));
        bg.fillRect(207, 15, 58, 25);

        bg.setColor(new Color(35, 49, 52));
        bg.fillRect(211, 18, 50, 19);

        bg.setColor(new Color(85, 101, 98));
        bg.fillRect(215, 20, 13, 3);

        bg.setColor(new Color(115, 115, 107));
        bg.fillRect(267, 15, 10, 25);

        bg.setColor(new Color(55, 55, 52));
        bg.fillRect(270, 19, 4, 4);
        bg.fillRect(270, 27, 4, 4);

        bg.setColor(new Color(190, 65, 48));
        bg.fillRect(270, 35, 3, 2);

        // =====================================
        // WOODEN BED FRAME - LEFT SIDE
        // =====================================

        bg.setColor(new Color(91, 59, 36));
        bg.fillRect(25, 145, 105, 135);

        bg.setColor(new Color(145, 96, 54));
        bg.fillRect(30, 150, 95, 125);

        // MATTRESS
        bg.setColor(new Color(205, 190, 160));
        bg.fillRect(35, 155, 85, 115);

        // PILLOW
        bg.setColor(new Color(235, 225, 205));
        bg.fillRect(45, 160, 65, 20);

        bg.setColor(new Color(180, 165, 140));
        bg.drawRect(35, 155, 85, 115);

        // BED LEGS
        bg.setColor(new Color(91, 59, 36));
        bg.fillRect(25, 145, 8, 8);
        bg.fillRect(122, 145, 8, 8);
        bg.fillRect(25, 272, 8, 8);
        bg.fillRect(122, 272, 8, 8);

        // =====================================
        // WOODEN TABLE - RIGHT SIDE
        // =====================================

        bg.setColor(new Color(91, 59, 36));
        bg.fillRect(340, 145, 8, 65);
        bg.fillRect(432, 145, 8, 65);

        bg.setColor(new Color(112, 73, 43));
        bg.fillRect(335, 140, 110, 70);

        bg.setColor(new Color(166, 112, 66));
        bg.fillRect(340, 145, 100, 60);

        bg.setColor(new Color(135, 87, 49));
        bg.drawLine(345, 165, 435, 165);
        bg.drawLine(345, 185, 435, 185);

        // =====================================
        // TABLE LAMP - WARM GOLDEN LIGHT
        // =====================================

        bg.setColor(new Color(255, 210, 110, 25));
        bg.fillOval(345, 132, 72, 65);

        bg.setColor(new Color(255, 210, 110, 40));
        bg.fillOval(355, 140, 52, 48);

        bg.setColor(new Color(255, 225, 150, 45));
        bg.fillOval(363, 146, 36, 34);

        bg.setColor(new Color(90, 75, 55));
        bg.fillOval(370, 158, 22, 22);

        bg.setColor(new Color(218, 180, 105));
        bg.fillOval(372, 153, 18, 16);

        bg.setColor(new Color(245, 218, 150));
        bg.fillOval(376, 156, 8, 7);

        // =====================================
        // WOODEN CHAIR - FACING THE TABLE
        // =====================================

        bg.setColor(new Color(105, 55, 35));
        bg.fillRect(365, 250, 55, 12);

        bg.setColor(new Color(155, 83, 48));
        bg.fillRect(371, 253, 43, 6);

        bg.setColor(new Color(126, 67, 40));
        bg.fillRect(365, 220, 55, 30);

        bg.setColor(new Color(177, 105, 65));
        bg.fillRect(371, 225, 43, 5);

        bg.setColor(new Color(83, 45, 30));
        bg.fillRect(368, 220, 7, 15);
        bg.fillRect(410, 220, 7, 15);
        bg.fillRect(368, 250, 7, 12);
        bg.fillRect(410, 250, 7, 12);

        // =====================================
        // VERTICAL GREEN PRAYER MAT
        // =====================================

        drawPrayerMat(bg);

        setBackground(bg);
    }

    // =====================================
    // CAR STICKERS ON THE WOODEN CHEST
    // =====================================

    private void drawCarStickers(GreenfootImage bg)
    {
        // STICKER 1 - RED SPORTS CAR
        bg.setColor(Color.WHITE);
        bg.fillRect(106, 60, 28, 15);

        bg.setColor(new Color(190, 45, 40));
        bg.fillRect(110, 66, 20, 5);
        bg.fillRect(114, 63, 11, 4);

        bg.setColor(Color.BLACK);
        bg.fillOval(112, 69, 5, 5);
        bg.fillOval(124, 69, 5, 5);

        // STICKER 2 - BLUE RACING CAR
        bg.setColor(new Color(235, 225, 190));
        bg.fillRect(155, 78, 27, 12);

        bg.setColor(new Color(40, 90, 175));
        bg.fillRect(158, 83, 21, 4);
        bg.fillRect(163, 80, 11, 4);

        bg.setColor(Color.BLACK);
        bg.fillOval(160, 85, 5, 5);
        bg.fillOval(173, 85, 5, 5);

        // STICKER 3 - GREEN CAR
        bg.setColor(Color.WHITE);
        bg.fillRect(205, 77, 27, 13);

        bg.setColor(new Color(45, 135, 75));
        bg.fillRect(208, 82, 21, 4);
        bg.fillRect(212, 79, 11, 4);

        bg.setColor(Color.BLACK);
        bg.fillOval(210, 84, 5, 5);
        bg.fillOval(222, 84, 5, 5);

        // STICKER 4 - YELLOW RACING DECAL
        bg.setColor(new Color(245, 205, 65));
        bg.fillRect(295, 60, 27, 15);

        bg.setColor(new Color(175, 45, 40));
        bg.fillRect(299, 65, 19, 5);
        bg.fillRect(303, 62, 10, 4);

        bg.setColor(Color.BLACK);
        bg.fillOval(301, 68, 5, 5);
        bg.fillOval(313, 68, 5, 5);

        // STICKER 5 - ORANGE SPORTS CAR
        bg.setColor(Color.WHITE);
        bg.fillRect(342, 78, 27, 12);

        bg.setColor(new Color(225, 115, 35));
        bg.fillRect(345, 83, 21, 4);
        bg.fillRect(349, 80, 11, 4);

        bg.setColor(Color.BLACK);
        bg.fillOval(347, 85, 5, 5);
        bg.fillOval(360, 85, 5, 5);
    }

    // =====================================
    // VERTICAL GREEN PRAYER MAT
    // =====================================

    private void drawPrayerMat(GreenfootImage bg)
    {
        int x = 199;
        int y = 155;
        int width = 82;
        int height = 135;

        // DARK GREEN MAT BASE
        bg.setColor(new Color(25, 75, 45));
        bg.fillRect(x, y, width, height);

        // OUTER GOLD BORDER
        bg.setColor(new Color(210, 170, 85));
        bg.drawRect(x, y, width, height);
        bg.drawRect(x + 2, y + 2, width - 4, height - 4);

        // DEEP RED INNER BORDER
        bg.setColor(new Color(145, 40, 45));
        bg.drawRect(x + 5, y + 5, width - 10, height - 10);
        bg.drawRect(x + 7, y + 7, width - 14, height - 14);

        // INNER GREEN SURFACE
        bg.setColor(new Color(35, 100, 60));
        bg.fillRect(x + 11, y + 11, width - 22, height - 22);

        // GOLD MIHRAB ARCH
        bg.setColor(new Color(225, 185, 100));

        bg.drawLine(x + 15, y + 75, x + 15, y + 45);
        bg.drawLine(x + 15, y + 45, x + 25, y + 28);
        bg.drawLine(x + 25, y + 28, x + 41, y + 15);

        bg.drawLine(x + 41, y + 15, x + 57, y + 28);
        bg.drawLine(x + 57, y + 28, x + 67, y + 45);
        bg.drawLine(x + 67, y + 45, x + 67, y + 75);

        bg.drawLine(x + 15, y + 75, x + 67, y + 75);

        // RED ARCH DETAIL
        bg.setColor(new Color(160, 55, 50));
        bg.drawLine(x + 20, y + 72, x + 20, y + 47);
        bg.drawLine(x + 20, y + 47, x + 41, y + 23);
        bg.drawLine(x + 41, y + 23, x + 62, y + 47);
        bg.drawLine(x + 62, y + 47, x + 62, y + 72);

        // SMALL GOLD CENTER DETAIL
        bg.setColor(new Color(240, 205, 120));
        bg.fillOval(x + 37, y + 43, 8, 8);

        // DECORATIVE LOWER PATTERN
        bg.setColor(new Color(220, 175, 85));

        for (int i = 0; i < 3; i++)
        {
            int detailY = y + 88 + (i * 12);
            bg.drawLine(x + 18, detailY, x + 64, detailY);
        }

        // SMALL RED DIAMONDS
        bg.setColor(new Color(175, 55, 50));

        for (int i = 0; i < 3; i++)
        {
            int detailY = y + 94 + (i * 12);

            bg.drawLine(x + 41, detailY - 4, x + 46, detailY);
            bg.drawLine(x + 46, detailY, x + 41, detailY + 4);
            bg.drawLine(x + 41, detailY + 4, x + 36, detailY);
            bg.drawLine(x + 36, detailY, x + 41, detailY - 4);
        }

        // GOLD CORNER DETAILS
        bg.setColor(new Color(235, 195, 110));
        bg.fillRect(x + 9, y + 9, 4, 4);
        bg.fillRect(x + width - 13, y + 9, 4, 4);
        bg.fillRect(x + 9, y + height - 13, 4, 4);
        bg.fillRect(x + width - 13, y + height - 13, 4, 4);
    }
}
