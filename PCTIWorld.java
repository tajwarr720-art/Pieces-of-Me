import greenfoot.*;

public class PCTIWorld extends World
{
    private static final int CAR_Y = 296;
    private static final int CAR_STOP_X = 150;

    // WALKING LIMITS (the player's center)
    private static final int WALK_LEFT = 26;
    private static final int WALK_RIGHT = 454;
    private static final int WALK_TOP = 138;
    private static final int WALK_BOTTOM = 330;

    private GreenfootImage baseBackground;
    private ParkedCar car;
    private double carX = -70;

    // 0 = car driving in, 1 = short pause, 2 = caption, 3 = finished
    private int state = 0;
    private int timer = 0;

    private static final int CAPTION_LENGTH = 200;
    private GreenfootImage captionBanner;

    public PCTIWorld()
    {
        // "false" = unbounded, so the car can start OFF the left edge
        super(480, 360, 1, false);

        GameProgress.transitioning = true;

        baseBackground = drawCampus();
        setBackground(baseBackground);
        captionBanner = createCaptionBanner();

        car = new ParkedCar();
        addObject(car, (int) carX, CAR_Y);

        // THE WHITE FLASH FROM THE JUMP FADES AWAY ON TOP OF EVERYTHING
        addObject(new HyperspaceTransition(), 240, 180);

        // NEW: WATCHES FOR THE FIFTH AMERICA MEMORY (invisible until it starts)
        addObject(new AmericaPuzzleTransition(), 240, 180);

        // NEW PAINT ORDER (first listed = drawn on top)
        setPaintOrder(
            GoldenFlash.class,
            HyperspaceTransition.class,
            DialogueBox.class,
            GoldenPortal.class,
            AmericaMemoryPuzzlePiece.class,
            MemoryPuzzlePiece.class,
            MemoryPuzzle.class,
            AmericaPuzzleTransition.class,
            AmericaMemoryCounter.class,
            Player.class,
            ParkedCar.class
        );
    }

    public void act()
    {
        timer++;

        if (state == 0)
        {
            driveCarIn();
        }
        else if (state == 1)
        {
            if (timer >= 25)
            {
                state = 2;
                timer = 0;
            }
        }
        else if (state == 2)
        {
            showCaption();

            if (timer == 70)
                spawnPlayer();

            if (timer >= CAPTION_LENGTH)
            {
                setBackground(baseBackground);
                state = 3;
            }
        }
    }

    // ---------------------------------------------------------------
    // ARRIVAL
    // ---------------------------------------------------------------
    private void driveCarIn()
    {
        if (timer < 25)
            return;

        double distance = CAR_STOP_X - carX;
        double speed = Math.max(0.4, Math.min(5.0, distance * 0.04));

        if (distance <= speed)
        {
            carX = CAR_STOP_X;
            state = 1;
            timer = 0;
        }
        else
        {
            carX += speed;
        }

        car.setLocation((int) Math.round(carX), CAR_Y);
    }

    private void showCaption()
    {
        double alpha;

        if (timer < 40)
            alpha = timer / 40.0;
        else if (timer < CAPTION_LENGTH - 40)
            alpha = 1.0;
        else
            alpha = (CAPTION_LENGTH - timer) / 40.0;

        alpha = Math.max(0.0, Math.min(1.0, alpha));

        GreenfootImage frame = new GreenfootImage(baseBackground);
        GreenfootImage banner = new GreenfootImage(captionBanner);
        banner.setTransparency((int) (255 * alpha));
        frame.drawImage(banner, 40, 150);
        setBackground(frame);
    }

    private void spawnPlayer()
    {
        Player player = new Player();
        addObject(player, CAR_STOP_X - 6, 252);

        DialogueBox box = new DialogueBox();
        addObject(box, 240, 320);

        addObject(new AmericaMemoryCounter(), 75, 20);

        GameProgress.transitioning = false;

        box.showMessage("Passaic County Technical Institute.",
                        "Head up the walkway to the main entrance.");
        player.setCollectionMessageTimer(220);
    }

    private GreenfootImage createCaptionBanner()
    {
        GreenfootImage banner = new GreenfootImage(400, 58);

        banner.setColor(new Color(12, 38, 92, 215));
        banner.fillRect(0, 0, 400, 58);

        banner.setColor(new Color(255, 255, 255, 235));
        banner.drawRect(0, 0, 399, 57);
        banner.drawRect(3, 3, 393, 51);

        banner.setFont(new Font("Arial", true, false, 21));
        banner.drawString("Passaic County Technical Institute", 28, 28);

        banner.setFont(new Font("Arial", false, false, 15));
        banner.drawString("Wayne, New Jersey", 146, 47);

        return banner;
    }

