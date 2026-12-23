import greenfoot.*;

public class Player extends Actor
{
    private int speed = 3;

    private GreenfootImage standingImage;
    private GreenfootImage sleepingImage;
    private GreenfootImage sittingImage;
    private GreenfootImage sujudImage;

    private String currentAction = "";

    private static boolean eWasDown = false;

    private int messageTimer = 0;

    private long sujudStartTime;
    private final long SUJUD_DURATION = 3000;

    private int previousX;
    private int previousY;

    public Player()
    {
        drawCharacter();
        createActionImages();
    }

    public void setCollectionMessageTimer(int time)
    {
        messageTimer = time;
    }

    private void drawCharacter()
    {
        GreenfootImage image = new GreenfootImage(32, 44);

        Color skin = new Color(230, 180, 140);
        Color black = new Color(35, 30, 35);
        Color red = new Color(200, 35, 45);
        Color blue = new Color(40, 85, 170);
        Color white = new Color(240, 240, 230);
        Color pants = new Color(45, 50, 75);
        Color shoes = new Color(60, 35, 30);

        image.setColor(pants);
        image.fillRect(9, 31, 6, 9);
        image.fillRect(18, 31, 6, 9);

        image.setColor(shoes);
        image.fillRect(7, 39, 9, 4);
        image.fillRect(17, 39, 9, 4);

        image.setColor(red);
        image.fillRect(23, 20, 6, 12);

        image.setColor(skin);
        image.fillRect(4, 20, 5, 12);
        image.fillRect(23, 20, 5, 12);

        image.setColor(white);
        image.fillRect(9, 17, 14, 15);

        image.setColor(blue);
        image.fillRect(9, 18, 5, 13);
        image.fillRect(18, 18, 5, 13);

        image.setColor(skin);
        image.fillRect(9, 7, 14, 12);

        image.setColor(black);
        image.fillRect(7, 7, 3, 12);
        image.fillRect(22, 7, 3, 12);
        image.fillRect(12, 13, 2, 2);
        image.fillRect(19, 13, 2, 2);

        image.setColor(red);
        image.fillRect(7, 3, 19, 5);
        image.fillRect(10, 0, 15, 4);
        image.fillRect(22, 6, 8, 3);

        image.setColor(white);
        image.fillRect(16, 2, 4, 2);

        image.scale(40, 55);

        standingImage = image;
        setImage(standingImage);
    }

