
import greenfoot.*;

public class AmericaMemoryCounter extends Actor
{
    public AmericaMemoryCounter()
    {
        updateCounter();
    }

    public void updateCounter()
    {
        GreenfootImage image = new GreenfootImage(125, 28);

        image.setColor(new Color(35, 30, 30, 220));
        image.fillRect(0, 0, 124, 27);

        image.setColor(Color.WHITE);
        image.drawRect(0, 0, 124, 27);

        image.setFont(new Font("Arial", true, false, 15));

        String count = "Memories: " +
            GameProgress.americaMemoriesCollected + "/5";

        image.drawString(count, 8, 19);

        setImage(image);
    }
}