    // ---------------------------------------------------------------
    // COLLISIONS (used by Player.canMoveTo)
    // ---------------------------------------------------------------
    public boolean canWalk(int x, int y)
    {
        if (x < WALK_LEFT || x > WALK_RIGHT || y < WALK_TOP || y > WALK_BOTTOM)
            return false;

        int left = x - 10;
        int right = x + 10;
        int top = y + 14;
        int bottom = y + 26;

        // FLAGPOLE BASES
        if (hits(left, right, top, bottom, 183, 197, 148, 160))
            return false;
        if (hits(left, right, top, bottom, 283, 297, 148, 160))
            return false;

        // TREE TRUNKS
        if (hits(left, right, top, bottom, 53, 67, 196, 214))
            return false;
        if (hits(left, right, top, bottom, 413, 427, 196, 214))
            return false;

        // SCHOOL BUS
        if (hits(left, right, top, bottom, 330, 452, 274, 306))
            return false;

        // THE CAR
        if (car != null && car.getWorld() != null)
        {
            if (hits(left, right, top, bottom,
                     car.getX() - 44, car.getX() + 44,
                     car.getY() - 14, car.getY() + 30))
                return false;
        }

        return true;
    }

    private boolean hits(int l1, int r1, int t1, int b1,
                         int l2, int r2, int t2, int b2)
    {
        return l1 < r2 && r1 > l2 && t1 < b2 && b1 > t2;
    }

    // ---------------------------------------------------------------
    // THE CAMPUS (placeholder art)
    // ---------------------------------------------------------------
    private GreenfootImage drawCampus()
    {
        GreenfootImage bg = new GreenfootImage(480, 360);

        drawSky(bg);
        drawLawn(bg);
        drawBuilding(bg);
        drawEntranceBlock(bg);
        drawBushes(bg);
        drawWalkway(bg);
        drawFlagpole(bg, 190, true);
        drawFlagpole(bg, 290, false);
        drawTree(bg, 60, 205);
        drawTree(bg, 420, 205);
        drawTree(bg, 20, 150);
        drawTree(bg, 460, 150);
        drawParkingLot(bg);
        drawBus(bg, 330, 274);

        return bg;
    }

    private void drawSky(GreenfootImage bg)
    {
        for (int y = 0; y < 60; y += 6)
        {
            int shade = y / 6;
            bg.setColor(new Color(128 + shade * 6, 190 + shade * 3, 238));
            bg.fillRect(0, y, 480, 6);
        }

        bg.setColor(new Color(255, 255, 255, 230));
        bg.fillOval(40, 10, 50, 16);
        bg.fillOval(60, 5, 40, 18);
        bg.fillOval(340, 14, 60, 16);
        bg.fillOval(365, 8, 40, 18);
        bg.fillOval(150, 22, 40, 12);
    }

    private void drawLawn(GreenfootImage bg)
    {
        for (int y = 40; y < 240; y += 12)
        {
            if (((y - 40) / 12) % 2 == 0)
                bg.setColor(new Color(92, 164, 82));
            else
                bg.setColor(new Color(84, 154, 76));

            bg.fillRect(0, y, 480, 12);
        }
    }

    private void drawBuilding(GreenfootImage bg)
    {
        Color brick = new Color(168, 98, 74);
        Color brickDark = new Color(142, 80, 60);
        Color blue = new Color(28, 66, 140);
        Color white = new Color(240, 242, 246);

        drawWing(bg, 0, 200, brick, brickDark, blue, white);
        drawWing(bg, 280, 200, brick, brickDark, blue, white);
    }

    private void drawWing(GreenfootImage bg, int x, int w,
                          Color brick, Color brickDark, Color blue, Color white)
    {
        // WALL
        bg.setColor(brick);
        bg.fillRect(x, 66, w, 84);

        // BRICK LINES
        bg.setColor(brickDark);
        for (int y = 70; y < 150; y += 6)
            bg.drawLine(x, y, x + w - 1, y);

        // BLUE ROOF BAND AND WHITE EDGE
        bg.setColor(blue);
        bg.fillRect(x, 58, w, 9);
        bg.setColor(white);
        bg.fillRect(x, 66, w, 2);

        // WINDOWS (2 rows)
        for (int row = 0; row < 2; row++)
        {
            for (int col = 0; col < 5; col++)
            {
                int wx = x + 8 + col * 38;
                int wy = 82 + row * 32;

                bg.setColor(white);
                bg.fillRect(wx, wy, 24, 22);
                bg.setColor(new Color(110, 160, 205));
                bg.fillRect(wx + 2, wy + 2, 20, 18);
                bg.setColor(new Color(160, 200, 232));
                bg.fillRect(wx + 2, wy + 2, 20, 6);
                bg.setColor(white);
                bg.drawLine(wx + 12, wy + 2, wx + 12, wy + 20);
            }
        }

        // BASE OF THE WALL
        bg.setColor(new Color(120, 112, 104));
        bg.fillRect(x, 146, w, 5);
    }