    private void createActionImages()
    {
        sleepingImage = new GreenfootImage(40, 55);
        sleepingImage.setColor(new Color(20, 20, 20));
        sleepingImage.fillOval(9, 2, 22, 19);

        sleepingImage.setColor(Color.RED);
        sleepingImage.fillRect(9, 2, 22, 7);
        sleepingImage.fillRect(6, 7, 28, 4);

        sleepingImage.setColor(Color.WHITE);
        sleepingImage.fillRect(12, 21, 16, 17);

        sleepingImage.setColor(new Color(35, 85, 170));
        sleepingImage.fillRect(10, 22, 20, 17);

        sleepingImage.setColor(new Color(230, 170, 120));
        sleepingImage.fillRect(5, 23, 7, 15);
        sleepingImage.fillRect(28, 23, 7, 15);

        sleepingImage.setColor(new Color(30, 50, 100));
        sleepingImage.fillRect(12, 38, 16, 10);

        sleepingImage.setColor(Color.RED);
        sleepingImage.fillRect(11, 48, 8, 5);
        sleepingImage.fillRect(21, 48, 8, 5);

        sittingImage = new GreenfootImage(40, 55);

        sittingImage.setColor(new Color(20, 20, 20));
        sittingImage.fillOval(9, 1, 22, 20);

        sittingImage.setColor(Color.RED);
        sittingImage.fillRect(8, 2, 24, 8);
        sittingImage.fillRect(6, 8, 28, 5);

        sittingImage.setColor(Color.BLACK);
        sittingImage.fillRect(10, 11, 20, 8);

        sittingImage.setColor(Color.WHITE);
        sittingImage.fillRect(12, 21, 16, 17);

        sittingImage.setColor(new Color(35, 85, 170));
        sittingImage.fillRect(10, 22, 20, 17);

        sittingImage.setColor(new Color(230, 170, 120));
        sittingImage.fillRect(5, 24, 7, 13);
        sittingImage.fillRect(28, 24, 7, 13);

        sittingImage.setColor(new Color(30, 50, 100));
        sittingImage.fillRect(9, 38, 22, 7);
        sittingImage.fillRect(7, 44, 11, 6);
        sittingImage.fillRect(22, 44, 11, 6);

        sittingImage.setColor(Color.RED);
        sittingImage.fillRect(5, 49, 11, 4);
        sittingImage.fillRect(24, 49, 11, 4);

        sujudImage = new GreenfootImage(40, 55);

        sujudImage.setColor(new Color(45, 50, 75));
        sujudImage.fillRect(13, 35, 6, 16);
        sujudImage.fillRect(21, 35, 6, 16);

        sujudImage.setColor(Color.RED);
        sujudImage.fillRect(12, 48, 8, 5);
        sujudImage.fillRect(21, 48, 8, 5);

        sujudImage.setColor(Color.WHITE);
        sujudImage.fillRect(10, 17, 20, 20);

        sujudImage.setColor(new Color(35, 85, 170));
        sujudImage.fillRect(11, 18, 18, 17);

        sujudImage.setColor(new Color(230, 170, 120));
        sujudImage.fillRect(5, 10, 7, 15);
        sujudImage.fillRect(28, 10, 7, 15);

        sujudImage.setColor(new Color(20, 20, 20));
        sujudImage.fillOval(13, 3, 14, 12);

        sujudImage.setColor(Color.RED);
        sujudImage.fillRect(12, 3, 16, 6);
        sujudImage.fillRect(10, 7, 20, 4);
    }

    public void act()
    {
        if (GameProgress.transitioning)
        {
            // A FROZEN PLAYER MUST NOT KEEP AN OLD MESSAGE TIMER, OR E IS
            // IGNORED FOR ABOUT TWO SECONDS AFTER THE CUTSCENE ENDS
            messageTimer = 0;
            return;
        }

        handleInteractions();

        if (getWorld() == null)
            return;

        // THE CAR JUST STARTED THE HYPERSPACE JUMP
        if (GameProgress.transitioning)
            return;

        // AUTOMATIC TRANSITION FROM GLOWING LIGHT
        if (getWorld() instanceof AmericaOutsideWorld &&
            getX() >= 190 && getX() <= 290 &&
            getY() <= 60)
        {
            Greenfoot.setWorld(new MosqueEntranceWorld());
            return;
        }

        // RETURN FROM THE BANGLADESH BACKYARD
        if (getWorld() instanceof BackyardWorld &&
            getX() >= 215 && getX() <= 265 &&
            getY() >= 310)
        {
            GameProgress.returningFromBackyard = true;
            Greenfoot.setWorld(new MyWorld());
            return;
        }

        if (currentAction.equals("sujud"))
        {
            updateSujud();
            return;
        }

        TVMemory television = getTVMemory();
        if (television != null && television.isPlaying())
            return;

        AmericaTV americaTelevision = getAmericaTV();
        if (americaTelevision != null &&
            americaTelevision.isPlaying())
            return;

        ComputerMemory computer = getComputerMemory();
        if (computer != null && computer.isPlaying())
            return;

        BookMemory book = getBookMemory();
        if (book != null && book.isAnimating())
            return;

        ComicBookMemory comicBook = getComicBookMemory();
        if (comicBook != null && comicBook.isAnimating())
            return;

        if (!currentAction.equals(""))
            return;

        movePlayer();
    }

    private void movePlayer()
    {
        if (Greenfoot.isKeyDown("left") ||
            Greenfoot.isKeyDown("a"))
            tryMove(-speed, 0);

        if (Greenfoot.isKeyDown("right") ||
            Greenfoot.isKeyDown("d"))
            tryMove(speed, 0);

        if (Greenfoot.isKeyDown("up") ||
            Greenfoot.isKeyDown("w"))
            tryMove(0, -speed);

        if (Greenfoot.isKeyDown("down") ||
            Greenfoot.isKeyDown("s"))
            tryMove(0, speed);
    }

