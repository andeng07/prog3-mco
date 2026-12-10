package ph.edu.dlsu.kiosk.persistence;

import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.menu.Ingredient;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public class IngredientRepository {

    private Connection connection;

    public IngredientRepository(Connection connection){
        this.connection = connection;
    }

    private final List<Ingredient> ingredients = new ArrayList<>();

    public List<Ingredient> getIngredients() {
        return ingredients.stream().map(Ingredient::new).toList();
    }

    public Optional<Ingredient> getIngredient(Id<Ingredient, Integer> id) {
        return ingredients.stream()
                .filter(it -> it.getId().equals(id))
                .map(Ingredient::new)
                .findFirst();
    }

    public boolean save(Ingredient ingredient) {
        IntStream.range(0, ingredients.size())
                .filter(it -> ingredients.get(it).equals(ingredient))
                .findFirst()
                .ifPresentOrElse(it -> ingredients.set(it, ingredient), () -> ingredients.add(ingredient));

        return true;
    }

    public boolean delete(Id<Ingredient, Integer> id) {
        return ingredients.removeIf(it -> it.getId().equals(id));
    }

    public boolean exists(Ingredient ingredient) {
        return ingredients.stream().anyMatch(it -> it.equals(ingredient));
    }
}