    private void drawPaw(GreenfootImage bg, int cx, int cy, Color color)
    {
        bg.setColor(color);
        bg.fillOval(cx - 4, cy, 9, 7);
        bg.fillOval(cx - 7, cy - 4, 4, 4);
        bg.fillOval(cx - 3, cy - 7, 4, 5);
        bg.fillOval(cx + 1, cy - 7, 4, 5);
        bg.fillOval(cx + 5, cy - 4, 4, 4);
    }

    private void drawEntranceBlock(GreenfootImage bg)
    {
        Color blue = new Color(28, 66, 140);
        Color white = new Color(240, 242, 246);

        // TALL CENTER BLOCK
        bg.setColor(new Color(214, 208, 196));
        bg.fillRect(200, 48, 80, 102);

        // BLUE ROOF WITH WHITE TRIM
        bg.setColor(blue);
        bg.fillRect(194, 40, 92, 12);
        bg.setColor(white);
        bg.fillRect(194, 51, 92, 2);

        // SIGN
        bg.setColor(blue);
        bg.fillRect(208, 58, 64, 24);
        bg.setColor(white);
        bg.drawRect(208, 58, 63, 23);
        bg.setFont(new Font("Arial", true, false, 18));
        bg.drawString("PCTI", 219, 77);

        // WHITE COLUMNS
        bg.setColor(white);
        bg.fillRect(204, 88, 8, 58);
        bg.fillRect(268, 88, 8, 58);
        bg.fillRect(226, 88, 5, 58);
        bg.fillRect(249, 88, 5, 58);
        bg.setColor(new Color(190, 190, 186));
        bg.drawLine(211, 88, 211, 146);
        bg.drawLine(275, 88, 275, 146);

        // GLASS DOUBLE DOORS
        bg.setColor(new Color(34, 52, 84));
        bg.fillRect(232, 108, 16, 40);
        bg.fillRect(232 + 16, 108, 16, 40);
        bg.setColor(new Color(120, 170, 215));
        bg.fillRect(234, 110, 12, 36);
        bg.fillRect(250, 110, 12, 36);
        bg.setColor(new Color(170, 205, 232));
        bg.fillRect(234, 110, 12, 8);
        bg.fillRect(250, 110, 12, 8);
        bg.setColor(Color.WHITE);
        bg.fillRect(245, 126, 2, 7);
        bg.fillRect(249, 126, 2, 7);

        // STEPS
        bg.setColor(new Color(200, 198, 190));
        bg.fillRect(214, 148, 52, 4);
        bg.setColor(new Color(176, 174, 166));
        bg.fillRect(210, 152, 60, 4);
    }

    private void drawBushes(GreenfootImage bg)
    {
        int[] bushX = {10, 36, 62, 88, 114, 140, 166, 294, 320, 346, 372, 398, 424, 450};

        for (int i = 0; i < bushX.length; i++)
        {
            bg.setColor(new Color(44, 108, 58));
            bg.fillOval(bushX[i], 142, 24, 18);
            bg.setColor(new Color(66, 140, 76));
            bg.fillOval(bushX[i] + 4, 142, 12, 9);
        }
    }

    private void drawWalkway(GreenfootImage bg)
    {
        bg.setColor(new Color(206, 203, 194));
        bg.fillRect(205, 156, 70, 84);

        bg.setColor(new Color(176, 172, 162));
        bg.drawLine(205, 156, 205, 239);
        bg.drawLine(274, 156, 274, 239);

        for (int y = 172; y < 240; y += 16)
            bg.drawLine(206, y, 273, y);

        // SCHOOL EMBLEM IN THE MIDDLE OF THE WALKWAY
        bg.setColor(new Color(28, 66, 140));
        bg.fillOval(222, 196, 36, 28);
        drawPaw(bg, 240, 210, new Color(245, 247, 250));
    }

