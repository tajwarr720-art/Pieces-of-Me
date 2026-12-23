import greenfoot.*;

/**
 * A full-screen transparent layer that draws glowing threads of light
 * between memories that are connected to each other.
 *
 * When the player replays a memory, BecomingMyselfWorld tells this layer
 * which memory it is (setSource). The layer then:
 *   - glows around that memory's bubble,
 *   - glows around every connected memory the player actually collected,
 *   - draws a golden thread to each one, with a small label that says WHY
 *     they are connected (Football, Faith, Learning, ...).
 *
 * When the memory ends, the threads fade away (clearSource).
 *
 * It only DRAWS. It never changes GameProgress or any memory flag.
 */
public class MemoryThreads extends Actor
{
    private static final int WIDTH = 480;
    private static final int HEIGHT = 360;

    // THE CONNECTIONS. Memory numbers match MemoryBubble:
    //   0 BD_TV, 1 BD_STICKERS, 2 BD_BOOK, 3 BD_PRAYER, 4 BD_SOCCER,
    //   5 AM_TV, 6 AM_COMPUTER, 7 AM_COMIC, 8 AM_MOSQUE, 9 AM_PCTI
    //
    // If two memories share more than one group, the FIRST group listed
    // here is the one that names the thread.
    private static final String[] GROUP_NAMES = {
        "Football",
        "Interests",
        "Faith",
        "Creating worlds",
        "Learning"
    };

    private static final int[][] GROUPS = {
        {0, 4, 5},      // Football: Brazil vs Colombia, soccer, Argentina
        {0, 1, 4, 5},   // Interests: stickers + the football memories
        {2, 3, 8},      // Faith: green book, prayer mat, mosque
        {6, 7},         // Creating worlds: Roblox, comic books
        {2, 9}          // Learning: green book, PCTI
    };

    private MemoryBubble[] bubbles;
    private GreenfootImage canvas = new GreenfootImage(WIDTH, HEIGHT);
    private int frame = 0;

    private int sourceId = -1;      // memory being replayed right now (-1 = none)
    private int shownId = -1;       // memory the threads are drawn from (kept while fading out)
    private double strength = 0.0;  // 0 = invisible, 1 = fully shown

    public MemoryThreads(MemoryBubble[] bubbles)
    {
        this.bubbles = bubbles;
        setImage(canvas);
    }

    // CALLED BY THE WORLD WHEN A MEMORY STARTS
    public void setSource(int memoryId)
    {
        sourceId = memoryId;
        shownId = memoryId;
    }

    // CALLED BY THE WORLD WHEN A MEMORY ENDS
    public void clearSource()
    {
        sourceId = -1;
    }

    public void act()
    {
        if (getWorld() == null)
            return;

        frame++;

        if (sourceId >= 0)
            strength = Math.min(1.0, strength + 0.05);
        else
            strength = Math.max(0.0, strength - 0.04);

        canvas.clear();

        if (strength <= 0.0)
        {
            shownId = -1;
            setImage(canvas);
            return;
        }

        MemoryBubble from = bubbleAt(shownId);

        if (from != null)
        {
            drawGlow(from, 1.0);

            // GLOWS AND THREADS FIRST, LABELS LAST (so text is never covered)
            for (int target = 0; target < MemoryBubble.MEMORY_COUNT; target++)
            {
                if (target == shownId)
                    continue;

                MemoryBubble to = bubbleAt(target);
                int group = sharedGroup(shownId, target);

                if (to == null || group < 0)
                    continue;

                drawGlow(to, 0.8);
                drawThread(from, to);
            }

            for (int target = 0; target < MemoryBubble.MEMORY_COUNT; target++)
            {
                if (target == shownId)
                    continue;

                MemoryBubble to = bubbleAt(target);
                int group = sharedGroup(shownId, target);

                if (to == null || group < 0)
                    continue;

                drawLabel(from, to, GROUP_NAMES[group]);
            }
        }

        setImage(canvas);
    }

    // ---------------------------------------------------------------
    // HELPERS
    // ---------------------------------------------------------------

    // THE BUBBLE FOR A MEMORY, OR null IF THE PLAYER NEVER COLLECTED IT
    private MemoryBubble bubbleAt(int id)
    {
        if (id < 0 || id >= bubbles.length)
            return null;

        if (bubbles[id] == null || bubbles[id].getWorld() == null)
            return null;

        return bubbles[id];
    }

