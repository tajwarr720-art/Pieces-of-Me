
import greenfoot.*;

public class ComicBookMemory extends Actor
{
    private boolean animating = false;
    private int frame = 0;

    private final int TOTAL_FRAMES = 380;

    public ComicBookMemory()
    {
        setImage(new GreenfootImage(1, 1));
    }

    public boolean isAnimating()
    {
        return animating;
    }

    public void startAnimation()
    {
        if (animating)
            return;

        animating = true;
        frame = 0;

        setLocation(240, 175);
    }

    public void act()
    {
        if (!animating)
            return;

        frame++;

        drawAnimation();

        if (frame >= TOTAL_FRAMES)
            finishAnimation();
    }

    private void drawAnimation()
    {
        GreenfootImage image = new GreenfootImage(320, 230);

        image.setColor(new Color(8, 12, 30, 235));
        image.fill();

        image.setColor(new Color(65, 145, 230));
        image.drawRect(2, 2, 315, 225);

        if (frame <= 50)
        {
            int rise = frame * 2;
            drawBook(image, 127, 155 - rise, false);
        }
        else if (frame <= 90)
        {
            int bob = (frame / 5) % 2 == 0 ? 0 : 4;
            drawBook(image, 127, 50 + bob, false);
        }
        else if (frame <= 125)
        {
            drawBook(image, 127, 50, true);

            image.setColor(new Color(55, 140, 255, 120));
            image.fillRect(155, 90, 10, 65);
        }
        else if (frame <= 340)
        {
            drawProjection(image);
        }
        else
        {
            drawBook(image, 127, 50, false);

            image.setColor(new Color(70, 150, 255, 100));
            image.drawRect(85, 75, 150, 115);
        }

        setImage(image);
    }

    private void drawBook(GreenfootImage image,
                          int x, int y, boolean open)
    {
        if (!open)
        {
            image.setColor(new Color(25, 65, 145));
            image.fillRect(x, y, 65, 48);

            image.setColor(Color.WHITE);
            image.drawRect(x, y, 65, 48);

            image.setColor(new Color(245, 205, 70));
            image.fillRect(x + 8, y + 7, 49, 3);

            image.setColor(Color.WHITE);
            image.setFont(new Font("Arial", true, false, 10));
            image.drawString("COMICS", x + 12, y + 23);

            image.setColor(new Color(230, 80, 60));
            image.fillRect(x + 25, y + 29, 15, 12);
        }
        else
        {
            image.setColor(new Color(245, 235, 195));
            image.fillRect(x, y, 32, 48);
            image.fillRect(x + 33, y, 32, 48);

            image.setColor(new Color(80, 55, 35));
            image.drawRect(x, y, 32, 48);
            image.drawRect(x + 33, y, 32, 48);

            image.setColor(new Color(50, 110, 190));
            image.fillRect(x + 5, y + 8, 22, 20);
            image.fillRect(x + 38, y + 8, 22, 20);

            image.setColor(Color.BLACK);
            image.drawLine(x + 32, y, x + 32, y + 48);
        }
    }

    private void drawProjection(GreenfootImage image)
    {
        drawBook(image, 127, 8, true);

        // PROJECTOR GLOW
        image.setColor(new Color(35, 115, 255, 65));
        image.fillRect(55, 65, 210, 145);

        // BLUE SCREEN
        image.setColor(new Color(25, 85, 180));
        image.fillRect(65, 70, 190, 140);

        image.setColor(new Color(170, 220, 255));
        image.drawRect(65, 70, 190, 140);

        // COMIC BACKGROUND
        image.setColor(new Color(245, 230, 180));
        image.fillRect(72, 77, 176, 126);

        image.setColor(Color.BLACK);
        image.setFont(new Font("Arial", true, false, 12));
        image.drawString("SPIDER-MAN", 126, 92);

        // CITY SKYLINE
        drawCity(image);

        // BUILDINGS
        image.setColor(new Color(40, 50, 85));
        image.fillRect(75, 145, 50, 57);
        image.fillRect(190, 115, 54, 87);

        // WINDOWS
        image.setColor(new Color(255, 215, 105));

        for (int y = 153; y < 195; y += 12)
        {
            for (int x = 82; x < 118; x += 12)
                image.fillRect(x, y, 5, 6);

            for (int x = 198; x < 238; x += 12)
                image.fillRect(x, y, 5, 6);
        }

        // WEB SWING ANIMATION
        int progress = frame - 125;

        int spiderX;
        int spiderY;

        if (progress < 75)
        {
            // Swings from the left side.
            spiderX = 105 + progress;
            spiderY = 110 + (progress / 5) % 3 * 5;
        }
        else if (progress < 145)
        {
            // Moves upward toward the right building.
            int p = progress - 75;
            spiderX = 180 + p / 3;
            spiderY = 125 - p / 2;
        }
        else if (progress < 190)
        {
            // Descends toward the rooftop.
            int p = progress - 145;
            spiderX = 203 + p / 5;
            spiderY = 90 + p;
        }
        else
        {
            // Stands on the rooftop.
            spiderX = 212;
            spiderY = 132;
        }

        // Draw web line during the swing.
        if (progress < 190)
        {
            image.setColor(Color.WHITE);

            int anchorX = 215;
            int anchorY = 78;

            image.drawLine(anchorX, anchorY,
                           spiderX + 7, spiderY + 5);
        }

        drawSpiderMan(image, spiderX, spiderY, progress);

        // COMIC EFFECTS
        image.setColor(new Color(245, 185, 35));
        image.fillRect(84, 100, 5, 5);
        image.fillRect(232, 105, 5, 5);

        if (progress > 190)
        {
            image.setColor(Color.WHITE);
            image.setFont(new Font("Arial", true, false, 11));
            image.drawString("THWIP!", 142, 125);
        }
    }

