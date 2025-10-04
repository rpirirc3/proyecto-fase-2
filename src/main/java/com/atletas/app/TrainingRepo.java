package com.atletas.app;
public interface TrainingRepo {
    java.util.List<Training> findAll();
    java.util.List<Training> findByAthlete(int athleteId);
    Training save(Training t);
    boolean deleteById(int id);
}
