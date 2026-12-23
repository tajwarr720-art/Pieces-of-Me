import greenfoot.*;

/**
 * A glowing memory bubble that floats beside the Memory Tree.
 *
 * Each bubble stands for one memory the player already collected in the
 * Bangladesh or America worlds. It does not collect anything new.
 *
 * The world (BecomingMyselfWorld) decides which bubble is close enough to
 * use, calls setHighlighted(), and runs the dialogue. This class only knows:
 *   - which memory it represents,
 *   - whether that memory was collected (isCollected),
 *   - the dialogue for that memory (getPages),
 *   - how to draw itself.
 */
public class MemoryBubble extends Actor
{
    // BANGLADESH MEMORIES (0 - 4)
    public static final int BD_TV = 0;
    public static final int BD_STICKERS = 1;
    public static final int BD_BOOK = 2;
    public static final int BD_PRAYER = 3;
    public static final int BD_SOCCER = 4;

    // AMERICA MEMORIES (5 - 9)
    public static final int AM_TV = 5;
    public static final int AM_COMPUTER = 6;
    public static final int AM_COMIC = 7;
    public static final int AM_MOSQUE = 8;
    public static final int AM_PCTI = 9;

    public static final int MEMORY_COUNT = 10;

    // WHERE EACH BUBBLE FLOATS (world coordinates).
    // Bangladesh bubbles are on the left of the tree, America on the right.
    private static final int[] SLOT_X = {152, 116, 150, 112, 150, 328, 364, 330, 368, 330};
    private static final int[] SLOT_Y = {132, 160, 190, 222, 250, 132, 160, 190, 222, 250};

    public static int getSlotX(int memoryId) { return SLOT_X[memoryId]; }
    public static int getSlotY(int memoryId) { return SLOT_Y[memoryId]; }

    private static final int SIZE = 84;

    private int memoryId;
    private int baseX;
    private int baseY;
    private int frame = 0;
    private double phase;

    private boolean highlighted = false;
    private boolean active = false;

    private GreenfootImage canvas = new GreenfootImage(SIZE, SIZE);

    public MemoryBubble(int memoryId)
    {
        this.memoryId = memoryId;
        this.phase = memoryId * 1.3;
        draw();
    }

    // REMEMBER WHERE THE WORLD PLACED THIS BUBBLE
    protected void addedToWorld(World world)
    {
        baseX = getX();
        baseY = getY();
    }

    public int getMemoryId()
    {
        return memoryId;
    }

    public void setHighlighted(boolean value)
    {
        highlighted = value;
    }

    public void setActive(boolean value)
    {
        active = value;
    }

    public void act()
    {
        frame++;

        // GENTLE FLOATING
        int bob = (int) Math.round(3 * Math.sin(frame * 0.05 + phase));
        int drift = (int) Math.round(2 * Math.cos(frame * 0.037 + phase * 1.7));
        setLocation(baseX + drift, baseY + bob);

        draw();
    }

    private void draw()
    {
        canvas.clear();

        boolean bangladesh = memoryId < 5;

        // GREEN-GOLD FOR BANGLADESH, BLUE-GOLD FOR AMERICA
        Color glow = bangladesh ? new Color(90, 225, 130) : new Color(100, 160, 255);
        Color body = bangladesh ? new Color(120, 235, 150) : new Color(130, 185, 255);
        Color core = bangladesh ? new Color(215, 255, 200) : new Color(220, 238, 255);

        double pulse = 0.5 + 0.5 * Math.sin(frame * 0.1 + phase);
        double boost = active ? 1.0 : (highlighted ? 0.6 + 0.4 * pulse : 0.0);

        int cx = SIZE / 2;
        int cy = SIZE / 2 + 6;
        int radius = 11 + (int) (4 * boost);

        // SOFT HALO
        for (int i = 0; i < 8; i++)
        {
            double t = i / 7.0;
            int hr = (int) ((radius + 18) * (1.0 - t * 0.7));

            canvas.setColor(new Color(glow.getRed(), glow.getGreen(), glow.getBlue(),
                                      alphaOf(8 + 10 * boost + 4 * pulse)));
            canvas.fillOval(cx - hr, cy - hr, hr * 2, hr * 2);
        }

        // THE ORB
        canvas.setColor(new Color(body.getRed(), body.getGreen(), body.getBlue(), 235));
        canvas.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

        int inner = radius - 4;
        canvas.setColor(new Color(core.getRed(), core.getGreen(), core.getBlue(), 200));
        canvas.fillOval(cx - inner, cy - inner, inner * 2, inner * 2);

        canvas.setColor(new Color(255, 255, 255, 230));
        canvas.fillOval(cx - radius / 2 - 1, cy - radius / 2 - 2, 5, 4);

        // GOLD RIM
        canvas.setColor(new Color(255, 214, 110, alphaOf(170 + 70 * boost)));
        canvas.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);

