import greenfoot.*;

/**
 * A glowing golden portal.
 * It grows open, then keeps animating: pulsing halo, shimmering rings,
 * a swirling center, and sparks drifting off the edge.
 *
 * NEW: once it has opened, walking close shows an "E" hint. Pressing E
 * plays the golden flash and then loads World 3: Becoming Myself.
 */
public class GoldenPortal extends Actor
{
    private static final int WIDTH = 170;
    private static final int HEIGHT = 190;
    private static final int CENTER_X = WIDTH / 2;
    private static final int CENTER_Y = HEIGHT / 2;

    // SIZE OF THE PORTAL OPENING
    private static final int PORTAL_RX = 40;
    private static final int PORTAL_RY = 62;

    private static final int PARTICLE_COUNT = 24;

    // HOW CLOSE THE PLAYER MUST BE, AND WHEN THE PORTAL IS READY
    private static final double ENTER_RANGE = 70;
    private static final int READY_FRAME = 55;

    private GreenfootImage canvas = new GreenfootImage(WIDTH, HEIGHT);
    private int frame = 0;

    // SPARKS
    private double[] px = new double[PARTICLE_COUNT];
    private double[] py = new double[PARTICLE_COUNT];
    private double[] vx = new double[PARTICLE_COUNT];
    private double[] vy = new double[PARTICLE_COUNT];
    private int[] life = new int[PARTICLE_COUNT];
    private int[] maxLife = new int[PARTICLE_COUNT];

    // ENTERING THE PORTAL
    private boolean playerNear = false;
    private boolean entering = false;
    private boolean eInitialized = false;
    private boolean ePrev = false;
    private GoldenFlash flash = null;

    public GoldenPortal()
    {
        drawPortal();
    }

    public void act()
    {
        if (getWorld() == null)
            return;

        frame++;

        updateEntering();

        // THE WORLD MAY HAVE CHANGED INSIDE updateEntering()
        if (getWorld() == null)
            return;

        drawPortal();
    }

    // ---------------------------------------------------------------
    // WATCH FOR THE PLAYER AND THE E KEY
    // ---------------------------------------------------------------
    private void updateEntering()
    {
        boolean eNow = Greenfoot.isKeyDown("e");

        if (!eInitialized)
        {
            ePrev = eNow;
            eInitialized = true;
        }

        boolean ePressed = eNow && !ePrev;
        ePrev = eNow;

        // THE FLASH IS PLAYING: WAIT UNTIL THE SCREEN IS SOLID GOLD
        if (entering)
        {
            if (flash != null && flash.isFullyCovered())
            {
                entering = false;
                Greenfoot.setWorld(new BecomingMyselfWorld());
            }

            return;
        }

        playerNear = false;

        // NOT READY YET (still opening, or a puzzle/transition is running)
        if (frame < READY_FRAME || GameProgress.transitioning)
            return;

        java.util.List<Player> players = getWorld().getObjects(Player.class);

        if (players.isEmpty())
            return;

        Player player = players.get(0);

        double dx = player.getX() - getX();
        double dy = player.getY() - getY();

        playerNear = Math.sqrt(dx * dx + dy * dy) < ENTER_RANGE;

        if (playerNear && ePressed)
            startEntering();
    }

    private void startEntering()
    {
        entering = true;
        playerNear = false;

        // FREEZES THE PLAYER DURING THE FLASH
        GameProgress.transitioning = true;

        // CLEAR ANY MESSAGE SO IT DOES NOT SHOW OVER THE FLASH
        java.util.List<DialogueBox> boxes = getWorld().getObjects(DialogueBox.class);

        if (!boxes.isEmpty())
            boxes.get(0).hideMessage();

        flash = new GoldenFlash();
        getWorld().addObject(flash, 240, 180);
    }

    // ---------------------------------------------------------------
    // DRAWING
    // ---------------------------------------------------------------
    private void drawPortal()
    {
        canvas.clear();

        // THE PORTAL GROWS OPEN OVER ABOUT ONE SECOND
        double grow = Math.min(1.0, frame / 50.0);
        grow = 1.0 - (1.0 - grow) * (1.0 - grow);

        double pulse = 0.5 + 0.5 * Math.sin(frame * 0.08);

        int rx = (int) (PORTAL_RX * grow);
        int ry = (int) (PORTAL_RY * grow);

        if (rx >= 3 && ry >= 3)
        {
            drawHalo(rx, ry, pulse);
            drawRings(rx, ry);
            drawInterior(rx, ry);
            drawSwirl(rx, ry);
            drawCore(rx, ry, pulse);
        }

        if (grow > 0.5)
            updateParticles(rx, ry);

        // "E" HINT WHEN THE PLAYER IS CLOSE
        if (playerNear)
            drawKeyHint();

        setImage(canvas);
    }

    private void drawKeyHint()
    {
        int cx = CENTER_X;

        canvas.setColor(new Color(255, 250, 235, 240));
        canvas.fillRect(cx - 8, 2, 16, 16);
        canvas.setColor(new Color(220, 165, 60));
        canvas.drawRect(cx - 8, 2, 15, 15);

        canvas.setColor(new Color(90, 60, 20));
        canvas.setFont(new Font("Arial", true, false, 13));
        canvas.drawString("E", cx - 4, 15);
    }

