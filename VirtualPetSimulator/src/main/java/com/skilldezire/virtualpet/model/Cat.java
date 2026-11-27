package com.skilldezire.virtualpet.model;

/**
 * Concrete {@link Pet} representing an independent yet affectionate Cat.
 *
 * <p>Demonstrates <strong>Inheritance</strong> and <strong>Polymorphism</strong>
 * with feline-specific reactions, ASCII expressions, and restful napping efficiency.</p>
 */
public class Cat extends Pet {

    /**
     * Adopts a new Cat with the given name.
     *
     * @param name pet's name
     */
    public Cat(String name) {
        super(name);
    }

    @Override
    public String getSpecies() {
        return "Cat";
    }

    /**
     * Cats are expert nappers and recover slightly more energy when resting.
     *
     * @return outcome message for the rest period
     */
    @Override
    public String rest() {
        if (isRanAway()) {
            return getName() + " has already run away.";
        }
        if (getEnergy() >= 95) {
            return getName() + " stretches gracefully — already wide awake!";
        }
        int before = getEnergy();
        adjustEnergy(36);
        adjustHunger(5);
        adjustHappiness(4);
        int gained = getEnergy() - before;
        return getName() + " curled into a sunlit loaf and purred asleep (+" + gained + " energy).";
    }

    @Override
    protected int getEnergyDecayRate() {
        return 3;
    }

    @Override
    public String react() {
        switch (getState()) {
            case HAPPY:
                return "Purrrr~ " + getName() + " kneads a soft blanket and blinks slowly at you.";
            case HUNGRY:
                return "Mrrrow! " + getName() + " stares pointedly at the clock and then at you.";
            case TIRED:
                return "Mew... " + getName() + " tucks paws underneath and drifts into a catnap.";
            case SAD:
                return "*Sigh* " + getName() + " sits facing the wall with a drooping tail.";
            case RAN_AWAY:
                return getName() + " leaped onto the backyard fence and vanished into the twilight.";
            case NEUTRAL:
            default:
                return "Meow. " + getName() + " grooms a whisker and observes you calmly.";
        }
    }

    @Override
    public String getAsciiArt() {
        switch (getState()) {
            case HAPPY:
                return ""
                        + "    /\\_/\\\n"
                        + "   ( ^.^ )  ~\n"
                        + "   /  w  \\ /\n"
                        + "  (       )\n"
                        + "   \"\"   \"\"";
            case HUNGRY:
                return ""
                        + "    /\\_/\\\n"
                        + "   ( O.O )\n"
                        + "   /  o  \\  !?\n"
                        + "  (       )\n"
                        + "   \"\"   \"\"";
            case TIRED:
                return ""
                        + "       z Z\n"
                        + "    /\\_/\\\n"
                        + "   ( -.- )\n"
                        + "   (  _  )__\n"
                        + "   \"\"\"\"\"\"\"\"\"";
            case SAD:
                return ""
                        + "    /\\_/\\\n"
                        + "   ( ;.; )\n"
                        + "   /  _  \\\n"
                        + "  (       )\\_\n"
                        + "   \"\"   \"\"";
            case RAN_AWAY:
                return ""
                        + "   ~  ~  ~  ~\n"
                        + "    (only a stray whisker remains)\n"
                        + "   ~  ~  ~  ~";
            case NEUTRAL:
            default:
                return ""
                        + "    /\\_/\\\n"
                        + "   ( o.o )\n"
                        + "   /  Y  \\\n"
                        + "  (       )\\\n"
                        + "   \"\"   \"\"";
        }
    }
}
