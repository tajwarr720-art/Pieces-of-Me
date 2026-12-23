
import greenfoot.*;

public class Portal extends Actor
{
    public Portal()
    {
        drawPortal();
    }

    // DRAW A GLOWING BLUE PORTAL
    private void drawPortal()
    {
        GreenfootImage image = new GreenfootImage(110, 120);

        // OUTER BLUE GLOW
        image.setColor(new Color(30, 100, 255, 35));
        image.fillOval(0, 0, 110, 120);

        image.setColor(new Color(40, 140, 255, 65));
        image.fillOval(5, 5, 100, 110);

        image.setColor(new Color(50, 170, 255, 100));
        image.fillOval(11, 7, 88, 106);

        // BRIGHT BLUE OUTER RIM
        image.setColor(new Color(40, 130, 255));
        image.fillOval(17, 7, 76, 106);

        // INNER GLOW
        image.setColor(new Color(80, 190, 255));
        image.fillOval(21, 10, 68, 100);

        // PORTAL CENTER
        image.setColor(new Color(10, 35, 110));
        image.fillOval(26, 14, 58, 92);

        // LIGHT BLUE ENERGY
        image.setColor(new Color(60, 170, 255, 180));
        image.fillOval(31, 18, 48, 84);

        image.setColor(new Color(15, 55, 145));
        image.fillOval(36, 22, 38, 76);

        // BRIGHT HIGHLIGHT
        image.setColor(new Color(180, 230, 255));
        image.fillOval(24, 24, 5, 28);

        image.setColor(new Color(120, 210, 255));
        image.fillOval(80, 48, 4, 20);

        setImage(image);
    }
}