    // SOFT GOLDEN GLOW AROUND THE PORTAL
    private void drawHalo(int rx, int ry, double pulse)
    {
        for (int i = 0; i < 10; i++)
        {
            double t = i / 9.0;

            int hx = (int) (rx * (1.0 + 0.9 * (1.0 - t)));
            int hy = (int) (ry * (1.0 + 0.4 * (1.0 - t)));

            canvas.setColor(new Color(255, 200, 60, alphaOf(14 + 6 * pulse)));
            canvas.fillOval(CENTER_X - hx, CENTER_Y - hy, hx * 2, hy * 2);
        }
    }

    // FOUR SHIMMERING GOLD RINGS
    private void drawRings(int rx, int ry)
    {
        int[] extra = {2, 7, 13, 20};

        for (int i = 0; i < extra.length; i++)
        {
            double wave = 0.5 + 0.5 * Math.sin(frame * 0.1 - i * 0.9);
            int alpha = alphaOf(110 + 140 * wave - i * 15);

            if (i == 0)
                canvas.setColor(new Color(255, 240, 150, alpha));
            else
                canvas.setColor(new Color(255, 205 - i * 12, 60, alpha));

            int ex = rx + extra[i];
            int ey = ry + extra[i];

            canvas.drawOval(CENTER_X - ex, CENTER_Y - ey, ex * 2, ey * 2);
            canvas.drawOval(CENTER_X - ex + 1, CENTER_Y - ey + 1,
                            ex * 2 - 2, ey * 2 - 2);
        }
    }

    // DEEP AMBER AT THE EDGE, BRIGHT WHITE-GOLD IN THE MIDDLE
    private void drawInterior(int rx, int ry)
    {
        int steps = 16;

        for (int k = 0; k < steps; k++)
        {
            double t = k / (double) (steps - 1);

            double shimmer = 0.05 * Math.sin(frame * 0.12 + k * 0.7);
            double tt = Math.max(0.0, Math.min(1.0, t + shimmer));

            int red = 190 + (int) (65 * tt);
            int green = 100 + (int) (152 * tt);
            int blue = 10 + (int) (215 * tt);

            int ex = (int) (rx * (1.0 - t * 0.95));
            int ey = (int) (ry * (1.0 - t * 0.95));

            if (ex < 1 || ey < 1)
                continue;

            canvas.setColor(new Color(red, green, blue));
            canvas.fillOval(CENTER_X - ex, CENTER_Y - ey, ex * 2, ey * 2);
        }
    }

    // A SLOWLY TURNING SPIRAL OF LIGHT DOTS
    private void drawSwirl(int rx, int ry)
    {
        for (int i = 0; i < 50; i++)
        {
            double f = i / 50.0;
            double angle = frame * 0.06 + f * 9.0;
            double dist = 0.1 + 0.85 * f;

            int x = CENTER_X + (int) (rx * dist * 0.9 * Math.cos(angle));
            int y = CENTER_Y + (int) (ry * dist * 0.9 * Math.sin(angle));

            canvas.setColor(new Color(255, 245, 200,
                                      alphaOf(40 + 150 * (1.0 - f))));
            canvas.fillOval(x - 1, y - 1, 3, 3);
        }
    }

    // BRIGHT GLOWING CENTER
    private void drawCore(int rx, int ry, double pulse)
    {
        int coreX = Math.max(2, (int) (rx * 0.28));
        int coreY = Math.max(2, (int) (ry * 0.28));

        for (int i = 0; i < 4; i++)
        {
            double scale = 1.0 - i * 0.22;
            int cx = Math.max(1, (int) (coreX * scale));
            int cy = Math.max(1, (int) (coreY * scale));

            canvas.setColor(new Color(255, 255, 240,
                                      alphaOf(50 + 60 * pulse)));
            canvas.fillOval(CENTER_X - cx, CENTER_Y - cy, cx * 2, cy * 2);
        }
    }

    // SPARKS THAT DRIFT UP AND AWAY FROM THE PORTAL'S EDGE
    private void updateParticles(int rx, int ry)
    {
        for (int i = 0; i < PARTICLE_COUNT; i++)
        {
            if (life[i] <= 0)
            {
                double angle = Greenfoot.getRandomNumber(360) * Math.PI / 180.0;

                px[i] = CENTER_X + Math.cos(angle) * rx * 1.05;
                py[i] = CENTER_Y + Math.sin(angle) * ry * 1.05;

                vx[i] = Math.cos(angle) * 0.25
                      + (Greenfoot.getRandomNumber(100) - 50) / 160.0;
                vy[i] = -0.2 - Greenfoot.getRandomNumber(100) / 200.0
                      + Math.sin(angle) * 0.15;

                maxLife[i] = 40 + Greenfoot.getRandomNumber(50);
                life[i] = maxLife[i];
            }
            else
            {
                px[i] += vx[i];
                py[i] += vy[i];
                life[i]--;

                int alpha = alphaOf(255.0 * life[i] / maxLife[i]);
                int size = (life[i] > maxLife[i] / 2) ? 3 : 2;

                canvas.setColor(new Color(255, 235, 140, alpha));
                canvas.fillOval((int) px[i], (int) py[i], size, size);
            }
        }
    }

    private int alphaOf(double value)
    {
        int a = (int) Math.round(value);

        if (a < 0) a = 0;
        if (a > 255) a = 255;

        return a;
    }
}