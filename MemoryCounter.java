
import greenfoot.*;

public class MemoryCounter extends Actor
{
    public MemoryCounter()
    {
        updateCounter();
    }

    // UPDATE THE MEMORY COUNTER
    public void updateCounter()
    {
        GreenfootImage image = new GreenfootImage(125, 28);

        // DARK BACKGROUND
        image.setColor(new Color(35, 30, 30, 220));
        image.fillRect(0, 0, 124, 27);

        // WHITE BORDER
        image.setColor(Color.WHITE);
        image.drawRect(0, 0, 124, 27);

        // COUNTER TEXT
        image.setColor(Color.WHITE);
        image.setFont(new Font("Arial", true, false, 15));

        String count = "Memories: " +
            GameProgress.bangladeshMemoriesCollected + "/5";

        image.drawString(count, 8, 19);

        setImage(image);
    }
}
