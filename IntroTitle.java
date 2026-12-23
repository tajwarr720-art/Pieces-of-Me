import greenfoot.*;
import java.util.Random;

/**
 * IntroTitle - the title, subtitle, frame and start prompt of the opening screen.
 *
 * The letters of "PIECES OF ME" are built from little square tiles (pixel
 * lettering drawn in code), so the title looks identical on every computer.
 * They drift in from scattered positions and snap together, like pieces.
 *
 * Timeline (counted in frames):
 *   0  -  45   fade in from black
 *  36  - 135   the letters fly in and land one by one (ME lands last)
 * 136+         a soft shimmer of light sweeps across the title
 * 128  - 170   ornament and subtitle fade in
 * 150  - 200   golden frame fades in
 * 172  - 212   start prompt fades in, then gently breathes
 *
 * When IntroWorld calls startLeaving() the screen glows gold, the letters
 * scatter, and everything fades to black. isFinished() then becomes true.
 *
 * This layer is the TOPMOST actor, so the fade to black covers everything.
 */
public class IntroTitle extends Actor
{
    private static final int WIDTH = 480;
    private static final int HEIGHT = 360;

    private static final String SUBTITLE_TEXT = "A journey through memory, identity, and belonging.";
    private static final String PROMPT_TEXT = "PRESS ENTER TO START";

    // TITLE LAYOUT: three words, each with its own tile size
    private static final String[] WORDS = {"PIECES", "OF", "ME"};
    private static final int[] WORD_SCALE = {6, 4, 6};
    private static final int WORD_GAP = 16;
    private static final int TITLE_BOTTOM = 120;
    private static final int LETTER_COUNT = 10;
    private static final int PAD = 10;

    // TIMING
    private static final int ASSEMBLE_START = 36;
    private static final int LETTER_FLY_TIME = 40;
    private static final int LEAVE_LENGTH = 66;

    // PROMPT PLATE
    private static final int PLATE_TOP = 281;
    private static final int PLATE_HEIGHT = 32;

    private GreenfootImage canvas = new GreenfootImage(WIDTH, HEIGHT);
    private int frame = 0;
    private int leaveFrame = 0;
    private boolean leaving = false;

    // PER-LETTER DATA
    private int[] letterX = new int[LETTER_COUNT];
    private int[] letterY = new int[LETTER_COUNT];
    private int[] letterWord = new int[LETTER_COUNT];
    private int[] startDX = new int[LETTER_COUNT];
    private int[] startDY = new int[LETTER_COUNT];
    private int[] scatterDX = new int[LETTER_COUNT];
    private int[] scatterDY = new int[LETTER_COUNT];

    private GreenfootImage[] glowOuter = new GreenfootImage[LETTER_COUNT];
    private GreenfootImage[] glowInner = new GreenfootImage[LETTER_COUNT];
    private GreenfootImage[] shadow = new GreenfootImage[LETTER_COUNT];
    private GreenfootImage[] body = new GreenfootImage[LETTER_COUNT];
    private GreenfootImage[] shine = new GreenfootImage[LETTER_COUNT];

    private int titleLeft;
    private int titleWidth;

    private GreenfootImage subtitle;
    private GreenfootImage subtitleShadow;
    private GreenfootImage promptText;
    private GreenfootImage promptShadow;
    private int plateWidth;

    public IntroTitle()
    {
        buildTitle();
        buildTexts();
        setImage(canvas);
    }

    // ---------------------------------------------------------------
    // CALLED BY IntroWorld
    // ---------------------------------------------------------------
    public void startLeaving()
    {
        if (!leaving)
        {
            leaving = true;
            leaveFrame = 0;
        }
    }

    public boolean isLeaving()
    {
        return leaving;
    }

    public boolean isFinished()
    {
        return leaving && leaveFrame >= LEAVE_LENGTH;
    }

    // ---------------------------------------------------------------
    // EVERY FRAME
    // ---------------------------------------------------------------
    public void act()
    {
        if (getWorld() == null)
            return;

        frame++;

        if (leaving)
            leaveFrame++;

        double fadeOut = leaving ? 1.0 - ramp(leaveFrame, 0, 26) : 1.0;

        canvas.clear();

        drawTitle();
        drawOrnament(fadeOut);
        drawSubtitle(fadeOut);
        drawFrame(fadeOut);
        drawPrompt(fadeOut);
        drawOverlays();

        setImage(canvas);
    }

