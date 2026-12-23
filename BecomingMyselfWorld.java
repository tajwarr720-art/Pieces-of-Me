import greenfoot.*;
import java.util.Random;

/**
 * WORLD 3: BECOMING MYSELF
 *
 * One continuous landscape: Bangladesh countryside on the left, an American
 * skyline and campus on the right, joined by golden paths that lead to the
 * glowing Memory Tree in the middle. Memory bubbles hang beside the tree, one
 * for each memory the player collected in the earlier worlds.
 *
 * HOW THE MEMORY BUBBLES WORK
 *   - Only bubbles for memories that are really collected are created.
 *   - Each frame the world finds the ONE nearest bubble within range and
 *     highlights it (so two bubbles can never be used at once).
 *   - Pressing E starts that memory's dialogue. While it plays,
 *     GameProgress.transitioning is true, which freezes the Player (and stops
 *     Player from hiding the dialogue box).
 *   - Each page stays on screen until the player presses E (or clicks the
 *     mouse) to continue. A small "E" tag on the dialogue box says so.
 *   - After the last page the box is hidden and the player is released.
 *   - While a memory plays, glowing threads connect it to related memories
 *     (MemoryThreads draws them; it never changes any progress flags).
 *
 * TESTING: if you start this world directly (right-click, new
 * BecomingMyselfWorld()) without playing the game first, GameProgress has no
 * memories, so ALL ten bubbles are shown. In a real playthrough only the
 * collected ones appear.
 */
public class BecomingMyselfWorld extends World
{
    // WHERE THE GROUND STARTS
    private static final int HORIZON = 118;

    private static final double INTERACT_RANGE = 44;

    // A PAGE CANNOT BE SKIPPED FOR THIS MANY FRAMES (about half a second),
    // so a quick double-press never skips text the player has not seen
    private static final int PAGE_MIN_FRAMES = 30;

    private GreenfootImage baseBackground;
    private GreenfootImage captionBanner;
    private CaptionLayer captionLayer;

    private Player player;
    private DialogueBox box;
    private MemoryBubble[] bubbles = new MemoryBubble[MemoryBubble.MEMORY_COUNT];
    private MemoryThreads threads;

    private int frame = 0;
    private boolean ePrev = false;
    private int lastX;
    private int lastY;

    // MEMORY DIALOGUE
    private MemoryBubble activeBubble = null;
    private String[][] pages = null;
    private int pageIndex = 0;
    private int pageTimer = 0;

    // 0 = calm, 1 = a memory is playing (tree glows, scene darkens a little)
    private double focus = 0.0;

    public BecomingMyselfWorld()
    {
        super(480, 360, 1);

        // NEVER ARRIVE WITH THE PLAYER FROZEN
        GameProgress.transitioning = false;

        baseBackground = drawLandscape();
        setBackground(baseBackground);
        captionBanner = createCaptionBanner();

        // THE TITLE CAPTION IS AN ACTOR (NOT PART OF THE BACKGROUND) SO IT
        // IS DRAWN ABOVE THE TREE INSTEAD OF BEHIND ITS LEAVES
        captionLayer = new CaptionLayer();
        GreenfootImage hidden = new GreenfootImage(captionBanner);
        hidden.setTransparency(0);
        captionLayer.setImage(hidden);
        addObject(captionLayer, 240, 33);

        addObject(new MemoryTree(), 240, 135);
        addObject(new MagicAtmosphere(), 240, 180);

        addMemoryBubbles();

        // THREADS OF LIGHT BETWEEN RELATED MEMORIES (needs the bubbles first)
        threads = new MemoryThreads(bubbles);
        addObject(threads, 240, 180);

        player = new Player();
        addObject(player, 240, 290);
        lastX = 240;
        lastY = 290;

        // PLAYER REQUIRES A DIALOGUE BOX IN EVERY WORLD
        box = new DialogueBox();
        addObject(box, 240, 320);

        box.showMessage("Becoming Myself.",
                        "Walk up to a glowing memory and press E.");
        player.setCollectionMessageTimer(260);

        // FIRST LISTED = DRAWN ON TOP
        setPaintOrder(
            CaptionLayer.class,
            DialogueBox.class,
            MemoryBubble.class,
            MemoryThreads.class,
            MagicAtmosphere.class,
            Player.class,
            MemoryTree.class
        );
    }

    public double getFocus()
    {
        return focus;
    }

