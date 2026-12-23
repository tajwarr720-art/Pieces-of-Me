import greenfoot.*;

/**
 * IntroWorld - the opening title screen of "Pieces of Me".
 *
 * "Two halves, one sky": emerald hills (Bangladesh) on the left, teal-blue
 * hills (America) on the right, meeting under one twilight sky.
 *
 * This class only draws the STILL scenery (sky, hills, glow, vignette) once,
 * and listens for ENTER. Everything that moves is done by two helper actors:
 *   - IntroAtmosphere : twinkling stars, the ten drifting memory orbs, golden dust
 *   - IntroTitle      : the title, subtitle, frame, start prompt and the fade in/out
 *
 * Pressing ENTER starts the transition. When it finishes, the game starts
 * with new MyWorld(), exactly like before.
 */
public class IntroWorld extends World
{
    private static final int WIDTH = 480;
    private static final int HEIGHT = 360;

    private IntroTitle title;
    private boolean enterWasDown;
    private boolean launching = false;
    private int frame = 0;

    public IntroWorld()
    {
        // MATCH THE ORIGINAL GAME SCREEN SIZE
        super(480, 360, 1);

        setBackground(drawScenery());

        addObject(new IntroAtmosphere(), WIDTH / 2, HEIGHT / 2);

        title = new IntroTitle();
        addObject(title, WIDTH / 2, HEIGHT / 2);

        // THE TITLE LAYER IS PAINTED ON TOP OF THE ATMOSPHERE
        setPaintOrder(IntroTitle.class, IntroAtmosphere.class);

        // IF ENTER IS ALREADY HELD DOWN WHEN THIS SCREEN OPENS, WAIT FOR A NEW PRESS
        enterWasDown = Greenfoot.isKeyDown("enter");
    }

    // =====================================
    // WAIT FOR ENTER, THEN HAND OVER TO THE GAME
    // =====================================

    public void act()
    {
        // START THE BACKGROUND SOUNDTRACK (does nothing if it is already playing)
        BackgroundMusic.start();

        frame++;

        boolean enterDown = Greenfoot.isKeyDown("enter");

        if (enterDown && !enterWasDown && frame > 8 && !title.isLeaving())
        {
            title.startLeaving();
        }

        enterWasDown = enterDown;

        // THE TITLE LAYER SAYS WHEN THE FADE-OUT IS COMPLETE
        if (title.isFinished() && !launching)
        {
            launching = true;
            Greenfoot.setWorld(new MyWorld());
        }
    }

    // =====================================
    // THE STILL SCENERY (drawn once)
    // =====================================

    private GreenfootImage drawScenery()
    {
        GreenfootImage bg = new GreenfootImage(WIDTH, HEIGHT);

        drawSky(bg);
        drawHorizonGlow(bg);
        drawHills(bg);
        drawGroundShade(bg);
        drawVignette(bg);

        return bg;
    }

    // TWILIGHT SKY: DEEP INDIGO -> VIOLET -> WARM AMBER (same family as Becoming Myself)
    private void drawSky(GreenfootImage bg)
    {
        Color top = new Color(9, 13, 40);
        Color mid = new Color(54, 38, 102);
        Color warm = new Color(226, 138, 96);

        int horizon = 250;

        for (int y = 0; y < horizon; y += 2)
        {
            double t = y / (double) horizon;

            Color c = (t < 0.55) ? mix(top, mid, t / 0.55)
                                 : mix(mid, warm, (t - 0.55) / 0.45);

            bg.setColor(c);
            bg.fillRect(0, y, WIDTH, 2);
        }

        bg.setColor(warm);
        bg.fillRect(0, horizon, WIDTH, HEIGHT - horizon);
    }

    // SOFT GOLDEN LIGHT WHERE THE TWO SIDES MEET
    private void drawHorizonGlow(GreenfootImage bg)
    {
        for (int i = 0; i < 26; i++)
        {
            double t = i / 25.0;
            int rx = (int) (230 * (1.0 - t * 0.85));
            int ry = (int) (rx * 0.38);

            bg.setColor(new Color(255, 196, 104, 4));
            bg.fillOval(240 - rx, 250 - ry, rx * 2, ry * 2);
        }
    }

    private void drawHills(GreenfootImage bg)
    {
        // FAR HILLS (hazy, a little lighter)
        drawHillLayer(bg, 236,
                      10, 0.018, 0.4,
                      5, 0.047, 1.3,
                      16,
                      new Color(38, 126, 84), new Color(48, 98, 156),
                      0.14, true);

        // NEAR HILLS (darker, closer)
        drawHillLayer(bg, 290,
                      12, 0.013, 2.0,
                      5, 0.031, 0.2,
                      10,
                      new Color(20, 82, 56), new Color(24, 58, 104),
                      0.0, false);
    }

    // ONE LAYER OF HILLS. GREEN ON THE LEFT, BLUE ON THE RIGHT,
    // WITH A LOW VALLEY IN THE MIDDLE SO THE GOLDEN GLOW SHOWS THROUGH.
    private void drawHillLayer(GreenfootImage bg, int baseY,
                               double amp1, double freq1, double phase1,
                               double amp2, double freq2, double phase2,
                               double valleyDepth,
                               Color leftColor, Color rightColor,
                               double haze, boolean rimLight)
    {
        Color hazeColor = new Color(130, 84, 122);

        for (int x = 0; x < WIDTH; x++)
        {
            double y = baseY
                     + amp1 * Math.sin(x * freq1 + phase1)
                     + amp2 * Math.sin(x * freq2 + phase2);

            double dv = (x - 240) / 80.0;
            y += valleyDepth * Math.exp(-dv * dv);

            int top = (int) y;

            double side = smooth((x - 170) / 140.0);
            Color c = mix(mix(leftColor, rightColor, side), hazeColor, haze);

            bg.setColor(c);
            bg.fillRect(x, top, 1, HEIGHT - top);

            if (rimLight)
            {
                bg.setColor(new Color(255, 205, 130, 70));
                bg.fillRect(x, top, 1, 1);
            }
        }
    }

    // THE GROUND GETS DARKER TOWARD THE BOTTOM (keeps the start prompt readable)
    private void drawGroundShade(GreenfootImage bg)
    {
        for (int y = 250; y < HEIGHT; y++)
        {
            double t = (y - 250) / (double) (HEIGHT - 250);

            bg.setColor(new Color(4, 6, 20, (int) (135 * t)));
            bg.fillRect(0, y, WIDTH, 1);
        }
    }

    // DARKENED EDGES, LIKE A CAMERA LENS
    private void drawVignette(GreenfootImage bg)
    {
        for (int i = 0; i < 44; i++)
        {
            double t = 1.0 - i / 44.0;
            int alpha = (int) (110 * t * t);

            bg.setColor(new Color(2, 3, 14, alpha));
            bg.drawRect(i, i, WIDTH - 1 - 2 * i, HEIGHT - 1 - 2 * i);
        }
    }

    // =====================================
    // SMALL HELPERS
    // =====================================

    private double smooth(double t)
    {
        if (t < 0) t = 0;
        if (t > 1) t = 1;

        return t * t * (3 - 2 * t);
    }

    private Color mix(Color a, Color b, double t)
    {
        if (t < 0) t = 0;
        if (t > 1) t = 1;

        int r = (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t);

        return new Color(r, g, bl);
    }
}