    // ===============================================================
    // THE TITLE LETTERS
    // ===============================================================
    private void drawTitle()
    {
        double breath = 0.5 + 0.5 * Math.sin(frame * 0.06);

        int[] px = new int[LETTER_COUNT];
        int[] py = new int[LETTER_COUNT];
        double[] pa = new double[LETTER_COUNT];
        double[] extraShine = new double[LETTER_COUNT];

        // WHERE THE SHIMMER OF LIGHT IS RIGHT NOW (sweeps left to right)
        int shimmerStart = 136;
        double sweep = -1.0;

        if (frame >= shimmerStart)
            sweep = ((frame - shimmerStart) % 480) / 60.0;

        double bandX = titleLeft - 30 + sweep * (titleWidth + 60);

        for (int i = 0; i < LETTER_COUNT; i++)
        {
            int start = letterStart(i);
            double t = clamp01((frame - start) / (double) LETTER_FLY_TIME);
            double ease = 1.0 - Math.pow(1.0 - t, 3);

            double x = letterX[i] + (1.0 - ease) * startDX[i];
            double y = letterY[i] + (1.0 - ease) * startDY[i];
            double alpha = clamp01(t * 2.0);

            // WHEN LEAVING, THE PIECES DRIFT APART AND FADE
            if (leaving)
            {
                double u = clamp01((leaveFrame - 6) / 40.0);

                x += u * u * scatterDX[i];
                y += u * u * scatterDY[i];
                alpha *= (1.0 - u);
            }

            px[i] = (int) Math.round(x);
            py[i] = (int) Math.round(y);
            pa[i] = alpha;

            // A BRIEF FLASH WHEN A LETTER SNAPS INTO PLACE
            int landFrame = start + LETTER_FLY_TIME;
            double flash = 0.0;

            if (frame >= landFrame && frame < landFrame + 10)
                flash = 150.0 * (1.0 - (frame - landFrame) / 10.0);

            // THE SHIMMER BAND LIGHTS UP LETTERS IT PASSES OVER
            double center = letterX[i] + letterWidth(i) / 2.0;
            double dist = Math.abs(center - bandX);
            double shimmer = 0.0;

            if (sweep >= 0.0 && sweep <= 1.0 && dist < 34.0)
                shimmer = 190.0 * (1.0 - dist / 34.0);

            extraShine[i] = flash + shimmer;
        }

        // LAYER 1: GLOW (all letters first, so a glow never covers a neighbor)
        for (int i = 0; i < LETTER_COUNT; i++)
        {
            if (pa[i] <= 0.01) continue;

            double boost = (letterWord[i] == 2) ? 1.6 : 1.0;

            drawImg(glowOuter[i], px[i] - PAD, py[i] - PAD, (7 + 6 * breath) * boost * pa[i]);
            drawImg(glowInner[i], px[i] - PAD, py[i] - PAD, (16 + 12 * breath) * boost * pa[i]);
        }

        // LAYER 2: DROP SHADOW
        for (int i = 0; i < LETTER_COUNT; i++)
        {
            if (pa[i] <= 0.01) continue;

            drawImg(shadow[i], px[i] - PAD, py[i] - PAD, 125 * pa[i]);
        }

        // LAYER 3: THE TILES THEMSELVES
        for (int i = 0; i < LETTER_COUNT; i++)
        {
            if (pa[i] <= 0.01) continue;

            drawImg(body[i], px[i] - PAD, py[i] - PAD, 255 * pa[i]);
        }

        // LAYER 4: SHINE (landing flash + shimmer)
        for (int i = 0; i < LETTER_COUNT; i++)
        {
            if (pa[i] <= 0.01 || extraShine[i] <= 0.5) continue;

            drawImg(shine[i], px[i] - PAD, py[i] - PAD, extraShine[i] * pa[i]);
        }
    }

    // WHEN EACH LETTER STARTS TO FLY IN (M and E arrive a little later, as the finale)
    private int letterStart(int i)
    {
        return ASSEMBLE_START + i * 5 + (i >= 8 ? 12 : 0);
    }

    private int letterWidth(int i)
    {
        return 5 * WORD_SCALE[letterWord[i]];
    }

    // ===============================================================
    // ORNAMENT, SUBTITLE, FRAME, PROMPT
    // ===============================================================
    private void drawOrnament(double fadeOut)
    {
        double a = ramp(frame, 120, 160) * fadeOut;

        if (a <= 0.0)
            return;

        int y = 136;

        // TWO THIN GOLD LINES
        canvas.setColor(new Color(214, 178, 110, alphaOf(190 * a)));
        canvas.fillRect(148, y, 76, 1);
        canvas.fillRect(256, y, 76, 1);

        // END DOTS
        canvas.setColor(new Color(255, 214, 110, alphaOf(220 * a)));
        canvas.fillRect(144, y - 1, 3, 3);
        canvas.fillRect(333, y - 1, 3, 3);

        // CENTER DIAMOND
        for (int dy = -5; dy <= 5; dy++)
        {
            int hw = 5 - Math.abs(dy);
            canvas.fillRect(240 - hw, y + dy, hw * 2 + 1, 1);
        }

        canvas.setColor(new Color(10, 14, 40, alphaOf(255 * a)));

        for (int dy = -2; dy <= 2; dy++)
        {
            int hw = 2 - Math.abs(dy);
            canvas.fillRect(240 - hw, y + dy, hw * 2 + 1, 1);
        }
    }

