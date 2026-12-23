import greenfoot.*;

/**
 * Plays after the player collects all five America memories.
 *
 * Stages:
 *   0  waiting for the fifth America memory
 *   1  let the player read "Memory collected! 5/5"
 *   2  first dialogue
 *   3  show the master puzzle, fly in the five America pieces
 *   4  hold the completed puzzle, second dialogue
 *   5  golden flash plays; when the screen is solid gold, swap the scene
 *   6  wait for the flash to fade away
 *   7  final dialogue, then give control back to the player
 *
 * This actor's own image is a dark full-screen layer that dims the campus
 * behind the puzzle.
 */
public class AmericaPuzzleTransition extends Actor
{
    private static final int PUZZLE_X = 240;
    private static final int PUZZLE_Y = 180;
    private static final int DIM_MAX = 185;

    // WHERE THE GOLDEN PORTAL APPEARS
    private static final int PORTAL_X = 240;
    private static final int PORTAL_Y = 190;

    private int stage = 0;
    private int timer = 0;
    private int dimAmount = 0;

    private GreenfootImage dimImage;

    private MemoryPuzzle puzzle;
    private MemoryPuzzlePiece[] bangladeshPieces;
    private AmericaMemoryPuzzlePiece[] americaPieces;
    private GoldenFlash flash;

    // WHERE EACH AMERICA PIECE STARTS (TV, Computer, Comic Book, Mosque, PCTI)
    private int[] startX = {430, 430, 300, 440, 240};
    private int[] startY = { 70, 300,  25, 185, 340};

    // FRAME (inside stage 3) WHEN EACH PIECE TAKES OFF
    private int[] launchTime = {30, 80, 130, 180, 230};

    private boolean[] launched = new boolean[5];
    private boolean[] arrived = new boolean[5];
    private int[] pieceAge = new int[5];

    public AmericaPuzzleTransition()
    {
        dimImage = new GreenfootImage(480, 360);
        dimImage.setColor(new Color(4, 10, 30));
        dimImage.fillRect(0, 0, 480, 360);
        dimImage.setTransparency(0);
        setImage(dimImage);
    }

    public void act()
    {
        if (getWorld() == null)
            return;

        if (stage == 0)
        {
            // WAIT UNTIL ALL FIVE AMERICA MEMORIES ARE COLLECTED (ONLY ONCE)
            if (GameProgress.americaMemoriesCollected >= 5 &&
                !GameProgress.americaPuzzleStarted)
            {
                GameProgress.americaPuzzleStarted = true;

                // FREEZES THE PLAYER AND BLOCKS NEW MEMORY PICKUPS
                GameProgress.transitioning = true;

                stage = 1;
                timer = 0;
            }
        }
        else if (stage == 1)
        {
            // LEAVE "Memory collected!" ON SCREEN FOR A MOMENT
            timer++;

            if (timer >= 110)
            {
                showDialogue("Five more memories. These are the pieces",
                             "of the life I built here.");
                stage = 2;
                timer = 0;
            }
        }
        else if (stage == 2)
        {
            timer++;

            if (timer >= 150)
            {
                hideDialogue();
                startPuzzle();
                stage = 3;
                timer = 0;
            }
        }
        else if (stage == 3)
        {
            timer++;

            // DIM THE CAMPUS
            if (dimAmount < DIM_MAX)
            {
                dimAmount = Math.min(DIM_MAX, dimAmount + 5);
                setDim(dimAmount);
            }

            if (movePieces())
            {
                stage = 4;
                timer = 0;
            }
        }
        else if (stage == 4)
        {
            timer++;

            if (timer == 25)
            {
                showDialogue("Bangladesh and America.",
                             "Two halves of the same story.");
            }

            if (timer >= 230)
            {
                hideDialogue();
                startFlash();
                stage = 5;
                timer = 0;
            }
        }
        else if (stage == 5)
        {
            // WHEN THE SCREEN IS SOLID GOLD, SWAP THE SCENE BEHIND IT
            if (flash != null && flash.isFullyCovered())
            {
                revealPortal();
                stage = 6;
                timer = 0;
            }
        }
        else if (stage == 6)
        {
            if (flash == null || flash.isFinished())
            {
                showDialogue("A golden light has opened.",
                             "Something new is waiting for me.");
                stage = 7;
                timer = 0;
            }
        }
        else if (stage == 7)
        {
            timer++;

            if (timer >= 180)
                finishTransition();
        }
    }