    private void tryMove(int dx, int dy)
    {
        int newX = getX() + dx;
        int newY = getY() + dy;

        if (canMoveTo(newX, newY))
            setLocation(newX, newY);
    }

    private boolean canMoveTo(int x, int y)
    {
        if (getWorld() instanceof BackyardWorld)
            return x >= 26 && x <= 454 &&
                   y >= 55 && y <= 330;

        // AMERICA NEIGHBORHOOD BOUNDARIES AND CAR COLLISION
        if (getWorld() instanceof AmericaOutsideWorld)
        {
            if (x < 26 || x > 454 || y < 40 || y > 330)
                return false;

            // THE PARKED CAR (ONLY BLOCKS THE FEET)
            if (overlaps(x - 10, x + 10, y + 14, y + 26,
                         298, 390, 252, 298))
                return false;

            return true;
        }

        // PCTI CAMPUS: PCTIWorld HANDLES ITS OWN OBSTACLES
        if (getWorld() instanceof PCTIWorld)
            return ((PCTIWorld) getWorld()).canWalk(x, y);

        // MOSQUE EXTERIOR BOUNDARIES AND COLLISIONS
        if (getWorld() instanceof MosqueEntranceWorld)
        {
            if (x < 26 || x > 454 ||
                y < 35 || y > 330)
                return false;

            int left = x - 10;
            int right = x + 10;
            int top = y + 14;
            int bottom = y + 26;

            if (overlaps(left, right, top, bottom,
                         95, 203, 100, 245))
                return false;

            if (overlaps(left, right, top, bottom,
                         277, 385, 100, 245))
                return false;

            if (overlaps(left, right, top, bottom,
                         203, 277, 100, 143))
                return false;

            if (overlaps(left, right, top, bottom,
                         55, 85, 65, 245))
                return false;

            if (overlaps(left, right, top, bottom,
                         395, 425, 65, 245))
                return false;

            // BLOCK ENTRY UNTIL E IS PRESSED
            if (x >= 215 && x <= 265 && y < 255)
                return false;

            return true;
        }

        if (getWorld() instanceof AmericaWorld)
        {
            if (x < 26 || x > 454 || y < 55 || y > 330)
                return false;

            int left = x - 10;
            int right = x + 10;
            int top = y + 14;
            int bottom = y + 26;

            if (overlaps(left, right, top, bottom, 15, 132, 48, 128))
                return false;

            if (overlaps(left, right, top, bottom, 130, 160, 50, 96))
                return false;

            if (overlaps(left, right, top, bottom, 155, 325, 48, 85))
                return false;

            if (overlaps(left, right, top, bottom, 336, 372, 48, 83))
                return false;

            if (overlaps(left, right, top, bottom, 374, 462, 50, 202))
                return false;

            if (overlaps(left, right, top, bottom, 18, 72, 214, 300))
                return false;

            if (overlaps(left, right, top, bottom, 424, 462, 232, 300))
                return false;

            return true;
        }

        if (getWorld() instanceof MyWorld)
        {
            if (x < 26 || x > 454 || y < 78 || y > 304)
                return false;

            int left = x - 10;
            int right = x + 10;
            int top = y + 14;
            int bottom = y + 26;

            if (overlaps(left, right, top, bottom, 90, 390, 45, 105))
                return false;

            if (overlaps(left, right, top, bottom, 25, 130, 145, 280))
                return false;

            if (overlaps(left, right, top, bottom, 335, 445, 140, 210))
                return false;

            if (overlaps(left, right, top, bottom, 365, 420, 220, 262))
                return false;

            return true;
        }

        // MOSQUE INTERIOR: STAY ON THE CARPET, IN FRONT OF THE WALLS AND PILLARS
        if (getWorld() instanceof MosqueInteriorWorld)
            return x >= 66 && x <= 414 &&
                   y >= 172 && y <= 330;

        return x >= 26 && x <= 454 &&
               y >= 55 && y <= 330;
    }

