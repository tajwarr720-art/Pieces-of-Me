
public class GameProgress
{
    public static boolean gameStarted = false;
    public static boolean returningFromBackyard = false;

    // MEMORY COUNTS
    public static int bangladeshMemoriesCollected = 0;
    public static int americaMemoriesCollected = 0;

    // TRANSITION FLAGS
    public static boolean transitioning = false;
    public static boolean bangladeshPuzzleStarted = false;
    public static boolean americaPuzzleStarted = false;

    // BANGLADESH MEMORY FLAGS
    public static boolean tvMemoryCollected = false;
    public static boolean prayerMatMemoryCollected = false;
    public static boolean soccerBallMemoryCollected = false;
    public static boolean carStickersMemoryCollected = false;
    public static boolean bookMemoryCollected = false;

    // AMERICA MEMORY FLAGS
    public static boolean americaTVMemoryCollected = false;
    public static boolean americaComputerMemoryCollected = false;
    public static boolean americaComicBookMemoryCollected = false;
    public static boolean americaMosqueMemoryCollected = false;
    public static boolean americaPCTIMemoryCollected = false;

    // HOW MANY AMERICA MEMORIES MUST BE COLLECTED BEFORE THE CAR WORKS
    public static int memoriesNeededForCar = 4;

    // BANGLADESH COLLECTION
    public static void collectBangladeshMemory()
    {
        if (bangladeshMemoriesCollected < 5)
            bangladeshMemoriesCollected++;
    }

    // AMERICA COLLECTION
    public static void collectAmericaMemory()
    {
        if (americaMemoriesCollected < 5)
            americaMemoriesCollected++;
    }

    // BANGLADESH MEMORIES
    public static boolean collectTVMemory()
    {
        if (tvMemoryCollected) return false;

        tvMemoryCollected = true;
        collectBangladeshMemory();
        return true;
    }

    public static boolean collectPrayerMatMemory()
    {
        if (prayerMatMemoryCollected) return false;

        prayerMatMemoryCollected = true;
        collectBangladeshMemory();
        return true;
    }

    public static boolean collectSoccerBallMemory()
    {
        if (soccerBallMemoryCollected) return false;

        soccerBallMemoryCollected = true;
        collectBangladeshMemory();
        return true;
    }

    public static boolean collectCarStickersMemory()
    {
        if (carStickersMemoryCollected) return false;

        carStickersMemoryCollected = true;
        collectBangladeshMemory();
        return true;
    }

    public static boolean collectBookMemory()
    {
        if (bookMemoryCollected) return false;

        bookMemoryCollected = true;
        collectBangladeshMemory();
        return true;
    }

    // AMERICA MEMORIES
    public static boolean collectAmericaTVMemory()
    {
        if (americaTVMemoryCollected) return false;

        americaTVMemoryCollected = true;
        collectAmericaMemory();
        return true;
    }

    public static boolean collectAmericaComputerMemory()
    {
        if (americaComputerMemoryCollected) return false;

        americaComputerMemoryCollected = true;
        collectAmericaMemory();
        return true;
    }

    public static boolean collectAmericaComicBookMemory()
    {
        if (americaComicBookMemoryCollected) return false;

        americaComicBookMemoryCollected = true;
        collectAmericaMemory();
        return true;
    }

    public static boolean collectAmericaMosqueMemory()
    {
        if (americaMosqueMemoryCollected) return false;

        americaMosqueMemoryCollected = true;
        collectAmericaMemory();
        return true;
    }

    public static boolean collectAmericaPCTIMemory()
    {
        if (americaPCTIMemoryCollected) return false;

        americaPCTIMemoryCollected = true;
        collectAmericaMemory();
        return true;
    }

    // CHECK WHETHER THE CAR IS UNLOCKED
    public static boolean carIsUnlocked()
    {
        return !americaPCTIMemoryCollected &&
               americaMemoriesCollected >= memoriesNeededForCar;
    }

    // RESET EVERYTHING WHEN STARTING A NEW GAME
    public static void resetProgress()
    {
        bangladeshMemoriesCollected = 0;
        americaMemoriesCollected = 0;

        tvMemoryCollected = false;
        prayerMatMemoryCollected = false;
        soccerBallMemoryCollected = false;
        carStickersMemoryCollected = false;
        bookMemoryCollected = false;

        americaTVMemoryCollected = false;
        americaComputerMemoryCollected = false;
        americaComicBookMemoryCollected = false;
        americaMosqueMemoryCollected = false;
        americaPCTIMemoryCollected = false;

        transitioning = false;
        bangladeshPuzzleStarted = false;
        americaPuzzleStarted = false;
        gameStarted = false;
        returningFromBackyard = false;

        memoriesNeededForCar = 4;
    }
}
