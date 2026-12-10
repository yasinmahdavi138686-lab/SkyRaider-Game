package skyraid.world;

import skyraid.entities.Entity;

import skyraid.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * GENERICS: a type-safe container for any kind of Entity.
 * EntityGroup<Enemy> can only hold enemies, EntityGroup<Bullet> only bullets...
 * New objects wait in "pending" so we never modify the list while looping over it.
 */
public class EntityGroup<T extends Entity> implements Iterable<T> {

    private final List<T> items = new ArrayList<>();
    private final List<T> pending = new ArrayList<>();

    public void add(T entity) {
        pending.add(entity);
    }

    public void updateAll(double dt, World world) {
        items.addAll(pending);
        pending.clear();
        for (T e : items) {
            if (e.isAlive()) e.update(dt, world); // POLYMORPHISM in action
        }
    }

    public void renderAll(Graphics2D g) {
        for (T e : items) {
            if (e.isAlive()) e.render(g);
        }
    }

    public void removeDead() {
        items.removeIf(e -> !e.isAlive());
    }

    public int countAlive() {
        int n = pending.size();
        for (T e : items) if (e.isAlive()) n++;
        return n;
    }

    @Override
    public Iterator<T> iterator() {
        return items.iterator();
    }
}
