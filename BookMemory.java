
import greenfoot.*;

public class BookMemory extends Actor
{
    // ANIMATION STATE
    private boolean animating = false;
    private long animationStartTime;
    private int lastFrame = -1;

    // ANIMATION DURATION
    private final long ANIMATION_DURATION = 3000;

    public BookMemory()
    {
        drawClosedBook();
    }

    // UPDATE BOOK ANIMATION
    public void act()
    {
        if (!animating)
        {
            return;
        }

        long elapsed =
            System.currentTimeMillis() - animationStartTime;

        // FINISH AFTER THREE SECONDS
        if (elapsed >= ANIMATION_DURATION)
        {
            finishCollection();
            return;
        }

        // UPDATE PAGE-FLIPPING FRAME
        int frame = (int)(elapsed / 100);

        if (frame != lastFrame)
        {
            lastFrame = frame;
            drawOpenBook(frame);
        }
    }

    // CHECK WHETHER BOOK IS ANIMATING
    public boolean isAnimating()
    {
        return animating;
    }

    // START BOOK ANIMATION
    public void startAnimation()
    {
        if (animating)
        {
            return;
        }

        animating = true;
        animationStartTime = System.currentTimeMillis();

        // SHOW OPEN BOOK
        drawOpenBook(0);

        // DISPLAY MESSAGE
        DialogueBox box = (DialogueBox)
            getWorld().getObjects(DialogueBox.class).get(0);

        box.showMessage("You open the green book...",
                        "Flipping through its pages...");
    }

    // DRAW CLOSED GREEN BOOK
    private void drawClosedBook()
    {
        GreenfootImage image = new GreenfootImage(34, 24);

        // GREEN BOOK COVER
        image.setColor(new Color(30, 105, 55));
        image.fillRect(2, 2, 29, 19);

        // DARK GREEN SPINE
        image.setColor(new Color(15, 65, 35));
        image.fillRect(2, 2, 5, 19);

        // PAGE EDGES
        image.setColor(new Color(235, 230, 205));
        image.fillRect(7, 4, 22, 15);

        // GREEN FRONT COVER
        image.setColor(new Color(35, 125, 65));
        image.fillRect(7, 2, 23, 17);

        // COVER DETAIL
        image.setColor(new Color(180, 205, 140));
        image.drawRect(11, 5, 15, 10);

        // SMALL TITLE DETAIL
        image.setColor(Color.WHITE);
        image.drawLine(14, 9, 23, 9);
        image.drawLine(14, 12, 21, 12);

        setImage(image);
    }

    // DRAW OPEN BOOK WITH FLIPPING PAGES
    private void drawOpenBook(int frame)
    {
        GreenfootImage image = new GreenfootImage(42, 28);

        // DARK GREEN BOOK COVER
        image.setColor(new Color(20, 75, 40));
        image.fillRect(2, 3, 38, 22);

        // LEFT PAGE
        image.setColor(new Color(245, 240, 215));
        image.fillRect(4, 5, 16, 17);

        // RIGHT PAGE
        image.fillRect(22, 5, 16, 17);

        // PAGE TEXT ON LEFT
        image.setColor(new Color(150, 145, 125));
        image.drawLine(7, 9, 17, 9);
        image.drawLine(7, 12, 17, 12);
        image.drawLine(7, 15, 16, 15);
        image.drawLine(7, 18, 17, 18);

        // PAGE TEXT ON RIGHT
        image.drawLine(25, 9, 35, 9);
        image.drawLine(25, 12, 35, 12);
        image.drawLine(25, 15, 34, 15);
        image.drawLine(25, 18, 35, 18);

        // ANIMATED FLIPPING PAGE
        int pagePosition = frame % 16;

        if (pagePosition > 8)
        {
            pagePosition = 16 - pagePosition;
        }

        int flipX = 21 + pagePosition;

        // LIGHT PAGE MOVING ACROSS THE BOOK
        image.setColor(new Color(255, 252, 230));
        image.fillRect(flipX, 5, 2, 17);

        // PAGE FOLD
        image.setColor(new Color(175, 170, 145));
        image.drawLine(flipX, 5, flipX, 21);

        // CENTER SPINE
        image.setColor(new Color(25, 80, 40));
        image.drawLine(21, 4, 21, 23);

        setImage(image);
    }

    // FINISH COLLECTING BOOK MEMORY
    private void finishCollection()
    {
        // STOP ANIMATION
        animating = false;

        // UPDATE MEMORY PROGRESS
        GameProgress.collectBookMemory();

        // UPDATE COUNTER
        MemoryCounter counter = (MemoryCounter)
            getWorld().getObjects(MemoryCounter.class).get(0);

        counter.updateCounter();

        // DISPLAY COLLECTION MESSAGE
        DialogueBox box = (DialogueBox)
            getWorld().getObjects(DialogueBox.class).get(0);

        box.showMessage(
            "Book memory collected!",
            "Memory collected: " +
            GameProgress.bangladeshMemoriesCollected + "/5"
        );

        // REMOVE BOOK FROM TABLE
        getWorld().removeObject(this);
    }
}
