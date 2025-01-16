package net.minecraft.nord.pylon.backend.data.template;

import com.mongodb.client.model.UpdateManyModel;
import org.bson.Document;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public interface EntityTemplate<T> {

    T save(T object);

    void delete(T object);

    void update(T object, String field);

    void startExpiration(T object);

    void cancelExpiration(T object);

    default T of(UUID id) {
        return of(id, false);
    }

    T of(UUID id, boolean save);

    T of(String name);

    List<T> list();

    default List<T> filteredList(Predicate<T> filter) {
        return list().stream().filter(filter).collect(Collectors.toList());
    }

    void bulkWrite(List<UpdateManyModel<Document>> modelList);

    Collection<T> ranking(String field, int limit);
}