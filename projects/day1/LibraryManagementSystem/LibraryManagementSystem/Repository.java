import java.io.Serializable;
import java.util.Collection;
import java.util.Map;

public class Repository<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Map<Integer, T> items;

    public Repository(Map<Integer, T> items) {
        this.items = items;
    }

    public boolean add(int id, T item) {
        return items.putIfAbsent(id, item) == null;
    }

    public T findById(int id) {
        return items.get(id);
    }

    public T remove(int id) {
        return items.remove(id);
    }

    public Collection<T> getAll() {
        return items.values();
    }
}
