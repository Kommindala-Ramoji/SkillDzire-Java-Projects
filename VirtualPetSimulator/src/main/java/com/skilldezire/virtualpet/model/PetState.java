package com.skilldezire.virtualpet.model;

/**
 * Represents the emotional and physical condition of a virtual pet.
 *
 * <p>States are derived dynamically from the pet's encapsulated attributes
 * (hunger, happiness, and energy) and drive both UI status badges and
 * polymorphic pet reactions.</p>
 */
public enum PetState {

    HAPPY("Happy", "Thriving, cheerful, and full of life."),
    NEUTRAL("Neutral", "Calm and content, ready for your company."),
    HUNGRY("Hungry", "Stomach is rumbling — time for a meal!"),
    SAD("Sad", "Feeling lonely and neglected. Needs playtime."),
    TIRED("Tired", "Low on energy and ready for a cozy nap."),
    RAN_AWAY("Ran Away", "Too neglected to stay and wandered off.");

    private final String displayName;
    private final String description;

    PetState(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Returns a human-readable label for this state.
     *
     * @return formatted state label
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns a short narrative description of this state.
     *
     * @return state description
     */
    public String getDescription() {
        return description;
    }
}
