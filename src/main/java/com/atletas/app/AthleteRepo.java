package com.atletas.app;
import java.util.List;
public interface AthleteRepo {
    java.util.List<Athlete> findAll();
    Athlete save(Athlete a);
    boolean deleteById(int id);
}
