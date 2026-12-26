package jake2.game.core;

import jake2.game.SubgameEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/*
 *
 * EntityRegistry
 * Where all Entity contains!
 *
 */

public class EntityRegistry {
    private static final Map<String, Function<SubgameEntity, BaseEntity>> factories = new HashMap<>();

    public static void register(String className, Function<SubgameEntity, BaseEntity> factory){
        factories.put(className, factory);
    }

    public static boolean spawn(String className, SubgameEntity edict){
        boolean result = false;
        Function<SubgameEntity, BaseEntity> factory = factories.get(className);
        if (factory != null) {
            BaseEntity entity = factory.apply(edict);
            entity.spawn();
            result = true;
        }
        return result;
    }

    public static boolean has(String className){
        return factories.containsKey(className);
    }
}