    private boolean overlaps(int left1, int right1,
                             int top1, int bottom1,
                             int left2, int right2,
                             int top2, int bottom2)
    {
        return left1 < right2 &&
               right1 > left2 &&
               top1 < bottom2 &&
               bottom1 > top2;
    }

    private TVMemory getTVMemory()
    {
        java.util.List<TVMemory> objects =
            getWorld().getObjects(TVMemory.class);
        return objects.isEmpty() ? null : objects.get(0);
    }

    private AmericaTV getAmericaTV()
    {
        java.util.List<AmericaTV> objects =
            getWorld().getObjects(AmericaTV.class);
        return objects.isEmpty() ? null : objects.get(0);
    }

    private ComputerMemory getComputerMemory()
    {
        java.util.List<ComputerMemory> objects =
            getWorld().getObjects(ComputerMemory.class);
        return objects.isEmpty() ? null : objects.get(0);
    }

    private BookMemory getBookMemory()
    {
        java.util.List<BookMemory> objects =
            getWorld().getObjects(BookMemory.class);
        return objects.isEmpty() ? null : objects.get(0);
    }

    private ComicBookMemory getComicBookMemory()
    {
        java.util.List<ComicBookMemory> objects =
            getWorld().getObjects(ComicBookMemory.class);
        return objects.isEmpty() ? null : objects.get(0);
    }

