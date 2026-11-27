package com.skilldezire.virtualpet.model;

/**
 * Abstract base class representing a virtual pet in the simulation.
 *
 * <p>Demonstrates <strong>Encapsulation</strong> by guarding all vital stats
 * ({@code hunger}, {@code happiness}, {@code energy}) behind validated mutators
 * bounded strictly within {@code [0, 100]}, and <strong>Abstraction</strong> by
 * declaring species-specific behaviors ({@link #react()}, {@link #getAsciiArt()},
 * and {@link #getSpecies()}) that concrete subclasses must implement.</p>
 */
public abstract class Pet {

    /** Minimum allowed value for any vital attribute. */
    public static final int MIN_STAT = 0;

    /** Maximum allowed value for any vital attribute. */
    public static final int MAX_STAT = 100;

    private final String name;
    private int hunger;
    private int happiness;
    private int energy;

    /**
     * Creates a new pet with balanced starting attributes.
     *
     * @param name non-blank display name chosen by the adopter
     * @throws IllegalArgumentException if {@code name} is null or blank
     */
    protected Pet(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Pet name must not be blank.");
        }
        this.name = name.trim();
        this.hunger = 20;
        this.happiness = 80;
        this.energy = 80;
    }

    /**
     * Returns the pet's given name.
     *
     * @return pet name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns current hunger level ({@code 0} = completely full, {@code 100} = starving).
     *
     * @return hunger value in {@code [0, 100]}
     */
    public int getHunger() {
        return hunger;
    }

    /**
     * Returns current happiness level ({@code 0} = miserable, {@code 100} = ecstatic).
     *
     * @return happiness value in {@code [0, 100]}
     */
    public int getHappiness() {
        return happiness;
    }

    /**
     * Returns current energy level ({@code 0} = exhausted, {@code 100} = fully rested).
     *
     * @return energy value in {@code [0, 100]}
     */
    public int getEnergy() {
        return energy;
    }

    /**
     * Feeds the pet, reducing hunger and slightly improving happiness.
     *
     * @return summary message describing the outcome of feeding
     */
    public String feed() {
        if (isRanAway()) {
            return name + " has already run away.";
        }
        if (hunger <= 5) {
            adjustHappiness(2);
            return name + " is already full, but appreciated the snack!";
        }
        int previousHunger = hunger;
        adjustHunger(-28);
        adjustHappiness(6);
        adjustEnergy(4);
        int reduced = previousHunger - hunger;
        return name + " enjoyed the meal (-" + reduced + " hunger, +6 happiness).";
    }

    /**
     * Plays with the pet, boosting happiness at the cost of energy and hunger.
     *
     * @return summary message describing the play session
     */
    public String play() {
        if (isRanAway()) {
            return name + " has already run away.";
        }
        if (energy < 15) {
            adjustHappiness(-4);
            return name + " is too tired to play right now! Let them rest first.";
        }
        adjustHappiness(22);
        adjustEnergy(-18);
        adjustHunger(10);
        return name + " had a blast playing (+22 happiness, -18 energy, +10 hunger).";
    }

    /**
     * Lets the pet rest, restoring energy while slowly increasing hunger.
     *
     * @return summary message describing the rest period
     */
    public String rest() {
        if (isRanAway()) {
            return name + " has already run away.";
        }
        if (energy >= 95) {
            return name + " is already bursting with energy!";
        }
        int previousEnergy = energy;
        adjustEnergy(30);
        adjustHunger(6);
        adjustHappiness(3);
        int gained = energy - previousEnergy;
        return name + " took a peaceful nap (+" + gained + " energy).";
    }

    /**
     * Advances the simulation by one time unit, applying natural stat decay.
     *
     * <p>Hunger increases over time, energy gradually drains, and happiness drops
     * faster if the pet is hungry or exhausted.</p>
     */
    public void tick() {
        if (isRanAway()) {
            return;
        }
        adjustHunger(getHungerDecayRate());
        adjustEnergy(-getEnergyDecayRate());

        int happinessLoss = getHappinessDecayRate();
        if (hunger >= 75) {
            happinessLoss += 5;
        }
        if (energy <= 20) {
            happinessLoss += 3;
        }
        adjustHappiness(-happinessLoss);
    }

    /**
     * Evaluates and returns the pet's current {@link PetState}.
     *
     * @return current derived state
     */
    public PetState getState() {
        if (hunger >= MAX_STAT || happiness <= MIN_STAT) {
            return PetState.RAN_AWAY;
        }
        if (hunger >= 70) {
            return PetState.HUNGRY;
        }
        if (energy <= 25) {
            return PetState.TIRED;
        }
        if (happiness <= 35) {
            return PetState.SAD;
        }
        if (happiness >= 75 && hunger <= 35 && energy >= 60) {
            return PetState.HAPPY;
        }
        return PetState.NEUTRAL;
    }

    /**
     * Checks whether the pet has reached the {@link PetState#RAN_AWAY} state.
     *
     * @return {@code true} if the pet ran away
     */
    public boolean isRanAway() {
        return getState() == PetState.RAN_AWAY;
    }

    /**
     * Produces a species-specific reaction line reflecting the pet's current state.
     *
     * @return expressive reaction text
     */
    public abstract String react();

    /**
     * Produces species-specific ASCII artwork reflecting the pet's current state.
     *
     * @return multi-line ASCII illustration
     */
    public abstract String getAsciiArt();

    /**
     * Returns the display name of the pet's species (e.g., {@code "Dog"}).
     *
     * @return species name
     */
    public abstract String getSpecies();

    /**
     * Hook allowing subclasses to customize per-tick hunger increase.
     *
     * @return hunger points added per tick
     */
    protected int getHungerDecayRate() {
        return 5;
    }

    /**
     * Hook allowing subclasses to customize per-tick energy drain.
     *
     * @return energy points drained per tick
     */
    protected int getEnergyDecayRate() {
        return 4;
    }

    /**
     * Hook allowing subclasses to customize baseline per-tick happiness drain.
     *
     * @return happiness points drained per tick
     */
    protected int getHappinessDecayRate() {
        return 3;
    }

    /**
     * Safely adjusts hunger while maintaining {@code [MIN_STAT, MAX_STAT]} bounds.
     *
     * @param delta signed change to apply
     */
    protected final void adjustHunger(int delta) {
        this.hunger = clamp(this.hunger + delta);
    }

    /**
     * Safely adjusts happiness while maintaining {@code [MIN_STAT, MAX_STAT]} bounds.
     *
     * @param delta signed change to apply
     */
    protected final void adjustHappiness(int delta) {
        this.happiness = clamp(this.happiness + delta);
    }

    /**
     * Safely adjusts energy while maintaining {@code [MIN_STAT, MAX_STAT]} bounds.
     *
     * @param delta signed change to apply
     */
    protected final void adjustEnergy(int delta) {
        this.energy = clamp(this.energy + delta);
    }

    private int clamp(int value) {
        return Math.max(MIN_STAT, Math.min(MAX_STAT, value));
    }
}