    // ---------------------------------------------------------------
    // BUBBLES: ONLY FOR MEMORIES THAT WERE REALLY COLLECTED
    // ---------------------------------------------------------------
    private void addMemoryBubbles()
    {
        // STARTED THIS WORLD DIRECTLY FOR TESTING (no real game was played)
        boolean testMode = !GameProgress.gameStarted;

        for (int id = 0; id < MemoryBubble.MEMORY_COUNT; id++)
        {
            if (testMode || MemoryBubble.isCollected(id))
            {
                bubbles[id] = new MemoryBubble(id);
                addObject(bubbles[id],
                          MemoryBubble.getSlotX(id),
                          MemoryBubble.getSlotY(id));
            }
        }
    }

    // ---------------------------------------------------------------
    // EVERY FRAME
    // ---------------------------------------------------------------
    public void act()
    {
        frame++;

        boolean eNow = Greenfoot.isKeyDown("e");

        if (frame == 1)
            ePrev = eNow;

        boolean ePressed = eNow && !ePrev;
        ePrev = eNow;

        keepPlayerInside();
        updateCaption();

        if (activeBubble == null)
            updateHover(ePressed);
        else
            updateDialogue(ePressed);

        double target = (activeBubble != null) ? 1.0 : 0.0;
        focus += (target - focus) * 0.08;
    }

    // HIGHLIGHT THE ONE NEAREST BUBBLE. E STARTS ITS MEMORY.
    private void updateHover(boolean ePressed)
    {
        MemoryBubble nearest = null;
        double best = INTERACT_RANGE;

        if (player != null && player.getWorld() != null)
        {
            for (int i = 0; i < bubbles.length; i++)
            {
                if (bubbles[i] == null || bubbles[i].getWorld() == null)
                    continue;

                double dx = bubbles[i].getX() - player.getX();
                double dy = bubbles[i].getY() - player.getY();
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance < best)
                {
                    best = distance;
                    nearest = bubbles[i];
                }
            }
        }

        for (int i = 0; i < bubbles.length; i++)
        {
            if (bubbles[i] != null)
                bubbles[i].setHighlighted(bubbles[i] == nearest);
        }

