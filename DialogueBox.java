
import greenfoot.*;

public class DialogueBox extends Actor
{
    public DialogueBox()
    {
        hideMessage();
    }

    // DISPLAY DIALOGUE
    public void showMessage(String line1, String line2)
    {
        GreenfootImage image = new GreenfootImage(450, 65);

        // WHITE BACKGROUND
        image.setColor(Color.WHITE);
        image.fill();

        // BLACK BORDER
        image.setColor(Color.BLACK);
        image.drawRect(0, 0, 449, 64);
        image.drawRect(3, 3, 443, 58);

        // DIALOGUE TEXT
        image.setColor(Color.BLACK);
        image.setFont(new Font("Arial", false, false, 17));
        image.drawString(line1, 16, 27);
        image.drawString(line2, 16, 49);

        setImage(image);
    }

    // HIDE DIALOGUE
    public void hideMessage()
    {
        setImage(new GreenfootImage(1, 1));
    }
}