    private void handleInteractions()
    {
        DialogueBox box =
            getWorld().getObjects(DialogueBox.class).get(0);

        boolean eDown = Greenfoot.isKeyDown("e");

        TVMemory television = getTVMemory();
        AmericaTV americaTelevision = getAmericaTV();
        ComputerMemory computer = getComputerMemory();
        ComicBookMemory comicBook = getComicBookMemory();

        if (television != null && television.isPlaying())
        {
            eWasDown = eDown;
            return;
        }

        if (americaTelevision != null && americaTelevision.isPlaying())
        {
            eWasDown = eDown;
            return;
        }

        if (computer != null && computer.isPlaying())
        {
            eWasDown = eDown;
            return;
        }

        BookMemory book = getBookMemory();

        if (book != null && book.isAnimating())
        {
            eWasDown = eDown;
            return;
        }

        if (comicBook != null && comicBook.isAnimating())
        {
            eWasDown = eDown;
            return;
        }

        if (currentAction.equals("sujud"))
        {
            eWasDown = eDown;
            return;
        }

        if (!currentAction.equals(""))
        {
            if (eDown && !eWasDown)
                standUp(box);

            eWasDown = eDown;
            return;
        }

        if (messageTimer > 0)
        {
            messageTimer--;

            if (messageTimer == 0)
                box.hideMessage();

            eWasDown = eDown;
            return;
        }

        String nearby = getNearbyObject();

        if (nearby.equals("exit"))
            box.showMessage("The staircase leads outside.", "Press E to go outside.");
        else if (nearby.equals("portal"))
            box.showMessage("A new chapter awaits beyond this portal.", "Press E to enter.");
        else if (nearby.equals("americaExit"))
            box.showMessage("The door leads outside.", "Press E to leave.");
        else if (nearby.equals("bedroomEntrance"))
            box.showMessage("Your bedroom is just inside.", "Press E to enter.");
        else if (nearby.equals("car"))
            box.showMessage("Your next destination awaits.", "Press E to get in.");
        else if (nearby.equals("carLocked"))
            box.showMessage("Your car is parked for the night.", "There is still more to remember here.");
        else if (nearby.equals("pctiEntrance"))
            box.showMessage("The main entrance of PCTI.", "Press E to enter.");
        else if (nearby.equals("mosqueDoor"))
            box.showMessage("The mosque entrance is ahead.", "Press E to enter.");
        else if (nearby.equals("mosqueExit"))
            box.showMessage("The entrance leads back outside.", "Press E to exit.");
        else if (nearby.equals("mosqueOutsideExit"))
            box.showMessage("The road leads back to your neighborhood.", "Press E to leave.");
        else if (nearby.equals("prayerMat"))
            box.showMessage("A prayer mat.", "Press E to pray.");
        else if (nearby.equals("mosquePrayerMat"))
            box.showMessage("You stand on a prayer mat.", "Press E to pray.");
        else if (nearby.equals("tv"))
            box.showMessage("An unforgettable football match...", "Press E to turn on the TV.");
        else if (nearby.equals("americaTV"))
            box.showMessage("A familiar football celebration.", "Press E to turn on the TV.");
        else if (nearby.equals("computer"))
            box.showMessage("A familiar world of adventures.", "Press E to use the computer.");
        else if (nearby.equals("comicBook"))
            box.showMessage("A collection of familiar comic books.", "Press E to explore their worlds.");
        else if (nearby.equals("book"))
            box.showMessage("A green book on the table.", "Press E to open it.");
        else if (nearby.equals("stickers"))
            box.showMessage("A collection of car stickers.", "Press E to collect them.");
        else if (nearby.equals("bed"))
            box.showMessage("The bed looks comfortable.", "Press E to sleep.");
        else if (nearby.equals("chair"))
            box.showMessage("A wooden chair.", "Press E to sit down.");
        else
            box.hideMessage();

        if (eDown && !eWasDown)
        {
            if (nearby.equals("exit"))
            {
                eWasDown = true;
                Greenfoot.setWorld(new BackyardWorld());
                return;
            }
            else if (nearby.equals("portal"))
            {
                java.util.List<Portal> portals =
                    getWorld().getObjects(Portal.class);

                if (!portals.isEmpty())
                    getWorld().removeObject(portals.get(0));

                box.hideMessage();
                eWasDown = true;
                Greenfoot.setWorld(new AmericaWorld());
                return;
            }
            else if (nearby.equals("americaExit"))
            {
                box.hideMessage();
                eWasDown = true;
                Greenfoot.setWorld(new AmericaOutsideWorld());
                return;
            }
            else if (nearby.equals("bedroomEntrance"))
            {
                box.hideMessage();
                eWasDown = true;
                Greenfoot.setWorld(new AmericaWorld());
                return;
            }
            else if (nearby.equals("car"))
            {
                startHyperspace(box);
                return;
            }
            else if (nearby.equals("pctiEntrance"))
            {
                box.hideMessage();
                eWasDown = true;

                boolean collected =
                    GameProgress.collectAmericaPCTIMemory();

                if (collected)
                {
                    java.util.List<AmericaMemoryCounter> counters =
                        getWorld().getObjects(AmericaMemoryCounter.class);

                    if (!counters.isEmpty())
                        counters.get(0).updateCounter();

                    box.showMessage("Memory collected!",
                        "PCTI memory: " +
                        GameProgress.americaMemoriesCollected + "/5");

                    messageTimer = 140;
                }
                else
                {
                    box.showMessage("You remember this place.",
                        "PCTI will always be part of your story.");

                    messageTimer = 120;
                }

                return;
            }
            else if (nearby.equals("mosqueDoor"))
            {
                box.hideMessage();
                eWasDown = true;
                Greenfoot.setWorld(new MosqueInteriorWorld());
                return;
            }
            else if (nearby.equals("mosqueExit"))
            {
                box.hideMessage();
                eWasDown = true;
                Greenfoot.setWorld(new MosqueEntranceWorld());
                return;
            }
            else if (nearby.equals("mosqueOutsideExit"))
            {
                box.hideMessage();
                eWasDown = true;

                // RETURN DIRECTLY TO THE AMERICA NEIGHBORHOOD
                Greenfoot.setWorld(new AmericaOutsideWorld());
                return;
            }
            else if (nearby.equals("prayerMat") ||
                     nearby.equals("mosquePrayerMat"))
            {
                startSujud(box);
            }
            else if (nearby.equals("tv"))
            {
                if (television != null)
                    television.turnOn();
            }
            else if (nearby.equals("americaTV"))
            {
                if (americaTelevision != null)
                    americaTelevision.turnOn();
            }
            else if (nearby.equals("computer"))
            {
                if (computer != null)
                    computer.turnOn();
            }
            else if (nearby.equals("comicBook"))
            {
                if (comicBook != null)
                    comicBook.startAnimation();
            }
            else if (nearby.equals("book"))
            {
                if (book != null)
                    book.startAnimation();
            }
            else if (nearby.equals("stickers"))
                collectStickers(box);
            else if (nearby.equals("bed"))
                sleep(box);
            else if (nearby.equals("chair"))
                sit(box);
        }

        eWasDown = eDown;
    }

