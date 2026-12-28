package jake2.game.core;

import jake2.game.GameExportsImpl;
import jake2.game.SubgameEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

/*
 *
 * EntityRegistry
 * Where all Entity contains!
 *
 */

public class EntityRegistry {
    private static final Map<String, BiFunction<SubgameEntity, GameExportsImpl, BaseEntity>> factories = new HashMap<>();

    public static void register(String className, BiFunction<SubgameEntity, GameExportsImpl, BaseEntity> factory){
        factories.put(className, factory);
    }

    public static boolean spawn(String className, SubgameEntity edict, GameExportsImpl game){
        boolean result = false;
        BiFunction<SubgameEntity, GameExportsImpl, BaseEntity> factory = factories.get(className);
        if (factory != null) {
            BaseEntity entity = factory.apply(edict, game);
            entity.spawn();
            result = true;
        }
        return result;
    }

    public static boolean has(String className){
        return factories.containsKey(className);
    }

    /**
     * Rebuild the logic wrapper for an edict restored from a save file, without a full spawn.
     */
    public static boolean restore(String className, SubgameEntity edict, GameExportsImpl game){
        BiFunction<SubgameEntity, GameExportsImpl, BaseEntity> factory = factories.get(className);
        if (factory != null) {
            BaseEntity entity = factory.apply(edict, game);
            entity.restore();
            return true;
        }
        return false;
    }

}
