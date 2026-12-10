package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> dict;

    public MyDictionary() {
        this.dict = new HashMap<>();
    }

    @Override
    public boolean isDefined(K key) {
        return dict.containsKey(key);
    }

    @Override
    public V lookup(K key) throws ADTException {
        if (!dict.containsKey(key)) {
            throw new ADTException("Key does not exist");
        }
        return dict.get(key);
    }

    @Override
    public void put(K key, V value) {
        dict.put(key, value);
    }

    @Override
    public void update(K key, V value) throws ADTException {
        if (!dict.containsKey(key)) {
            throw new ADTException("Key does not exist");
        }
        dict.put(key, value);
    }

    @Override
    public void remove(K key) throws ADTException {
        if (!dict.containsKey(key)) {
            throw new ADTException("Key does not exist");
        }
        dict.remove(key);
    }

    @Override
    public Map<K, V> toMap() {
        return Map.copyOf(dict);
    }

    @Override
    public String toString() {
        return dict.toString();
    }

    @Override
    public IDictionary<K, V> copy() {
        MyDictionary<K, V> newDictionary = new MyDictionary<>();
        newDictionary.dict.putAll(this.dict);
        return newDictionary;
    }
}