    // GET IN THE CAR: START THE HYPERSPACE JOURNEY TO PCTI
    private void startHyperspace(DialogueBox box)
    {
        java.util.List<ParkedCar> cars =
            getWorld().getObjects(ParkedCar.class);

        if (cars.isEmpty())
            return;

        box.hideMessage();
        eWasDown = true;
        GameProgress.transitioning = true;

        getWorld().addObject(
            new HyperspaceTransition(cars.get(0)),
            240,
            180
        );
    }

    private String getNearbyObject()
    {
        if (getWorld() instanceof MyWorld &&
            getX() >= 190 && getX() <= 290 &&
            getY() >= 285)
            return "exit";

        if (getWorld() instanceof BackyardWorld)
        {
            if (!getObjectsInRange(75, Portal.class).isEmpty())
                return "portal";

            return "";
        }

        // MOSQUE EXTERIOR: DOOR AND ROAD EXIT
        if (getWorld() instanceof MosqueEntranceWorld)
        {
            if (getX() >= 210 && getX() <= 270 &&
                getY() >= 245 && getY() <= 280)
                return "mosqueDoor";

            if (getX() >= 210 && getX() <= 270 &&
                getY() >= 315)
                return "mosqueOutsideExit";

            return "";
        }

        // MOSQUE INTERIOR: EXIT AND PRAYER MATS
        if (getWorld() instanceof MosqueInteriorWorld)
        {
            if (getX() >= 210 && getX() <= 270 &&
                getY() >= 300)
                return "mosqueExit";

            for (int row = 0; row < 4; row++)
            {
                int matY = 178 + row * 45;

                for (int col = 0; col < 5; col++)
                {
                    int matX = 73 + col * 68;

                    if (getX() >= matX &&
                        getX() <= matX + 60 &&
                        getY() >= matY &&
                        getY() <= matY + 39)
                    {
                        return "mosquePrayerMat";
                    }
                }
            }

            return "";
        }

        if (getWorld() instanceof AmericaWorld)
        {
            if (getX() >= 190 && getX() <= 290 &&
                getY() >= 305)
                return "americaExit";

            if (getX() >= 195 && getX() <= 285 &&
                getY() >= 85 && getY() <= 125)
                return "americaTV";

            if (getX() >= 45 && getX() <= 110 &&
                getY() >= 125 && getY() <= 165)
                return "computer";

            if (getX() >= 385 && getX() <= 420 &&
                getY() >= 230 && getY() <= 300)
                return "comicBook";

            return "";
        }

        // AMERICA NEIGHBORHOOD: BEDROOM, CAR, AND MOSQUE LIGHT
        if (getWorld() instanceof AmericaOutsideWorld)
        {
            if (getX() >= 190 && getX() <= 290 &&
                getY() >= 300)
                return "bedroomEntrance";

            if (!getObjectsInRange(80, ParkedCar.class).isEmpty())
            {
                if (GameProgress.carIsUnlocked())
                    return "car";

                return "carLocked";
            }

            return "";
        }

        // PCTI CAMPUS: MAIN ENTRANCE
        if (getWorld() instanceof PCTIWorld)
        {
            if (getX() >= 205 && getX() <= 275 &&
                getY() <= 175)
                return "pctiEntrance";

            return "";
        }

        if (getWorld() instanceof MyWorld)
        {
            if (!GameProgress.prayerMatMemoryCollected &&
                getX() >= 200 && getX() <= 280 &&
                getY() >= 180 && getY() <= 270)
                return "prayerMat";

            // ONLY SHOW TV INTERACTION BEFORE COLLECTION
            if (!GameProgress.tvMemoryCollected &&
                getX() >= 205 && getX() <= 275 &&
                getY() >= 100 && getY() <= 150)
                return "tv";

            // ONLY SHOW BOOK INTERACTION BEFORE COLLECTION
            if (!GameProgress.bookMemoryCollected &&
                !getObjectsInRange(85, BookMemory.class).isEmpty())
                return "book";

            if (!getObjectsInRange(75, CarStickers.class).isEmpty())
                return "stickers";

            if (getX() >= 15 && getX() <= 145 &&
                getY() >= 125 && getY() <= 300)
                return "bed";

            if (getX() >= 345 && getX() <= 440 &&
                getY() >= 200 && getY() <= 290)
                return "chair";
        }

        return "";
    }