    private void drawSubtitle(double fadeOut)
    {
        double r = ramp(frame, 128, 170);
        double a = r * fadeOut;

        if (a <= 0.0)
            return;

        // IT RISES A LITTLE AS IT FADES IN
        int y = 148 + (int) ((1.0 - r) * 6);
        int x = (WIDTH - subtitle.getWidth()) / 2;

        drawImg(subtitleShadow, x + 1, y + 1, 200 * a);
        drawImg(subtitle, x, y, 255 * a);
    }

    private void drawFrame(double fadeOut)
    {
        double a = ramp(frame, 150, 200) * fadeOut;

        if (a <= 0.0)
            return;

        // THE DOUBLE GOLD FRAME
        canvas.setColor(new Color(190, 160, 105, alphaOf(255 * a)));
        canvas.drawRect(25, 25, 430, 310);
        canvas.drawRect(31, 31, 418, 298);

        // SQUARE ORNAMENTS ON THE FOUR CORNERS
        int[] cx = {22, 452, 22, 452};
        int[] cy = {22, 22, 332, 332};

        for (int i = 0; i < 4; i++)
        {
            canvas.setColor(new Color(255, 214, 110, alphaOf(255 * a)));
            canvas.fillRect(cx[i], cy[i], 7, 7);

            canvas.setColor(new Color(10, 14, 40, alphaOf(255 * a)));
            canvas.fillRect(cx[i] + 2, cy[i] + 2, 3, 3);
        }
    }

    private void drawPrompt(double fadeOut)
    {
        double a = ramp(frame, 172, 212) * fadeOut;

        if (a <= 0.0)
            return;

        double breath = 0.5 + 0.5 * Math.sin(frame * 0.07);

        int px = (WIDTH - plateWidth) / 2;
        int py = PLATE_TOP;

        // DARK PLATE
        canvas.setColor(new Color(8, 12, 36, alphaOf(190 * a)));
        canvas.fillRect(px, py, plateWidth, PLATE_HEIGHT);

        // BREATHING GLOW AROUND THE PLATE
        for (int k = 1; k <= 4; k++)
        {
            canvas.setColor(new Color(255, 214, 110,
                                      alphaOf((22 - 4 * k) * (0.4 + 0.6 * breath) * a)));
            canvas.drawRect(px - k, py - k, plateWidth - 1 + 2 * k, PLATE_HEIGHT - 1 + 2 * k);
        }

        // DOUBLE GOLD BORDER
        canvas.setColor(new Color(255, 214, 110, alphaOf((170 + 70 * breath) * a)));
        canvas.drawRect(px, py, plateWidth - 1, PLATE_HEIGHT - 1);

        canvas.setColor(new Color(190, 150, 80, alphaOf(150 * a)));
        canvas.drawRect(px + 3, py + 3, plateWidth - 7, PLATE_HEIGHT - 7);

        // CORNER DOTS
        canvas.setColor(new Color(255, 214, 110, alphaOf(255 * a)));
        canvas.fillRect(px - 1, py - 1, 3, 3);
        canvas.fillRect(px + plateWidth - 2, py - 1, 3, 3);
        canvas.fillRect(px - 1, py + PLATE_HEIGHT - 2, 3, 3);
        canvas.fillRect(px + plateWidth - 2, py + PLATE_HEIGHT - 2, 3, 3);

        // THE TEXT
        int tx = (WIDTH - promptText.getWidth()) / 2;
        int ty = py + (PLATE_HEIGHT - promptText.getHeight()) / 2;

        drawImg(promptShadow, tx + 2, ty + 2, 200 * a);
        drawImg(promptText, tx, ty, (200 + 55 * breath) * a);
    }

