package game.recipes;

public abstract class Recipe {
    private final String name;

    protected Recipe(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