        if (nearest != null && ePressed && !GameProgress.transitioning)
            startMemory(nearest);
    }

    private void startMemory(MemoryBubble bubble)
    {
        activeBubble = bubble;
        pages = MemoryBubble.getPages(bubble.getMemoryId());
        pageIndex = 0;
        pageTimer = 0;

        // FREEZES THE PLAYER, AND KEEPS PLAYER FROM HIDING THE DIALOGUE
        GameProgress.transitioning = true;

        for (int i = 0; i < bubbles.length; i++)
        {
            if (bubbles[i] != null)
                bubbles[i].setHighlighted(false);
        }

        bubble.setActive(true);
        threads.setSource(bubble.getMemoryId());
        showPage();
    }

    private void updateDialogue(boolean ePressed)
    {
        pageTimer++;

        // THE PAGE STAYS UNTIL THE PLAYER PRESSES E OR CLICKS THE MOUSE
        boolean clicked = Greenfoot.mouseClicked(null);
        boolean next = (ePressed || clicked) && pageTimer >= PAGE_MIN_FRAMES;

        if (next)
        {
            pageIndex++;
            pageTimer = 0;

            if (pageIndex >= pages.length)
                endMemory();
            else
                showPage();
        }
    }

    private void showPage()
    {
        box.showMessage(pages[pageIndex][0], pages[pageIndex][1]);
        drawContinueHint();
    }

    // SMALL "E" TAG IN THE TOP-RIGHT CORNER OF THE DIALOGUE BOX
    private void drawContinueHint()
    {
        GreenfootImage image = box.getImage();

        if (image == null)
            return;

        int x = 424;
        int y = 6;

        image.setColor(new Color(255, 250, 235));
        image.fillRect(x, y, 16, 16);
        image.setColor(new Color(220, 165, 60));
        image.drawRect(x, y, 15, 15);

        image.setColor(new Color(90, 60, 20));
        image.setFont(new Font("Arial", true, false, 13));
        image.drawString("E", x + 4, y + 13);
    }

    private void endMemory()
    {
        box.hideMessage();

        if (activeBubble != null)
            activeBubble.setActive(false);

        activeBubble = null;
        pages = null;

        threads.clearSource();

        GameProgress.transitioning = false;
    }

    // ---------------------------------------------------------------
    // SOLID PARTS OF THE SCENERY (Player has no collision for this world,
    // so the world nudges the player back instead)
    // ---------------------------------------------------------------
    private boolean isBlocked(int x, int y)
    {
        if (y < HORIZON + 4)
            return true;                       // distant skyline / sky

        if (x > 172 && x < 308 && y < 236)
            return true;                       // the tree

        if (x > 348 && y < 188)
            return true;                       // campus building

        if (x < 92 && y < 158)
            return true;                       // tiger in the grass

        if (x > 28 && x < 98 && y > 246 && y < 272)
            return true;                       // pond

        return false;
    }

    private void keepPlayerInside()
    {
        if (player == null || player.getWorld() == null)
            return;

        int x = player.getX();
        int y = player.getY();

        if (isBlocked(x, y))
        {
            if (!isBlocked(lastX, y))
                x = lastX;
            else if (!isBlocked(x, lastY))
                y = lastY;
            else
            {
                x = lastX;
                y = lastY;
            }

            player.setLocation(x, y);
        }

        lastX = x;
        lastY = y;
    }

    // ---------------------------------------------------------------
    // TITLE CAPTION THAT FADES IN AND OUT AT THE START
    // ---------------------------------------------------------------
    private void updateCaption()
    {
        if (captionLayer == null)
            return;

        if (frame < 10 || frame > 195)
        {
            if (frame > 195)
            {
                removeObject(captionLayer);
                captionLayer = null;
            }

            return;
        }

        int t = frame - 10;
        double alpha;

        if (t < 40)
            alpha = t / 40.0;
        else if (t < 145)
            alpha = 1.0;
        else
            alpha = (185 - t) / 40.0;

        alpha = Math.max(0.0, Math.min(1.0, alpha));

        GreenfootImage banner = new GreenfootImage(captionBanner);
        banner.setTransparency((int) (255 * alpha));
        captionLayer.setImage(banner);
    }

    private GreenfootImage createCaptionBanner()
    {
        GreenfootImage banner = new GreenfootImage(300, 38);

        banner.setColor(new Color(10, 14, 40, 205));
        banner.fillRect(0, 0, 300, 38);

        banner.setColor(new Color(255, 214, 110));
        banner.drawRect(0, 0, 299, 37);
        banner.drawRect(3, 3, 293, 31);

        banner.setFont(new Font("Arial", true, false, 21));
        banner.setColor(new Color(255, 226, 140));
        banner.drawString("Becoming Myself", 76, 26);

        return banner;
    }

    // ===============================================================
    // THE LANDSCAPE (drawn once)
    // ===============================================================
    private GreenfootImage drawLandscape()
    {
        GreenfootImage bg = new GreenfootImage(480, 360);

        drawSky(bg);
        drawHills(bg);
        drawSkyline(bg);
        drawGround(bg);
        drawHarborAndStatue(bg);
        drawPaddyFields(bg);
        drawPond(bg);
        drawCampus(bg);
        drawStarPlaza(bg);
        drawPaths(bg);
        drawSoccerCorner(bg);
        drawTiger(bg, 30, 150);
        drawFlora(bg);

        // SOFT WARM HAZE WHERE SKY MEETS LAND
        for (int i = 0; i < 6; i++)
        {
            bg.setColor(new Color(255, 190, 120, 16));
            bg.fillRect(0, HORIZON - 8 + i * 3, 480, 3);
        }

        return bg;
    }

    private Color mix(Color a, Color b, double t)
    {
        t = Math.max(0.0, Math.min(1.0, t));

        return new Color(
            (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
            (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
            (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t)
        );
    }

    private void thickLine(GreenfootImage g, int x1, int y1, int x2, int y2, int w)
    {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (steps == 0) steps = 1;

        for (int i = 0; i <= steps; i++)
        {
            int x = x1 + (x2 - x1) * i / steps;
            int y = y1 + (y2 - y1) * i / steps;
            g.fillOval(x - w / 2, y - w / 2, w, w);
        }
    }

    // ---------- SKY ----------
    private void drawSky(GreenfootImage bg)
    {
        Color top = new Color(20, 26, 72);
        Color mid = new Color(104, 64, 132);
        Color warm = new Color(255, 178, 100);

        for (int y = 0; y < HORIZON; y += 2)
        {
            double t = y / (double) HORIZON;
            Color c = (t < 0.55) ? mix(top, mid, t / 0.55)
                                 : mix(mid, warm, (t - 0.55) / 0.45);
            bg.setColor(c);
            bg.fillRect(0, y, 480, 2);
        }

        // STARS
        Random random = new Random(3);
        for (int i = 0; i < 50; i++)
        {
            int x = random.nextInt(480);
            int y = random.nextInt(70);
            bg.setColor(new Color(255, 250, 230, 120 + random.nextInt(110)));
            bg.fillRect(x, y, 1 + random.nextInt(2), 1 + random.nextInt(2));
        }

        // WARM GLOW BEHIND THE TREE
        for (int i = 0; i < 10; i++)
        {
            int rx = 190 - i * 16;
            int ry = 110 - i * 9;
            bg.setColor(new Color(255, 200, 110, 11));
            bg.fillOval(240 - rx, 92 - ry, rx * 2, ry * 2);
        }
    }

    // ---------- DISTANT HILLS AND PALMS (Bangladesh side) ----------
    private void drawHills(GreenfootImage bg)
    {
        bg.setColor(new Color(60, 96, 104));
        bg.fillOval(-50, 88, 230, 70);

        bg.setColor(new Color(48, 108, 84));
        bg.fillOval(20, 98, 250, 64);

        bg.setColor(new Color(40, 122, 76));
        bg.fillOval(-40, 104, 180, 56);

        bg.setColor(new Color(52, 96, 112));
        bg.fillOval(250, 100, 160, 50);

        Color palm = new Color(24, 64, 46);
        drawPalm(bg, 24, 122, 44, palm);
        drawPalm(bg, 50, 124, 36, palm);
        drawPalm(bg, 98, 122, 32, palm);
        drawPalm(bg, 132, 123, 26, palm);
    }

    private void drawPalm(GreenfootImage g, int x, int baseY, int h, Color c)
    {
        g.setColor(c);

        int topX = x + h / 6;
        int topY = baseY - h;

        thickLine(g, x, baseY, topX, topY, 3);

        int[] fx = {-14, -10, -4, 4, 10, 14, 0};
        int[] fy = {8, 1, -5, -5, 1, 8, -9};

        for (int i = 0; i < fx.length; i++)
        {
            thickLine(g, topX, topY,
                      topX + (int) (fx[i] * h / 24.0),
                      topY + (int) (fy[i] * h / 24.0), 2);
        }
    }

    // ---------- CITY SKYLINE (America side) ----------
    private void drawSkyline(GreenfootImage bg)
    {
        Random random = new Random(21);

        // FAR ROW
        for (int x = 318; x < 480; x += 11)
        {
            int h = 22 + random.nextInt(30);
            bg.setColor(new Color(58, 62, 120));
            bg.fillRect(x, 122 - h, 12, h);
        }

        // NEAR ROW, DARKER, WITH WARM WINDOWS
        for (int x = 326; x < 480; x += 15)
        {
            int h = 26 + random.nextInt(34);
            int top = 124 - h;

            bg.setColor(new Color(28, 34, 80));
            bg.fillRect(x, top, 15, h);

            for (int wy = top + 4; wy < 120; wy += 6)
            {
                for (int wx = x + 3; wx < x + 13; wx += 5)
                {
                    if (random.nextInt(100) < 38)
                    {
                        bg.setColor(new Color(255, 214, 120, 200));
                        bg.fillRect(wx, wy, 2, 3);
                    }
                }
            }
        }

        // A TALL SPIRE
        bg.setColor(new Color(28, 34, 80));
        bg.fillRect(388, 64, 12, 60);
        bg.fillRect(391, 50, 6, 16);
        bg.drawLine(394, 50, 394, 38);
        bg.setColor(new Color(255, 214, 120));
        bg.fillRect(393, 37, 2, 2);
    }

    // ---------- GROUND (green on the left, blue-green on the right) ----------
    private void drawGround(GreenfootImage bg)
    {
        Random random = new Random(5);

        Color left = new Color(58, 140, 74);
        Color right = new Color(36, 92, 112);

        for (int y = HORIZON; y < 360; y += 4)
        {
            double shade = 1.0 - 0.28 * (y - HORIZON) / (360.0 - HORIZON);

            for (int x = 0; x < 480; x += 6)
            {
                double t = x / 480.0;
                t = t * t * (3 - 2 * t);

                Color c = mix(left, right, t);
                int j = random.nextInt(11) - 5;

                bg.setColor(new Color(
                    clamp((int) (c.getRed() * shade) + j),
                    clamp((int) (c.getGreen() * shade) + j),
                    clamp((int) (c.getBlue() * shade) + j)));
                bg.fillRect(x, y, 6, 4);
            }
        }
    }

    private int clamp(int v)
    {
        if (v < 0) return 0;
        if (v > 255) return 255;
        return v;
    }

    // ---------- HARBOR, SKYLINE REFLECTION AND STATUE OF LIBERTY ----------
    private void drawHarborAndStatue(GreenfootImage bg)
    {
        // WATER FADES IN FROM THE LEFT
        for (int x = 290; x < 480; x += 2)
        {
            double fade = Math.min(1.0, (x - 290) / 50.0);

            for (int y = HORIZON; y < HORIZON + 18; y++)
            {
                double t = (y - HORIZON) / 18.0;
                Color c = mix(new Color(70, 110, 160), new Color(30, 70, 120), t);

                bg.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (255 * fade)));
                bg.fillRect(x, y, 2, 1);
            }
        }

        // GOLDEN GLINTS ON THE WATER
        Random random = new Random(8);
        for (int i = 0; i < 16; i++)
        {
            bg.setColor(new Color(255, 214, 130, 150));
            bg.fillRect(330 + random.nextInt(150), HORIZON + 2 + random.nextInt(14),
                        2 + random.nextInt(4), 1);
        }

        // LIBERTY ISLAND
        bg.setColor(new Color(86, 84, 96));
        bg.fillOval(436, 126, 36, 9);

        // PEDESTAL
        bg.setColor(new Color(150, 148, 160));
        bg.fillRect(447, 114, 12, 14);
        bg.setColor(new Color(120, 118, 132));
        bg.fillRect(445, 126, 16, 3);

        // ROBE
        Color copper = new Color(84, 158, 140);
        bg.setColor(copper);
        bg.fillPolygon(new int[] {448, 458, 457, 449},
                       new int[] {114, 114, 92, 92}, 4);

        // HEAD, CROWN
        bg.fillOval(449, 83, 7, 8);
        bg.setColor(new Color(110, 184, 160));
        bg.drawLine(452, 83, 446, 79);
        bg.drawLine(452, 83, 449, 76);
        bg.drawLine(452, 83, 453, 75);
        bg.drawLine(452, 83, 457, 77);
        bg.drawLine(452, 83, 460, 80);

        // RAISED ARM AND TORCH
        bg.setColor(copper);
        thickLine(bg, 456, 93, 462, 71, 2);

        // TABLET
        bg.fillRect(446, 95, 4, 6);

        // GOLDEN TORCH
        for (int i = 0; i < 5; i++)
        {
            int r = 11 - i * 2;
            bg.setColor(new Color(255, 214, 110, 38));
            bg.fillOval(462 - r, 66 - r, r * 2, r * 2);
        }

        bg.setColor(new Color(255, 232, 150));
        bg.fillOval(460, 63, 5, 7);
    }

    // ---------- PADDY FIELDS (Bangladesh countryside) ----------
    private void drawPaddyFields(GreenfootImage bg)
    {
        for (int k = 0; k < 9; k++)
        {
            int y = 194 + k * 5;
            int width = 150 - k * 3;

            Color c = (k % 2 == 0) ? new Color(118, 186, 78) : new Color(98, 164, 66);

            bg.setColor(c);
            bg.fillRect(0, y, width, 4);

            // GOLDEN SHEEN ON THE RICE
            bg.setColor(new Color(240, 220, 110, 55));
            bg.fillRect(0, y, width, 1);
        }

        // RAISED EARTH EDGE
        bg.setColor(new Color(120, 92, 56));
        bg.fillRect(0, 238, 144, 2);

        // A BANANA / PALM TREE NEAR THE FIELD
        drawPalm(bg, 20, 236, 40, new Color(30, 90, 52));
        drawPalm(bg, 128, 192, 30, new Color(30, 90, 52));
    }

    private void drawPond(GreenfootImage bg)
    {
        bg.setColor(new Color(52, 108, 78));
        bg.fillOval(26, 246, 78, 30);

        bg.setColor(new Color(96, 150, 182));
        bg.fillOval(30, 249, 70, 24);

        bg.setColor(new Color(255, 214, 130, 110));
        bg.fillOval(46, 255, 30, 7);

        // REEDS
        bg.setColor(new Color(50, 110, 62));
        for (int i = 0; i < 6; i++)
        {
            int x = 30 + i * 3;
            bg.drawLine(x, 262, x - 1 + (i % 2) * 2, 250);
        }
    }

    // ---------- COLLEGE CAMPUS (America side) ----------
    private void drawCampus(GreenfootImage bg)
    {
        Color brick = new Color(168, 98, 74);
        Color brickDark = new Color(140, 80, 60);
        Color trim = new Color(240, 238, 232);
        Color blue = new Color(30, 62, 140);

        // MAIN WALL
        bg.setColor(brick);
        bg.fillRect(358, 148, 112, 64);

        bg.setColor(brickDark);
        for (int y = 152; y < 210; y += 5)
            bg.drawLine(358, y, 469, y);

        bg.setColor(trim);
        bg.fillRect(356, 144, 116, 6);
        bg.fillRect(356, 210, 116, 3);

        // WINDOWS, SOME LIT WARM GOLD
        for (int row = 0; row < 2; row++)
        {
            for (int col = 0; col < 5; col++)
            {
                if (col == 2 && row == 1)
                    continue;

                int wx = 364 + col * 21;
                int wy = 156 + row * 26;

                boolean lit = ((row + col) % 2 == 0);

                bg.setColor(trim);
                bg.fillRect(wx, wy, 14, 18);
                bg.setColor(lit ? new Color(255, 212, 120) : new Color(112, 150, 200));
                bg.fillRect(wx + 2, wy + 2, 10, 14);
                bg.setColor(trim);
                bg.drawLine(wx + 7, wy + 2, wx + 7, wy + 16);
            }
        }

        // CLOCK TOWER
        bg.setColor(new Color(180, 108, 82));
        bg.fillRect(398, 116, 32, 40);
        bg.setColor(trim);
        bg.fillRect(396, 114, 36, 4);

        bg.setColor(Color.WHITE);
        bg.fillOval(407, 124, 14, 14);
        bg.setColor(new Color(60, 50, 40));
        bg.drawOval(407, 124, 14, 14);
        bg.drawLine(414, 131, 414, 126);
        bg.drawLine(414, 131, 418, 133);

        // TOWER ROOF
        bg.setColor(blue);
        bg.fillPolygon(new int[] {395, 433, 414}, new int[] {114, 114, 92}, 3);
        bg.setColor(new Color(255, 214, 110));
        bg.fillOval(412, 88, 5, 5);

        // DOOR AND STEPS
        bg.setColor(new Color(40, 44, 70));
        bg.fillRect(406, 186, 16, 26);
        bg.fillOval(406, 180, 16, 14);
        bg.setColor(new Color(200, 198, 190));
        bg.fillRect(400, 212, 28, 4);
        bg.setColor(new Color(176, 174, 166));
        bg.fillRect(396, 216, 36, 4);

        // A TINY GOLDEN GRADUATION CAP FLOATING ABOVE THE TOWER
        for (int i = 0; i < 4; i++)
        {
            int r = 12 - i * 3;
            bg.setColor(new Color(255, 214, 110, 30));
            bg.fillOval(414 - r, 76 - r, r * 2, r * 2);
        }

        bg.setColor(new Color(255, 222, 130));
        bg.fillPolygon(new int[] {405, 414, 423, 414},
                       new int[] {76, 72, 76, 80}, 4);
        bg.fillRect(410, 77, 8, 4);
        bg.drawLine(423, 76, 425, 82);
    }

    // ---------- ISLAMIC GEOMETRIC STAR INLAID AT THE ROOTS OF THE TREE ----------
    private void drawStarPlaza(GreenfootImage bg)
    {
        int cx = 240;
        int cy = 268;
        double sy = 0.34;

        // SANDSTONE PAVING
        bg.setColor(new Color(150, 130, 92));
        bg.fillOval(158, 246, 164, 44);
        bg.setColor(new Color(218, 200, 154));
        bg.fillOval(162, 248, 156, 40);

        // WARM GLOW
        for (int i = 0; i < 5; i++)
        {
            int rx = 76 - i * 12;
            int ry = (int) (rx * sy);
            bg.setColor(new Color(255, 214, 120, 22));
            bg.fillOval(cx - rx, cy - ry, rx * 2, ry * 2);
        }

        int radius = 66;
        int[] px = new int[8];
        int[] py = new int[8];

        for (int k = 0; k < 8; k++)
        {
            double a = Math.toRadians(k * 45 - 90);
            px[k] = cx + (int) (Math.cos(a) * radius);
            py[k] = cy + (int) (Math.sin(a) * radius * sy);
        }

        // THE EIGHT-POINTED STAR: two overlapping squares + an octagram
        for (int pass = 0; pass < 2; pass++)
        {
            if (pass == 0)
                bg.setColor(new Color(255, 200, 90, 70));
            else
                bg.setColor(new Color(255, 232, 150, 235));

            for (int k = 0; k < 8; k++)
            {
                int a = (k + 2) % 8;
                int b = (k + 3) % 8;

                bg.drawLine(px[k], py[k], px[a], py[a]);
                bg.drawLine(px[k], py[k], px[b], py[b]);

                if (pass == 0)
                {
                    bg.drawLine(px[k], py[k] + 1, px[a], py[a] + 1);
                    bg.drawLine(px[k], py[k] + 1, px[b], py[b] + 1);
                }
            }
        }

        // OUTER RING AND CENTRAL ROSETTE
        bg.setColor(new Color(255, 226, 140, 200));
        bg.drawOval(cx - 70, cy - (int) (70 * sy), 140, (int) (140 * sy));

        bg.setColor(new Color(255, 214, 110, 120));
        bg.fillOval(cx - 14, cy - 5, 28, 10);
        bg.setColor(new Color(255, 240, 180, 230));
        bg.drawOval(cx - 14, cy - 5, 28, 10);
        bg.fillOval(cx - 2, cy - 1, 4, 3);
    }

    // ---------- GLOWING PATHS THAT CONNECT EVERYTHING ----------
    private void drawPaths(GreenfootImage bg)
    {
        // WEST: THROUGH THE PADDY FIELDS TOWARD BANGLADESH
        drawGlowPath(bg, new int[] {176, 146, 120, 96, 70, 30},
                         new int[] {268, 262, 246, 232, 222, 214});

        // EAST: TO THE CAMPUS STEPS
        drawGlowPath(bg, new int[] {304, 334, 364, 392, 412, 414},
                         new int[] {268, 260, 246, 232, 224, 218});

        // SOUTH, THEN WEST TO THE SOCCER CORNER
        drawGlowPath(bg, new int[] {240, 240, 238},
                         new int[] {288, 322, 360});
        drawGlowPath(bg, new int[] {240, 200, 164, 140},
                         new int[] {304, 312, 316, 318});
    }

    private void drawGlowPath(GreenfootImage bg, int[] xs, int[] ys)
    {
        int lampCounter = 0;

        for (int s = 0; s < xs.length - 1; s++)
        {
            int dx = xs[s + 1] - xs[s];
            int dy = ys[s + 1] - ys[s];
            int steps = Math.max(Math.abs(dx), Math.abs(dy));
            if (steps == 0) continue;

            for (int i = 0; i <= steps; i += 2)
            {
                int x = xs[s] + dx * i / steps;
                int y = ys[s] + dy * i / steps;

                bg.setColor(new Color(255, 224, 140, 26));
                bg.fillOval(x - 7, y - 4, 14, 8);
                bg.setColor(new Color(255, 232, 160, 52));
                bg.fillOval(x - 4, y - 2, 8, 5);
                bg.setColor(new Color(255, 246, 205, 92));
                bg.fillOval(x - 2, y - 1, 4, 2);

                lampCounter++;

                if (lampCounter % 14 == 0)
                {
                    bg.setColor(new Color(255, 230, 150, 50));
                    bg.fillOval(x - 5, y - 5, 10, 10);
                    bg.setColor(new Color(255, 248, 210, 210));
                    bg.fillOval(x - 1, y - 1, 3, 3);
                }
            }
        }
    }

    // ---------- A SMALL SOCCER CORNER ----------
    private void drawSoccerCorner(GreenfootImage bg)
    {
        int gx = 82;
        int gy = 288;

        // NET
        bg.setColor(new Color(255, 255, 255, 90));
        for (int x = gx + 4; x < gx + 34; x += 5)
            bg.drawLine(x, gy + 2, x, gy + 20);
        for (int y = gy + 4; y < gy + 20; y += 5)
            bg.drawLine(gx + 1, y, gx + 34, y);

        // POSTS AND BAR
        bg.setColor(new Color(245, 245, 240));
        bg.drawLine(gx, gy, gx, gy + 22);
        bg.drawLine(gx + 35, gy, gx + 35, gy + 22);
        bg.drawLine(gx, gy, gx + 35, gy);
        bg.drawLine(gx, gy + 1, gx + 35, gy + 1);

        // BALL
        int bx = 140;
        int by = 318;

        bg.setColor(new Color(0, 0, 0, 60));
        bg.fillOval(bx - 5, by + 5, 12, 4);
        bg.setColor(Color.WHITE);
        bg.fillOval(bx - 5, by - 5, 10, 10);
        bg.setColor(new Color(30, 30, 34));
        bg.fillOval(bx - 1, by - 2, 4, 4);
        bg.fillRect(bx - 4, by + 1, 2, 2);
        bg.fillRect(bx + 2, by - 4, 2, 2);
    }

    // ---------- BENGAL TIGER RESTING IN THE TALL GRASS ----------
    private void drawTiger(GreenfootImage bg, int x, int y)
    {
        Color orange = new Color(226, 128, 38);
        Color dark = new Color(44, 26, 18);
        Color cream = new Color(240, 216, 172);

        // TAIL
        bg.setColor(orange);
        thickLine(bg, x + 2, y + 12, x - 6, y + 6, 5);
        thickLine(bg, x - 6, y + 6, x - 10, y - 2, 5);
        bg.setColor(dark);
        bg.fillOval(x - 13, y - 7, 6, 6);

        // BACK HAUNCH AND BODY
        bg.setColor(orange);
        bg.fillOval(x, y + 2, 22, 22);
        bg.fillOval(x + 6, y, 44, 20);

        // BELLY
        bg.setColor(cream);
        bg.fillOval(x + 12, y + 14, 34, 8);

        // FRONT LEGS
        bg.setColor(orange);
        bg.fillRect(x + 36, y + 14, 8, 14);
        bg.fillRect(x + 46, y + 15, 7, 12);
        bg.setColor(cream);
        bg.fillOval(x + 36, y + 24, 9, 5);
        bg.fillOval(x + 46, y + 24, 8, 5);

        // HEAD
        bg.setColor(orange);
        bg.fillOval(x + 44, y - 4, 24, 22);
        bg.fillOval(x + 46, y - 8, 8, 8);
        bg.fillOval(x + 59, y - 8, 8, 8);

        // MUZZLE AND NOSE
        bg.setColor(cream);
        bg.fillOval(x + 56, y + 6, 13, 10);
        bg.setColor(new Color(210, 110, 110));
        bg.fillOval(x + 65, y + 8, 4, 3);

        // GLOWING EYE
        bg.setColor(new Color(255, 240, 110, 70));
        bg.fillOval(x + 54, y + 1, 10, 9);
        bg.setColor(new Color(255, 245, 130));
        bg.fillOval(x + 57, y + 3, 4, 4);
        bg.setColor(dark);
        bg.fillRect(x + 58, y + 4, 2, 2);

        // STRIPES
        bg.setColor(dark);
        for (int k = 0; k < 7; k++)
        {
            int sx = x + 6 + k * 6;
            thickLine(bg, sx, y + 2, sx + 3, y + 14, 2);
        }

        thickLine(bg, x + 50, y - 2, x + 53, y + 4, 2);
        thickLine(bg, x + 62, y - 2, x + 60, y + 4, 2);
        thickLine(bg, x + 56, y - 3, x + 57, y + 1, 2);

        // TALL GRASS IN FRONT OF THE BODY
        Random random = new Random(15);
        for (int i = 0; i < 44; i++)
        {
            int gx = x - 14 + random.nextInt(94);
            int h = 8 + random.nextInt(11);

            bg.setColor(new Color(34 + random.nextInt(30), 110 + random.nextInt(50),
                                  56 + random.nextInt(24)));
            bg.drawLine(gx, y + 28, gx + random.nextInt(5) - 2, y + 28 - h);
        }
    }

    // ---------- FOREGROUND GRASS AND LITTLE GOLDEN FLOWERS ----------
    private void drawFlora(GreenfootImage bg)
    {
        Random random = new Random(31);

        for (int i = 0; i < 160; i++)
        {
            int x = random.nextInt(480);
            int y = 318 + random.nextInt(42);
            int h = 6 + random.nextInt(9);
            double t = x / 480.0;

            Color base = mix(new Color(40, 118, 58), new Color(30, 86, 104), t);
            bg.setColor(new Color(base.getRed() + 14, base.getGreen() + 22, base.getBlue() + 8));
            bg.drawLine(x, y, x + random.nextInt(5) - 2, y - h);
        }

        for (int i = 0; i < 50; i++)
        {
            int x = random.nextInt(480);
            int y = 132 + random.nextInt(220);

            if (isBlocked(x, y) && y < 250)
                continue;

            bg.setColor(new Color(255, 224, 130, 210));
            bg.fillRect(x, y, 2, 2);
        }
    }

    // ---------------------------------------------------------------
    // INVISIBLE-UNTIL-NEEDED ACTOR THAT CARRIES THE TITLE CAPTION
    // ---------------------------------------------------------------
    private static class CaptionLayer extends Actor
    {
    }
}