    // GOLDEN FLASH WHEN LEAVING, AND THE BLACK CURTAIN (opening + closing)
    private void drawOverlays()
    {
        if (leaving)
        {
            double flash;

            if (leaveFrame <= 16)
                flash = leaveFrame / 16.0;
            else
                flash = 1.0 - ramp(leaveFrame, 16, 46);

            if (flash > 0.0)
            {
                canvas.setColor(new Color(255, 214, 110, alphaOf(110 * flash)));
                canvas.fillRect(0, 0, WIDTH, HEIGHT);
            }
        }

        double curtain = 1.0 - ramp(frame, 0, 45);

        if (leaving)
            curtain = Math.max(curtain, ramp(leaveFrame, 30, 64));

        if (curtain > 0.0)
        {
            canvas.setColor(new Color(0, 0, 0, alphaOf(255 * curtain)));
            canvas.fillRect(0, 0, WIDTH, HEIGHT);
        }
    }

    // ===============================================================
    // BUILDING THE IMAGES (done once)
    // ===============================================================
    private void buildTitle()
    {
        // TOTAL WIDTH OF THE TITLE, SO IT CAN BE PERFECTLY CENTERED
        int total = 0;

        for (int w = 0; w < WORDS.length; w++)
        {
            total += wordWidth(WORDS[w], WORD_SCALE[w]);

            if (w < WORDS.length - 1)
                total += WORD_GAP;
        }

        titleWidth = total;
        titleLeft = (WIDTH - total) / 2;

        Random random = new Random(7);
        int x = titleLeft;
        int index = 0;

        for (int w = 0; w < WORDS.length; w++)
        {
            int s = WORD_SCALE[w];

            for (int k = 0; k < WORDS[w].length(); k++)
            {
                letterX[index] = x;
                letterY[index] = TITLE_BOTTOM - 7 * s;
                letterWord[index] = w;

                // WHERE THE LETTER STARTS (far from home) AND WHERE IT DRIFTS WHEN LEAVING
                int dx = random.nextInt(221) - 110;
                int dy = random.nextInt(141) - 70;

                if (Math.abs(dx) < 40) dx += (dx < 0) ? -50 : 50;

                startDX[index] = dx;
                startDY[index] = dy;
                scatterDX[index] = random.nextInt(161) - 80;
                scatterDY[index] = random.nextInt(121) - 90;

                buildLetterImages(index, WORDS[w].charAt(k), s, w);

                x += 5 * s + s;
                index++;
            }

            x -= s;
            x += WORD_GAP;
        }
    }

    private int wordWidth(String word, int s)
    {
        return word.length() * 5 * s + (word.length() - 1) * s;
    }

    private void buildLetterImages(int index, char c, int s, int word)
    {
        String[] g = glyph(c);

        int w = 5 * s + PAD * 2;
        int h = 7 * s + PAD * 2;

        GreenfootImage outer = new GreenfootImage(w, h);
        GreenfootImage inner = new GreenfootImage(w, h);
        GreenfootImage shade = new GreenfootImage(w, h);
        GreenfootImage tiles = new GreenfootImage(w, h);
        GreenfootImage light = new GreenfootImage(w, h);

        // COLORS: PIECES = warm gold, OF = softer, ME = brightest
        Color top;
        Color bottom;

        if (word == 0)
        {
            top = new Color(250, 232, 190);
            bottom = new Color(226, 178, 98);
        }
        else if (word == 1)
        {
            top = new Color(232, 214, 176);
            bottom = new Color(196, 158, 100);
        }
        else
        {
            top = new Color(255, 246, 205);
            bottom = new Color(255, 205, 110);
        }

        Color white = new Color(255, 255, 240);
        Color dark = new Color(90, 50, 20);

        outer.setColor(new Color(255, 178, 84));
        inner.setColor(new Color(255, 214, 124));
        shade.setColor(new Color(3, 5, 20));
        light.setColor(new Color(255, 252, 236));

        int off = Math.max(2, s / 2);

        for (int row = 0; row < 7; row++)
        {
            for (int col = 0; col < 5; col++)
            {
                if (g[row].charAt(col) != '1')
                    continue;

                int x = PAD + col * s;
                int y = PAD + row * s;

                outer.fillRect(x - 5, y - 5, s + 10, s + 10);
                inner.fillRect(x - 2, y - 2, s + 4, s + 4);
                shade.fillRect(x + off, y + off, s, s);
                light.fillRect(x, y, s, s);

                Color base = mix(top, bottom, row / 6.0);

                tiles.setColor(base);
                tiles.fillRect(x, y, s, s);

                // LITTLE BEVEL: light top-left edges, dark bottom-right edges
                tiles.setColor(mix(base, white, 0.45));
                tiles.fillRect(x, y, s, 1);
                tiles.fillRect(x, y, 1, s);

                tiles.setColor(mix(base, dark, 0.45));
                tiles.fillRect(x, y + s - 1, s, 1);
                tiles.fillRect(x + s - 1, y, 1, s);
            }
        }

        glowOuter[index] = outer;
        glowInner[index] = inner;
        shadow[index] = shade;
        body[index] = tiles;
        shine[index] = light;
    }

