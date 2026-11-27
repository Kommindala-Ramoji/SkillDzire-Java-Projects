package com.skilldezire.virtualpet.model;

/**
 * Concrete {@link Pet} representing a playful, loyal Dog.
 *
 * <p>Demonstrates <strong>Inheritance</strong> by reusing core vital management
 * from {@link Pet} and <strong>Polymorphism</strong> by overriding {@link #react()},
 * {@link #getAsciiArt()}, and species-specific decay/play characteristics.</p>
 */
public class Dog extends Pet {

    /**
     * Adopts a new Dog with the given name.
     *
     * @param name pet's name
     */
    public Dog(String name) {
        super(name);
    }

    @Override
    public String getSpecies() {
        return "Dog";
    }

    /**
     * Dogs gain an extra burst of joy from interactive play.
     *
     * @return outcome message for the play session
     */
    @Override
    public String play() {
        if (isRanAway()) {
            return getName() + " has already run away.";
        }
        if (getEnergy() < 15) {
            adjustHappiness(-4);
            return getName() + " flops onto the floor — too sleepy to chase the ball!";
        }
        adjustHappiness(26);
        adjustEnergy(-20);
        adjustHunger(11);
        return getName() + " fetched the ball with boundless joy (+26 happiness, -20 energy, +11 hunger).";
    }

    @Override
    protected int getHungerDecayRate() {
        return 6;
    }

    @Override
    public String react() {
        switch (getState()) {
            case HAPPY:
                return "Woof! " + getName() + " is wagging their tail at turbo speed!";
            case HUNGRY:
                return "Arf... " + getName() + " nudges the empty food bowl toward you.";
            case TIRED:
                return "*Yawn* " + getName() + " curls up on the rug with heavy eyelids.";
            case SAD:
                return "*Whimper* " + getName() + " rests their chin on your shoe, hoping to play.";
            case RAN_AWAY:
                return getName() + " slipped under the garden gate in search of a kinder home.";
            case NEUTRAL:
            default:
                return "Woof? " + getName() + " tilts their head curiously, ears perked up.";
        }
    }

    @Override
    public String getAsciiArt() {
        switch (getState()) {
            case HAPPY:
                return ""
                        + "    / \\__\n"
                        + "   (    @\\___   *\n"
                        + "   /         O  * Wag!\n"
                        + "  /   (_____/\n"
                        + " /_____/   U\n"
                        + "   ^^   ^^";
            case HUNGRY:
                return ""
                        + "    / \\__\n"
                        + "   (    o\\___\n"
                        + "   /         O\n"
                        + "  /   (_____/   [Empty Bowl]\n"
                        + " /_____/   |\n"
                        + "   ||   ||";
            case TIRED:
                return ""
                        + "         z Z z\n"
                        + "    / \\__\n"
                        + "   (    -\\___\n"
                        + "   /         o\n"
                        + "  /___(_____/\n"
                        + "  ~~~~~~~~~~~";
            case SAD:
                return ""
                        + "    / \\__\n"
                        + "   (    ;\\___\n"
                        + "   /         o\n"
                        + "  /   (_____/\n"
                        + " /_____/   \n"
                        + "   ..   ..";
            case RAN_AWAY:
                return ""
                        + "   .  .  .  .\n"
                        + "     (pawprints fading)\n"
                        + "   ~ ~ ~ ~ ~ ~ ~";
            case NEUTRAL:
            default:
                return ""
                        + "    / \\__\n"
                        + "   (    ^\\___\n"
                        + "   /         O\n"
                        + "  /   (_____/\n"
                        + " /_____/   |\n"
                        + "   ||   ||";
        }
    }
}