    // SHOW THE BOARD, THE FINISHED GREEN HALF, AND PREPARE THE FIVE PIECES
    private void startPuzzle()
    {
        puzzle = new MemoryPuzzle();
        getWorld().addObject(puzzle, PUZZLE_X, PUZZLE_Y);

        // THE FIVE BANGLADESH PIECES, ALREADY SITTING IN THEIR SLOTS
        int[] types = {
            MemoryPuzzlePiece.TV,
            MemoryPuzzlePiece.CAR_STICKERS,
            MemoryPuzzlePiece.BOOK,
            MemoryPuzzlePiece.PRAYER_MAT,
            MemoryPuzzlePiece.SOCCER_BALL
        };

        bangladeshPieces = new MemoryPuzzlePiece[5];

        for (int i = 0; i < 5; i++)
        {
            bangladeshPieces[i] = new MemoryPuzzlePiece(types[i]);

            getWorld().addObject(
                bangladeshPieces[i],
                bangladeshPieces[i].getSlotX(PUZZLE_X),
                bangladeshPieces[i].getSlotY(PUZZLE_Y)
            );
        }

        // THE FIVE AMERICA PIECES (added to the world one by one when they launch)
        americaPieces = new AmericaMemoryPuzzlePiece[5];

        americaPieces[0] = new AmericaMemoryPuzzlePiece(AmericaMemoryPuzzlePiece.TV);
        americaPieces[1] = new AmericaMemoryPuzzlePiece(AmericaMemoryPuzzlePiece.COMPUTER);
        americaPieces[2] = new AmericaMemoryPuzzlePiece(AmericaMemoryPuzzlePiece.COMIC_BOOK);
        americaPieces[3] = new AmericaMemoryPuzzlePiece(AmericaMemoryPuzzlePiece.MOSQUE);
        americaPieces[4] = new AmericaMemoryPuzzlePiece(AmericaMemoryPuzzlePiece.PCTI);
    }

    // LAUNCH AND MOVE THE AMERICA PIECES. RETURNS TRUE WHEN ALL FIVE HAVE ARRIVED.
    private boolean movePieces()
    {
        boolean allArrived = true;

        for (int i = 0; i < 5; i++)
        {
            // TAKE OFF
            if (!launched[i] && timer >= launchTime[i])
            {
                launched[i] = true;
                americaPieces[i].getImage().setTransparency(0);
                getWorld().addObject(americaPieces[i], startX[i], startY[i]);
            }

            if (!arrived[i])
                allArrived = false;

            if (!launched[i] || arrived[i])
                continue;

            AmericaMemoryPuzzlePiece piece = americaPieces[i];

            // FADE IN AS IT STARTS FLYING
            pieceAge[i]++;
            piece.getImage().setTransparency(Math.min(255, pieceAge[i] * 20));

            int targetX = piece.getSlotX(PUZZLE_X);
            int targetY = piece.getSlotY(PUZZLE_Y);

            int dx = targetX - piece.getX();
            int dy = targetY - piece.getY();

            double distance = Math.sqrt(dx * dx + dy * dy);

            // FAST WHEN FAR AWAY, SLOWING DOWN AS IT SETTLES INTO ITS SLOT
            double speed = Math.max(2.5, Math.min(9.0, distance * 0.06));

            if (distance <= speed)
            {
                piece.setLocation(targetX, targetY);
                piece.getImage().setTransparency(255);
                arrived[i] = true;
            }
            else
            {
                int moveX = (int) Math.round(dx * speed / distance);
                int moveY = (int) Math.round(dy * speed / distance);

                piece.setLocation(piece.getX() + moveX, piece.getY() + moveY);
            }
        }

        return allArrived;
    }

    private void startFlash()
    {
        flash = new GoldenFlash();
        getWorld().addObject(flash, 240, 180);
    }

    // THE SCREEN IS SOLID GOLD: REMOVE THE PUZZLE AND DIM LAYER, ADD THE PORTAL
    private void revealPortal()
    {
        removeFromWorld(puzzle);

        if (bangladeshPieces != null)
        {
            for (int i = 0; i < bangladeshPieces.length; i++)
                removeFromWorld(bangladeshPieces[i]);
        }

        if (americaPieces != null)
        {
            for (int i = 0; i < americaPieces.length; i++)
                removeFromWorld(americaPieces[i]);
        }

        // REMOVE THE DARK LAYER (THIS ACTOR STAYS ALIVE, BUT INVISIBLE)
        setImage(new GreenfootImage(1, 1));

        if (getWorld().getObjects(GoldenPortal.class).isEmpty())
            getWorld().addObject(new GoldenPortal(), PORTAL_X, PORTAL_Y);
    }

    // GIVE CONTROL BACK TO THE PLAYER AND REMOVE THIS ACTOR
    private void finishTransition()
    {
        hideDialogue();
        GameProgress.transitioning = false;
        getWorld().removeObject(this);
    }

    private void setDim(int amount)
    {
        dimImage.setTransparency(amount);
        setImage(dimImage);
    }

    private void removeFromWorld(Actor actor)
    {
        if (actor != null && actor.getWorld() != null)
            actor.getWorld().removeObject(actor);
    }

    // DIALOGUE HELPERS (same approach as PuzzleTransition)
    private void showDialogue(String line1, String line2)
    {
        java.util.List<DialogueBox> boxes =
            getWorld().getObjects(DialogueBox.class);

        if (!boxes.isEmpty())
            boxes.get(0).showMessage(line1, line2);
    }

    private void hideDialogue()
    {
        java.util.List<DialogueBox> boxes =
            getWorld().getObjects(DialogueBox.class);

        if (!boxes.isEmpty())
            boxes.get(0).hideMessage();
    }
}