    private void startSujud(DialogueBox box)
    {
        currentAction = "sujud";
        sujudStartTime = System.currentTimeMillis();
        setImage(sujudImage);
        box.showMessage("You pause for prayer.", " ");
    }

    private void updateSujud()
    {
        long elapsed = System.currentTimeMillis() - sujudStartTime;

        if (elapsed >= SUJUD_DURATION)
            finishSujud();
    }

    private void finishSujud()
    {
        currentAction = "";
        setImage(standingImage);

        // MOSQUE MEMORY: AMERICA COLLECTION
        if (getWorld() instanceof MosqueInteriorWorld)
        {
            boolean collected =
                GameProgress.collectAmericaMosqueMemory();

            if (collected)
            {
                java.util.List<AmericaMemoryCounter> counters =
                    getWorld().getObjects(AmericaMemoryCounter.class);

                if (!counters.isEmpty())
                    counters.get(0).updateCounter();

                DialogueBox box =
                    (DialogueBox) getWorld()
                    .getObjects(DialogueBox.class).get(0);

                box.showMessage("Memory collected!",
                    "Mosque prayer memory: " +
                    GameProgress.americaMemoriesCollected + "/5");

                messageTimer = 100;
            }

            return;
        }

        // EXISTING BANGLADESH PRAYER MEMORY
        if (getWorld() instanceof MyWorld)
        {
            boolean collected = GameProgress.collectPrayerMatMemory();

            if (collected)
            {
                java.util.List<MemoryCounter> counters =
                    getWorld().getObjects(MemoryCounter.class);

                if (!counters.isEmpty())
                    counters.get(0).updateCounter();

                DialogueBox box =
                    (DialogueBox) getWorld()
                    .getObjects(DialogueBox.class).get(0);

                box.showMessage("Memory collected!",
                    "Prayer memory: " +
                    GameProgress.bangladeshMemoriesCollected + "/5");

                messageTimer = 100;
            }
        }
    }

    private void collectStickers(DialogueBox box)
    {
        if (getObjectsInRange(75, CarStickers.class).isEmpty())
            return;

        CarStickers stickers = (CarStickers)
            getObjectsInRange(75, CarStickers.class).get(0);

        getWorld().removeObject(stickers);

        boolean collected = GameProgress.collectCarStickersMemory();

        if (collected)
        {
            MemoryCounter counter = (MemoryCounter)
                getWorld().getObjects(MemoryCounter.class).get(0);

            counter.updateCounter();

            box.showMessage("Car stickers collected!",
                "Memory collected: " +
                GameProgress.bangladeshMemoriesCollected + "/5");

            messageTimer = 100;
        }
    }

    private void sleep(DialogueBox box)
    {
        previousX = getX();
        previousY = getY();

        currentAction = "sleeping";
        setLocation(77, 210);
        setImage(sleepingImage);

        box.showMessage("You lie down and rest.", "Press E to get up.");
    }

    private void sit(DialogueBox box)
    {
        previousX = getX();
        previousY = getY();

        currentAction = "sitting";
        setLocation(392, 235);
        setImage(sittingImage);

        box.showMessage("You sit down on the chair.", "Press E to get up.");
    }

    private void standUp(DialogueBox box)
    {
        currentAction = "";
        setImage(standingImage);
        setLocation(previousX, previousY);
        box.hideMessage();
    }
}