        // THREE TINY GOLD SPARKS ORBITING THE BUBBLE
        for (int k = 0; k < 3; k++)
        {
            double angle = frame * 0.04 + k * 2.1 + phase;
            int sx = cx + (int) (Math.cos(angle) * (radius + 7));
            int sy = cy + (int) (Math.sin(angle) * (radius + 7));

            canvas.setColor(new Color(255, 235, 150, 210));
            canvas.fillOval(sx - 1, sy - 1, 3, 3);
        }

        // "E" KEY HINT WHEN THE PLAYER IS CLOSE
        if (highlighted && !active)
        {
            canvas.setColor(new Color(255, 250, 235, 240));
            canvas.fillRect(cx - 8, 1, 16, 16);
            canvas.setColor(new Color(220, 165, 60));
            canvas.drawRect(cx - 8, 1, 15, 15);

            canvas.setColor(new Color(90, 60, 20));
            canvas.setFont(new Font("Arial", true, false, 13));
            canvas.drawString("E", cx - 4, 14);
        }

        setImage(canvas);
    }

    private int alphaOf(double value)
    {
        int a = (int) Math.round(value);

        if (a < 0) a = 0;
        if (a > 255) a = 255;

        return a;
    }

    // ---------------------------------------------------------------
    // WAS THIS MEMORY COLLECTED IN AN EARLIER WORLD?
    // These are the real flags from GameProgress.
    // ---------------------------------------------------------------
    public static boolean isCollected(int memoryId)
    {
        switch (memoryId)
        {
            case BD_TV:       return GameProgress.tvMemoryCollected;
            case BD_STICKERS: return GameProgress.carStickersMemoryCollected;
            case BD_BOOK:     return GameProgress.bookMemoryCollected;
            case BD_PRAYER:   return GameProgress.prayerMatMemoryCollected;
            case BD_SOCCER:   return GameProgress.soccerBallMemoryCollected;

            case AM_TV:       return GameProgress.americaTVMemoryCollected;
            case AM_COMPUTER: return GameProgress.americaComputerMemoryCollected;
            case AM_COMIC:    return GameProgress.americaComicBookMemoryCollected;
            case AM_MOSQUE:   return GameProgress.americaMosqueMemoryCollected;
            case AM_PCTI:     return GameProgress.americaPCTIMemoryCollected;
        }

        return false;
    }

    // ---------------------------------------------------------------
    // DIALOGUE FOR EACH MEMORY: pages of {line 1, line 2}.
    //
    // Keep each line under about 46 characters so it fits the dialogue box.
    // Each memory says what it was and how it shaped who I am today.
    // ---------------------------------------------------------------
    public static String[][] getPages(int memoryId)
    {
        switch (memoryId)
        {
            case BD_TV:
                return new String[][] {
                    {"Brazil vs Colombia on the television.",
                     "One of my earliest football memories."},
                    {"That's where my interest in football began.",
                     "It has stayed with me ever since."}
                };

            case BD_STICKERS:
                return new String[][] {
                    {"Colorful stickers on the car.",
                     "A small detail, but I remember it."},
                    {"Not every memory is a big one.",
                     "Small details are part of who I am too."}
                };

            case BD_BOOK:
                return new String[][] {
                    {"The green book on my desk.",
                     "I learned to read the Quran here."},
                    {"My Imam teacher taught me, lesson by lesson.",
                     "That's where I learned how to study."}
                };

            case BD_PRAYER:
                return new String[][] {
                    {"My prayer mat, in my room in Bangladesh.",
                     "Prayer was part of my daily life."},
                    {"It taught me to stop and make time for it.",
                     "That discipline is part of who I am today."}
                };

            case BD_SOCCER:
                return new String[][] {
                    {"Kicking the ball toward the goal.",
                     "Watching football was one thing."},
                    {"Playing it myself was another.",
                     "That's when it became more than watching."}
                };

            case AM_TV:
                return new String[][] {
                    {"Argentina, 2022. Messi lifting the trophy.",
                     "Football was still part of my life."},
                    {"My interest in football came with me",
                     "and followed me here."}
                };

            case AM_COMPUTER:
                return new String[][] {
                    {"Roblox. I explored virtual worlds.",
                     "It got me imagining what else could exist."},
                    {"Some adventures were shared; others were mine.",
                     "It's part of why I like creating things."}
                };

            case AM_COMIC:
                return new String[][] {
                    {"I grew up getting lost in comic books.",
                     "Now, I'm creating worlds of my own."},
                    {"Spider-Man and Batman filled my imagination.",
                     "Now I use that imagination to make things."}
                };

            case AM_MOSQUE:
                return new String[][] {
                    {"Praying at the mosque.",
                     "It's part of my life in America too."},
                    {"My faith is something I carry with me.",
                     "It's a constant part of who I am."}
                };

            case AM_PCTI:
                return new String[][] {
                    {"Passaic County Technical Institute.",
                     "A big step in my education."},
                    {"PCTI helped me grow and look ahead.",
                     "It's part of the person I'm becoming."}
                };
        }

        return new String[][] { {"A memory.", ""} };
    }
}