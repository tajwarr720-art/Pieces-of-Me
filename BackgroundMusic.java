import greenfoot.*;

/**
 * BackgroundMusic - ONE soundtrack for the whole game.
 *
 * "First Light Particles" by Yoiyami (CC0 / public domain, via OpenGameArt.org).
 * The file in the sounds folder (first_light_particles_loop.wav) is that track with its
 * ending blended into its beginning, so it repeats with no gap or click.
 *
 * WHY IT SURVIVES WORLD CHANGES
 *   The sound lives in a STATIC variable of this class, not inside any World or Actor.
 *   Greenfoot.setWorld(...) replaces worlds and their actors, but it does not touch
 *   static data - the same way GameProgress keeps your memories between worlds.
 *
 * HOW IT IS USED
 *   BackgroundMusic.start();   safe to call as often as you like. It only begins the music
 *                              if it is not already playing, so it NEVER restarts the song.
 *
 * CHANGING THE VOLUME
 *   - Easy way: change DEFAULT_VOLUME below (0 = silent, 100 = full). 
 *   - While the game is running: right-click the BackgroundMusic class in the Greenfoot class
 *     list, choose  void setVolume(int)  and type a number from 0 to 100.
 *
 * SAFETY
 *   If the sound file is missing or the computer cannot play it, the music switches itself
 *   off quietly and the game carries on exactly as before.
 */
public class BackgroundMusic
{
    // THE FILE (must be inside the project's "sounds" folder)
    private static final String FILE_NAME = "first_light_particles_loop.wav";

    // COMFORTABLE BACKGROUND LEVEL: 0 (silent) to 100 (full). Lower = quieter.
    private static final int DEFAULT_VOLUME = 40;

    private static GreenfootSound music = null;
    private static int volume = DEFAULT_VOLUME;
    private static boolean unavailable = false;

    // START THE MUSIC (does nothing if it is already playing)
    public static void start()
    {
        if (unavailable)
            return;

        try
        {
            if (music == null)
            {
                music = new GreenfootSound(FILE_NAME);
                music.setVolume(volume);
            }

            if (!music.isPlaying())
            {
                music.setVolume(volume);
                music.playLoop();
            }
        }
        catch (Throwable problem)
        {
            // MISSING OR UNPLAYABLE FILE: GIVE UP ON MUSIC, KEEP THE GAME RUNNING
            unavailable = true;
            music = null;
        }
    }

    // STOP THE MUSIC (not used by the game; handy for testing)
    public static void stop()
    {
        try
        {
            if (music != null)
                music.stop();
        }
        catch (Throwable problem)
        {
            // IGNORE
        }
    }

    // CHANGE THE VOLUME, 0 to 100 (takes effect immediately)
    public static void setVolume(int newVolume)
    {
        volume = Math.max(0, Math.min(100, newVolume));

        try
        {
            if (music != null)
                music.setVolume(volume);
        }
        catch (Throwable problem)
        {
            // IGNORE
        }
    }

    public static int getVolume()
    {
        return volume;
    }
}