    private void buildTexts()
    {
        Color clear = new Color(0, 0, 0, 0);

        subtitle = new GreenfootImage(SUBTITLE_TEXT, 15, new Color(236, 226, 204), clear);
        subtitleShadow = new GreenfootImage(SUBTITLE_TEXT, 15, new Color(6, 8, 26), clear);

        promptText = buildPixelText(PROMPT_TEXT, 2, new Color(255, 226, 140));
        promptShadow = buildPixelText(PROMPT_TEXT, 2, new Color(6, 8, 26));

        plateWidth = promptText.getWidth() + 48;
    }

    // ---------------------------------------------------------------
    // PIXEL TEXT (5 x 7 tiles per letter)
    // ---------------------------------------------------------------
    private GreenfootImage buildPixelText(String text, int s, Color color)
    {
        GreenfootImage img = new GreenfootImage(pixelTextWidth(text, s), 7 * s);
        img.setColor(color);

        int cursor = 0;

        for (int i = 0; i < text.length(); i++)
        {
            char c = text.charAt(i);

            if (c == ' ')
            {
                cursor += 4 * s;
                continue;
            }

            String[] g = glyph(c);

            for (int row = 0; row < 7; row++)
            {
                for (int col = 0; col < 5; col++)
                {
                    if (g[row].charAt(col) == '1')
                        img.fillRect(cursor + col * s, row * s, s, s);
                }
            }

            cursor += 6 * s;
        }

        return img;
    }

    private int pixelTextWidth(String text, int s)
    {
        int cursor = 0;

        for (int i = 0; i < text.length(); i++)
            cursor += (text.charAt(i) == ' ') ? 4 * s : 6 * s;

        return cursor - s;
    }

    // THE LETTER SHAPES: 1 = a filled tile, 0 = empty
    private String[] glyph(char c)
    {
        switch (c)
        {
            case 'A': return new String[] {"01110", "10001", "10001", "11111", "10001", "10001", "10001"};
            case 'C': return new String[] {"01110", "10001", "10000", "10000", "10000", "10001", "01110"};
            case 'E': return new String[] {"11111", "10000", "10000", "11110", "10000", "10000", "11111"};
            case 'F': return new String[] {"11111", "10000", "10000", "11110", "10000", "10000", "10000"};
            case 'I': return new String[] {"11111", "00100", "00100", "00100", "00100", "00100", "11111"};
            case 'M': return new String[] {"10001", "11011", "10101", "10101", "10001", "10001", "10001"};
            case 'N': return new String[] {"10001", "11001", "10101", "10011", "10001", "10001", "10001"};
            case 'O': return new String[] {"01110", "10001", "10001", "10001", "10001", "10001", "01110"};
            case 'P': return new String[] {"11110", "10001", "10001", "11110", "10000", "10000", "10000"};
            case 'R': return new String[] {"11110", "10001", "10001", "11110", "10100", "10010", "10001"};
            case 'S': return new String[] {"01111", "10000", "10000", "01110", "00001", "00001", "11110"};
            case 'T': return new String[] {"11111", "00100", "00100", "00100", "00100", "00100", "00100"};
        }

        return new String[] {"00000", "00000", "00000", "00000", "00000", "00000", "00000"};
    }

    // ===============================================================
    // HELPERS
    // ===============================================================

    // DRAW AN IMAGE WITH A GIVEN OPACITY (0 - 255)
    private void drawImg(GreenfootImage img, int x, int y, double alpha)
    {
        int a = alphaOf(alpha);

        if (a <= 0)
            return;

        img.setTransparency(a);
        canvas.drawImage(img, x, y);
    }

    // 0 BEFORE "from", 1 AFTER "to", SMOOTHLY IN BETWEEN
    private double ramp(double value, double from, double to)
    {
        return clamp01((value - from) / (to - from));
    }

    private double clamp01(double v)
    {
        if (v < 0) return 0;
        if (v > 1) return 1;
        return v;
    }

    // KEEPS EVERY ALPHA VALUE LEGAL (0 - 255)
    private int alphaOf(double value)
    {
        int a = (int) Math.round(value);

        if (a < 0) a = 0;
        if (a > 255) a = 255;

        return a;
    }

    private Color mix(Color a, Color b, double t)
    {
        t = clamp01(t);

        int r = (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t);

        return new Color(r, g, bl);
    }
}