    // INDEX OF THE FIRST GROUP THAT CONTAINS BOTH MEMORIES, OR -1
    private int sharedGroup(int a, int b)
    {
        for (int g = 0; g < GROUPS.length; g++)
        {
            if (contains(GROUPS[g], a) && contains(GROUPS[g], b))
                return g;
        }

        return -1;
    }

    private boolean contains(int[] list, int value)
    {
        for (int i = 0; i < list.length; i++)
        {
            if (list[i] == value)
                return true;
        }

        return false;
    }

    // POINT ALONG A GENTLE ARC BETWEEN TWO BUBBLES (t goes from 0 to 1)
    private int[] arcPoint(MemoryBubble from, MemoryBubble to, double t)
    {
        int x0 = from.getX();
        int y0 = from.getY() + 6;     // the orb sits a little below the center
        int x1 = to.getX();
        int y1 = to.getY() + 6;

        double dx = x1 - x0;
        double dy = y1 - y0;
        double dist = Math.sqrt(dx * dx + dy * dy);
        double arc = 10 + dist * 0.12;

        int x = (int) (x0 + dx * t);
        int y = (int) (y0 + dy * t - Math.sin(Math.PI * t) * arc);

        return new int[] {x, y};
    }

    // SOFT PULSING HALO AROUND A BUBBLE
    private void drawGlow(MemoryBubble bubble, double amount)
    {
        int cx = bubble.getX();
        int cy = bubble.getY() + 6;

        double pulse = 0.5 + 0.5 * Math.sin(frame * 0.1);

        for (int i = 0; i < 4; i++)
        {
            int r = 34 - i * 6 + (int) (3 * pulse);

            canvas.setColor(new Color(255, 214, 110,
                alphaOf((14 + 8 * pulse) * amount * strength)));
            canvas.fillOval(cx - r, cy - r, r * 2, r * 2);
        }
    }

    // THE GOLDEN THREAD, WITH SMALL LIGHTS TRAVELLING ALONG IT
    private void drawThread(MemoryBubble from, MemoryBubble to)
    {
        int steps = 30;
        int[] prev = arcPoint(from, to, 0.0);

        for (int i = 1; i <= steps; i++)
        {
            int[] p = arcPoint(from, to, i / (double) steps);

            // SOFT OUTER GLOW
            canvas.setColor(new Color(255, 205, 90, alphaOf(60 * strength)));
            canvas.drawLine(prev[0], prev[1] - 1, p[0], p[1] - 1);
            canvas.drawLine(prev[0], prev[1] + 1, p[0], p[1] + 1);

            // BRIGHT CORE
            canvas.setColor(new Color(255, 240, 180, alphaOf(215 * strength)));
            canvas.drawLine(prev[0], prev[1], p[0], p[1]);

            prev = p;
        }

        // THREE LIGHTS SLIDING FROM THE REPLAYED MEMORY TO THE CONNECTED ONE
        for (int k = 0; k < 3; k++)
        {
            double t = (frame * 0.012 + k / 3.0) % 1.0;
            int[] p = arcPoint(from, to, t);

            canvas.setColor(new Color(255, 235, 150, alphaOf(70 * strength)));
            canvas.fillOval(p[0] - 4, p[1] - 4, 9, 9);

            canvas.setColor(new Color(255, 252, 225, alphaOf(255 * strength)));
            canvas.fillOval(p[0] - 1, p[1] - 1, 3, 3);
        }
    }

    // SMALL LABEL IN THE MIDDLE OF A THREAD SAYING WHY THEY ARE CONNECTED
    private void drawLabel(MemoryBubble from, MemoryBubble to, String text)
    {
        int[] mid = arcPoint(from, to, 0.5);

        int w = text.length() * 6 + 12;
        int left = mid[0] - w / 2;
        int top = mid[1] - 8;

        canvas.setColor(new Color(10, 14, 40, alphaOf(205 * strength)));
        canvas.fillRect(left, top, w, 14);

        canvas.setColor(new Color(255, 214, 110, alphaOf(230 * strength)));
        canvas.drawRect(left, top, w - 1, 13);

        canvas.setFont(new Font("Arial", false, false, 11));
        canvas.setColor(new Color(255, 238, 180, alphaOf(255 * strength)));
        canvas.drawString(text, left + 6, top + 11);
    }

    private int alphaOf(double value)
    {
        int a = (int) Math.round(value);

        if (a < 0) a = 0;
        if (a > 255) a = 255;

        return a;
    }
}