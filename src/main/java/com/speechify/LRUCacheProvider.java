package com.speechify;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * Use the provided com.speechify.LRUCacheProviderTest in `src/test/java/LruCacheTest.java` to validate your
 * implementation.
 *
 * You may:
 *  - Read online API references for Java standard library or JVM collections.
 * You must not:
 *  - Read guides about how to code an LRU cache.
 */

public class LRUCacheProvider {
    public static <T> LRUCache<T> createLRUCache(CacheLimits limits) {
        //throw new UnsupportedOperationException("Implement this function");
      
        int capacity=limits !=null ? limits.getMaxItemsCount():100;
        return new LRUCacheImpl<>(capacity);
    }
         //Inner Class Implementating the LRUCache interface//

        private static class LRUCacheImpl<T>implements LRUCache<T>{
            private final Map<String,T>cache;
            public LRUCacheImpl(int capacity){
                this.cache=new LinkedHashMap<>(capacity,0.75f,true){
            protected boolean removeEldestEntry(Map.Entry<String,T>eldest){
                return size() > capacity;
            }
         };
        }

    public T get(String key){
        return cache.get(key);
    }

    public void set(String key,T value){
        cache.put(key, value);
    }

            
        }
}