    private void drawFlagpole(GreenfootImage bg, int x, boolean american)
    {
        bg.setColor(new Color(120, 120, 124));
        bg.fillRect(x - 6, 152, 12, 6);
        bg.setColor(new Color(214, 216, 220));
        bg.fillRect(x - 1, 92, 3, 62);
        bg.setColor(new Color(235, 205, 90));
        bg.fillOval(x - 2, 89, 5, 5);

        if (american)
        {
            for (int i = 0; i < 7; i++)
            {
                bg.setColor(i % 2 == 0 ? new Color(190, 40, 50) : Color.WHITE);
                bg.fillRect(x + 2, 94 + i * 3, 26, 3);
            }
            bg.setColor(new Color(36, 56, 130));
            bg.fillRect(x + 2, 94, 11, 11);
            bg.setColor(Color.WHITE);
            bg.fillRect(x + 4, 96, 1, 1);
            bg.fillRect(x + 7, 96, 1, 1);
            bg.fillRect(x + 10, 96, 1, 1);
            bg.fillRect(x + 5, 99, 1, 1);
            bg.fillRect(x + 8, 99, 1, 1);
            bg.fillRect(x + 4, 102, 1, 1);
            bg.fillRect(x + 7, 102, 1, 1);
            bg.fillRect(x + 10, 102, 1, 1);
        }
        else
        {
            // BLUE PCTI FLAG WITH A PAW PRINT
            bg.setColor(new Color(28, 66, 140));
            bg.fillRect(x + 2, 94, 26, 21);
            bg.setColor(Color.WHITE);
            bg.drawRect(x + 2, 94, 25, 20);
            drawPaw(bg, x + 15, 106, Color.WHITE);
        }
    }

    private void drawTree(GreenfootImage bg, int x, int y)
    {
        bg.setColor(new Color(0, 0, 0, 40));
        bg.fillOval(x - 18, y + 18, 40, 10);

        bg.setColor(new Color(104, 72, 46));
        bg.fillRect(x - 5, y - 2, 10, 24);

        bg.setColor(new Color(36, 96, 50));
        bg.fillOval(x - 24, y - 44, 48, 48);
        bg.setColor(new Color(52, 130, 62));
        bg.fillOval(x - 18, y - 52, 36, 40);
        bg.setColor(new Color(88, 160, 76));
        bg.fillOval(x - 8, y - 44, 15, 14);
    }

    private void drawParkingLot(GreenfootImage bg)
    {
        // SIDEWALK
        bg.setColor(new Color(186, 184, 176));
        bg.fillRect(0, 238, 480, 14);
        bg.setColor(new Color(150, 148, 140));
        bg.drawLine(0, 251, 480, 251);

        // ASPHALT
        bg.setColor(new Color(66, 70, 78));
        bg.fillRect(0, 252, 480, 108);

        // PARKING BAY LINES
        bg.setColor(new Color(225, 225, 218));
        for (int x = 8; x < 480; x += 40)
        {
            bg.fillRect(x, 254, 2, 12);
            bg.fillRect(x, 336, 2, 24);
        }

        // DASHED LANE MARKINGS
        bg.setColor(new Color(224, 205, 120));
        for (int x = 6; x < 480; x += 36)
            bg.fillRect(x, 324, 18, 2);
    }

    // YELLOW SCHOOL BUS (decoration)
    private void drawBus(GreenfootImage bg, int x, int y)
    {
        bg.setColor(new Color(0, 0, 0, 60));
        bg.fillOval(x - 2, y + 30, 126, 12);

        bg.setColor(new Color(240, 184, 28));
        bg.fillRect(x, y, 122, 32);
        bg.setColor(new Color(206, 150, 12));
        bg.drawRect(x, y, 121, 31);

        bg.setColor(new Color(40, 40, 44));
        bg.fillRect(x + 1, y + 20, 120, 3);

        bg.setColor(new Color(132, 176, 202));
        for (int i = 0; i < 7; i++)
            bg.fillRect(x + 8 + i * 15, y + 6, 11, 10);

        bg.setColor(new Color(150, 192, 214));
        bg.fillRect(x + 110, y + 5, 9, 14);

        bg.setColor(new Color(24, 26, 30));
        bg.fillOval(x + 14, y + 24, 16, 16);
        bg.fillOval(x + 90, y + 24, 16, 16);
        bg.setColor(new Color(150, 150, 150));
        bg.fillOval(x + 19, y + 29, 6, 6);
        bg.fillOval(x + 95, y + 29, 6, 6);

        bg.setColor(new Color(255, 236, 170));
        bg.fillRect(x + 119, y + 24, 3, 4);
    }
}