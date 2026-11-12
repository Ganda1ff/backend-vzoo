package ru.ulstu.is.server.configuration;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.ulstu.is.server.entity.*;
import ru.ulstu.is.server.repository.*;

@Component
public class BulkDataLoader implements ApplicationRunner {
    private final HabitatRepository habitats;
    private final DietRepository diets;
    private final AnimalRepository animals;

    public BulkDataLoader(HabitatRepository habitats, DietRepository diets, AnimalRepository animals) {
        this.habitats = habitats;
        this.diets = diets;
        this.animals = animals;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!args.containsOption("vzoo.bulk-count"))
            return;
        int count = Integer.parseInt(args.getOptionValues("vzoo.bulk-count").get(0));
        if (count < 1 || count > 100000)
            throw new IllegalArgumentException("bulk-count must be 1..100000");
        var habitat = habitats.findAll().stream().findFirst().orElseGet(() -> {
            HabitatEntity h = new HabitatEntity();
            h.setName("Тестовый вольер");
            h.setSquare("1000");
            h.setClimate("Умеренный");
            return habitats.save(h);
        });
        var diet = diets.findAll().stream().findFirst().orElseGet(() -> {
            DietEntity d = new DietEntity();
            d.setName("Тестовый рацион");
            return diets.save(d);
        });
        for (int start = 0; start < count; start += 500) {
            List<AnimalEntity> batch = new ArrayList<>();
            for (int i = start; i < Math.min(start + 500, count); i++) {
                AnimalEntity animal = new AnimalEntity();
                animal.setName("Тестовое животное " + i);
                animal.setDescription("Запись для проверки постраничной загрузки данных");
                animal.setImage("/images/animal1.png");
                animal.setHabitat(habitat);
                animal.setDiet(diet);
                batch.add(animal);
            }
            animals.saveAll(batch);
            animals.flush();
        }
    }
}
