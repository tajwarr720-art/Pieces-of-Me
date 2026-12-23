
import greenfoot.*;

public class CarStickers extends Actor
{
    public CarStickers()
    {
        drawStickers();
    }

    // DRAW THE GROUP OF CAR STICKERS
    private void drawStickers()
    {
        GreenfootImage image = new GreenfootImage(150, 50);

        // RED SPORTS CAR STICKER
        image.setColor(Color.WHITE);
        image.fillRect(3, 8, 27, 15);

        image.setColor(new Color(190, 45, 40));
        image.fillRect(7, 14, 20, 5);
        image.fillRect(11, 11, 11, 4);

        image.setColor(Color.BLACK);
        image.fillOval(9, 17, 5, 5);
        image.fillOval(21, 17, 5, 5);

        // BLUE RACING CAR STICKER
        image.setColor(new Color(235, 225, 190));
        image.fillRect(33, 25, 27, 12);

        image.setColor(new Color(40, 90, 175));
        image.fillRect(36, 30, 21, 4);
        image.fillRect(41, 27, 11, 4);

        image.setColor(Color.BLACK);
        image.fillOval(38, 32, 5, 5);
        image.fillOval(51, 32, 5, 5);

        // GREEN CAR STICKER
        image.setColor(Color.WHITE);
        image.fillRect(64, 8, 27, 13);

        image.setColor(new Color(45, 135, 75));
        image.fillRect(67, 13, 21, 4);
        image.fillRect(71, 10, 11, 4);

        image.setColor(Color.BLACK);
        image.fillOval(69, 15, 5, 5);
        image.fillOval(81, 15, 5, 5);

        // YELLOW RACING STICKER
        image.setColor(new Color(245, 205, 65));
        image.fillRect(96, 25, 27, 15);

        image.setColor(new Color(175, 45, 40));
        image.fillRect(100, 30, 19, 5);
        image.fillRect(104, 27, 10, 4);

        image.setColor(Color.BLACK);
        image.fillOval(102, 33, 5, 5);
        image.fillOval(114, 33, 5, 5);

        // ORANGE SPORTS CAR STICKER
        image.setColor(Color.WHITE);
        image.fillRect(120, 5, 27, 12);

        image.setColor(new Color(225, 115, 35));
        image.fillRect(123, 10, 21, 4);
        image.fillRect(127, 7, 11, 4);

        image.setColor(Color.BLACK);
        image.fillOval(125, 12, 5, 5);
        image.fillOval(138, 12, 5, 5);

        setImage(image);
    }
}
