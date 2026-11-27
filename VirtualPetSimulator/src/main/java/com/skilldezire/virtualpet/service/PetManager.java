package com.skilldezire.virtualpet.service;

import com.skilldezire.virtualpet.model.Bird;
import com.skilldezire.virtualpet.model.Cat;
import com.skilldezire.virtualpet.model.Dog;
import com.skilldezire.virtualpet.model.Pet;
import com.skilldezire.virtualpet.model.PetState;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Coordinates pet adoption, care actions, time progression, and game-over state.
 *
 * <p>Holds a polymorphic {@link Pet} reference so the UI and lifecycle logic
 * remain completely decoupled from concrete subclasses ({@link Dog}, {@link Cat},
 * {@link Bird}).</p>
 */
public class PetManager {

    /** Supported species identifiers shown on the adoption screen. */
    public static final List<String> SUPPORTED_SPECIES =
            Collections.unmodifiableList(Arrays.asList("Dog", "Cat", "Bird"));

    private Pet activePet;
    private int ticksSurvived;
    private int totalActions;
    private String runAwayReason;

    /**
     * Creates and registers a new pet of the requested species.
     *
     * @param species species identifier ("Dog", "Cat", or "Bird")
     * @param name    non-blank name for the adopted pet
     * @return the newly adopted {@link Pet} instance
     * @throws IllegalArgumentException if species is unsupported or name is invalid
     */
    public Pet adoptPet(String species, String name) {
        if (species == null) {
            throw new IllegalArgumentException("Species must not be null.");
        }
        switch (species.trim().toLowerCase()) {
            case "dog":
                activePet = new Dog(name);
                break;
            case "cat":
                activePet = new Cat(name);
                break;
            case "bird":
                activePet = new Bird(name);
                break;
            default:
                throw new IllegalArgumentException("Unsupported pet species: " + species);
        }
        ticksSurvived = 0;
        totalActions = 0;
        runAwayReason = "";
        return activePet;
    }

    /**
     * Returns the currently active pet, or {@code null} if none has been adopted yet.
     *
     * @return current {@link Pet}
     */
    public Pet getActivePet() {
        return activePet;
    }

    /**
     * Feeds the active pet and records the interaction.
     *
     * @return action result description
     */
    public String feedPet() {
        ensureActivePet();
        String result = activePet.feed();
        if (!activePet.isRanAway()) {
            totalActions++;
        }
        evaluateRunAwayState();
        return result;
    }

    /**
     * Plays with the active pet and records the interaction.
     *
     * @return action result description
     */
    public String playWithPet() {
        ensureActivePet();
        String result = activePet.play();
        if (!activePet.isRanAway()) {
            totalActions++;
        }
        evaluateRunAwayState();
        return result;
    }

    /**
     * Rests the active pet and records the interaction.
     *
     * @return action result description
     */
    public String restPet() {
        ensureActivePet();
        String result = activePet.rest();
        if (!activePet.isRanAway()) {
            totalActions++;
        }
        evaluateRunAwayState();
        return result;
    }

    /**
     * Advances simulation time by one tick and checks for runaway conditions.
     *
     * @return current {@link PetState} after the tick
     */
    public PetState advanceTick() {
        ensureActivePet();
        if (!activePet.isRanAway()) {
            activePet.tick();
            ticksSurvived++;
            evaluateRunAwayState();
        }
        return activePet.getState();
    }

    /**
     * Returns whether the current pet has run away.
     *
     * @return {@code true} if game over has been reached
     */
    public boolean isGameOver() {
        return activePet != null && activePet.isRanAway();
    }

    /**
     * Returns the number of simulation ticks survived during this session.
     *
     * @return tick count
     */
    public int getTicksSurvived() {
        return ticksSurvived;
    }

    /**
     * Returns the number of care actions performed during this session.
     *
     * @return total actions count
     */
    public int getTotalActions() {
        return totalActions;
    }

    /**
     * Returns a human-readable explanation of why the pet ran away.
     *
     * @return runaway cause, or empty string if still present
     */
    public String getRunAwayReason() {
        return runAwayReason;
    }

    /**
     * Resets session state so a fresh adoption can begin.
     */
    public void reset() {
        activePet = null;
        ticksSurvived = 0;
        totalActions = 0;
        runAwayReason = "";
    }

    private void evaluateRunAwayState() {
        if (activePet != null && activePet.isRanAway() && runAwayReason.isEmpty()) {
            if (activePet.getHunger() >= Pet.MAX_STAT && activePet.getHappiness() <= Pet.MIN_STAT) {
                runAwayReason = activePet.getName() + " became starving and deeply unhappy.";
            } else if (activePet.getHunger() >= Pet.MAX_STAT) {
                runAwayReason = activePet.getName() + " grew too hungry and left to find food.";
            } else {
                runAwayReason = activePet.getName() + " felt too lonely and unhappy to stay.";
            }
        }
    }

    private void ensureActivePet() {
        if (activePet == null) {
            throw new IllegalStateException("No pet has been adopted yet.");
        }
    }
}