    private void drawCity(GreenfootImage image)
    {
        image.setColor(new Color(70, 95, 145));

        image.fillRect(77, 110, 38, 38);
        image.fillRect(118, 125, 38, 25);
        image.fillRect(157, 105, 27, 45);
        image.fillRect(217, 115, 27, 35);

        image.setColor(new Color(255, 220, 120));

        for (int x = 83; x < 110; x += 12)
        {
            image.fillRect(x, 119, 5, 5);
            image.fillRect(x, 133, 5, 5);
        }

        image.fillRect(165, 115, 5, 5);
        image.fillRect(165, 130, 5, 5);
    }

    private void drawSpiderMan(GreenfootImage image,
                               int x, int y, int progress)
    {
        // RED MASK
        image.setColor(new Color(195, 35, 45));
        image.fillOval(x, y, 16, 16);

        // WHITE EYES
        image.setColor(Color.WHITE);
        image.fillOval(x + 3, y + 5, 4, 5);
        image.fillOval(x + 9, y + 5, 4, 5);

        image.setColor(Color.BLACK);
        image.drawOval(x + 3, y + 5, 4, 5);
        image.drawOval(x + 9, y + 5, 4, 5);

        // BLUE SUIT
        image.setColor(new Color(30, 65, 160));
        image.fillRect(x + 3, y + 15, 11, 19);

        // RED CHEST
        image.setColor(new Color(195, 35, 45));
        image.fillRect(x + 4, y + 17, 9, 7);

        // WEB PATTERN ON MASK
        image.setColor(new Color(90, 15, 25));
        image.drawLine(x + 8, y + 1, x + 8, y + 14);
        image.drawLine(x + 2, y + 8, x + 14, y + 8);
        image.drawLine(x + 4, y + 3, x + 12, y + 12);

        // ARMS
        image.setColor(new Color(195, 35, 45));

        int armPosition = (progress / 5) % 2 == 0 ? 0 : 5;

        image.fillRect(x - 5, y + 18 - armPosition, 8, 5);
        image.fillRect(x + 13, y + 18 + armPosition, 8, 5);

        // LEGS
        image.setColor(new Color(30, 65, 160));

        image.fillRect(x + 3, y + 33, 5, 9);
        image.fillRect(x + 10, y + 33, 5, 9);

        // RED BOOTS
        image.setColor(new Color(195, 35, 45));
        image.fillRect(x + 2, y + 40, 7, 4);
        image.fillRect(x + 9, y + 40, 7, 4);
    }

    private void finishAnimation()
    {
        animating = false;

        // MEMORY IS COLLECTED ONLY ONCE.
        boolean collected =
            GameProgress.collectAmericaComicBookMemory();

        if (collected)
        {
            java.util.List<AmericaMemoryCounter> counters =
                getWorld().getObjects(AmericaMemoryCounter.class);

            if (!counters.isEmpty())
                counters.get(0).updateCounter();

            java.util.List<DialogueBox> boxes =
                getWorld().getObjects(DialogueBox.class);

            if (!boxes.isEmpty())
            {
                boxes.get(0).showMessage(
                    "I grew up getting lost in comic books.",
                    "Now, I'm creating worlds of my own."
                );
            }
        }

        // RETURN TO THE BOOKSHELF FOR REPLAY.
        setLocation(443, 266);
        setImage(new GreenfootImage(1, 1));
    }
}
