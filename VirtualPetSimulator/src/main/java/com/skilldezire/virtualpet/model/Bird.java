package com.skilldezire.virtualpet.model;

/**
 * Concrete {@link Pet} representing a lively, musical Bird.
 *
 * <p>Demonstrates <strong>Inheritance</strong> and <strong>Polymorphism</strong>
 * with avian reactions, ASCII poses, and energetic songbird traits.</p>
 */
public class Bird extends Pet {

    /**
     * Adopts a new Bird with the given name.
     *
     * @param name pet's name
     */
    public Bird(String name) {
        super(name);
    }

    @Override
    public String getSpecies() {
        return "Bird";
    }

    /**
     * Birds love tasty seeds and feel cheered up quickly after a meal.
     *
     * @return outcome message for feeding
     */
    @Override
    public String feed() {
        if (isRanAway()) {
            return getName() + " has already run away.";
        }
        if (getHunger() <= 5) {
            adjustHappiness(3);
            return getName() + " chirped happily — crop is already full!";
        }
        int before = getHunger();
        adjustHunger(-26);
        adjustHappiness(9);
        adjustEnergy(5);
        int reduced = before - getHunger();
        return getName() + " pecked at fresh millet seeds (-" + reduced + " hunger, +9 happiness).";
    }

    @Override
    protected int getHappinessDecayRate() {
        return 4;
    }

    @Override
    public String react() {
        switch (getState()) {
            case HAPPY:
                return "Tweet-tweet! " + getName() + " flutters and whistles a cheerful melody!";
            case HUNGRY:
                return "Cheep! " + getName() + " taps the seed dish impatiently with their beak.";
            case TIRED:
                return "*Soft peep* " + getName() + " fluffs into a tiny round featherball on the perch.";
            case SAD:
                return "Chirp... " + getName() + " sits quietly without singing a single note.";
            case RAN_AWAY:
                return getName() + " spotted an open window and soared high into the sky.";
            case NEUTRAL:
            default:
                return "Chirp! " + getName() + " hops from perch to perch, ruffling bright feathers.";
        }
    }

    @Override
    public String getAsciiArt() {
        switch (getState()) {
            case HAPPY:
                return ""
                        + "    \\  _  /\n"
                        + "     (o>o)   ♪\n"
                        + "   //(   )\\\\\n"
                        + "     ==\"==\n"
                        + "    -------";
            case HUNGRY:
                return ""
                        + "      ___\n"
                        + "     (o> )\n"
                        + "     (   )>  !\n"
                        + "     ==\"==\n"
                        + "    [Seed?]\n"
                        + "    -------";
            case TIRED:
                return ""
                        + "       z Z\n"
                        + "      ___\n"
                        + "     (-_-)\n"
                        + "    ((   ))\n"
                        + "     ==\"==\n"
                        + "    -------";
            case SAD:
                return ""
                        + "      ___\n"
                        + "     (;_;)\n"
                        + "     (   )\n"
                        + "     ==\"==\n"
                        + "    -------";
            case RAN_AWAY:
                return ""
                        + "      \\   /\n"
                        + "       \\ /\n"
                        + "    ~ ~ ~ ~ ~ (flown away)\n"
                        + "    ---------";
            case NEUTRAL:
            default:
                return ""
                        + "      ___\n"
                        + "     (o> )\n"
                        + "    /(   )\\\n"
                        + "     ==\"==\n"
                        + "    -------";
        }
    }
}
