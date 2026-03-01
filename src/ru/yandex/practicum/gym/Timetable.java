package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {

    private HashMap<DayOfWeek, TreeMap<TimeOfDay, List<TrainingSession>>> timetable = new HashMap<>();

    public void addNewTrainingSession(TrainingSession trainingSession) {
        //сохраняем занятие в расписании
        timetable
                .computeIfAbsent(trainingSession.getDayOfWeek(), d -> new TreeMap<>())
                .computeIfAbsent(trainingSession.getTimeOfDay(), t -> new ArrayList<>())
                .add(trainingSession);
    }

    public Map<TimeOfDay, List<TrainingSession>> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        TreeMap<TimeOfDay, List<TrainingSession>> dayMap = timetable.get(dayOfWeek);
        if (dayMap == null) return Collections.emptyNavigableMap();

        NavigableMap<TimeOfDay, List<TrainingSession>> copy = new TreeMap<>();
        for (Map.Entry<TimeOfDay, List<TrainingSession>> e : dayMap.entrySet()) {
            copy.put(e.getKey(), List.copyOf(e.getValue()));
        }
        return Collections.unmodifiableNavigableMap(copy);
    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        TreeMap<TimeOfDay, List<TrainingSession>> dayMap = timetable.get(dayOfWeek);
        if (dayMap == null) return Collections.emptyList();

        List<TrainingSession> sessions = dayMap.get(timeOfDay);
        return sessions == null ? Collections.emptyList() : List.copyOf(sessions);
    }

    public Map<Coach, Integer> getCountByCoaches() {
        Map<Coach, Integer> counts = new HashMap<>();

        for (Map<TimeOfDay, List<TrainingSession>> dayMap : timetable.values()) {
            for (List<TrainingSession> sessionsAtTime : dayMap.values()) {
                for (TrainingSession session : sessionsAtTime) {
                    counts.merge(session.getCoach(), 1, Integer::sum);
                }
            }
        }

        List<Map.Entry<Coach, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue())); // по убыванию

        Map<Coach, Integer> ordered = new LinkedHashMap<>();
        for (Map.Entry<Coach, Integer> e : entries) {
            ordered.put(e.getKey(), e.getValue());
        }
        return ordered;
    }
}
