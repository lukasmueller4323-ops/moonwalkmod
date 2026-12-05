package de.moonwalk;

/**
 * Wird per Mixin in den Render-State des Spielers eingebaut und transportiert
 * die Moonwalk-Werte vom Tick zur Animation und zum Hut-Renderer.
 */
public interface MoonwalkStateAccess {
	/** 0 = kein Hut, 1 = Hut sitzt auf dem Kopf (Hand am Hutrand). */
	float moonwalk$getProgress();

	void moonwalk$setProgress(float value);

	/** true, solange gemoonwalkt wird (Mod aktiv und S gehalten). */
	boolean moonwalk$isActive();

	void moonwalk$setActive(boolean value);
}
