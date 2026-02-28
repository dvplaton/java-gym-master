package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {

    private HashMap<DayOfWeek, TreeMap<TimeOfDay, List<TrainingSession>>> timetable = new HashMap<>();

    public void addNewTrainingSession(TrainingSession trainingSession) {
        //сохраняем занятие в расписании
        DayOfWeek sessionDay = trainingSession.getDayOfWeek();
        TimeOfDay sessionTime = trainingSession.getTimeOfDay();
        if (!timetable.containsKey(sessionDay)) {
            List<TrainingSession> sessionsAtTime = new ArrayList<>();
            sessionsAtTime.add(trainingSession);
            TreeMap<TimeOfDay, List<TrainingSession>> dayMap = new TreeMap<>();
            dayMap.put(sessionTime, sessionsAtTime);
            timetable.put(sessionDay, dayMap);
        } else {
            if (!timetable.get(sessionDay).containsKey(sessionTime)) {
                List<TrainingSession> sessions = new ArrayList<>();
                sessions.add(trainingSession);
                timetable.get(sessionDay).put(sessionTime, sessions);
            } else {
                timetable.get(sessionDay).get(sessionTime).add(trainingSession);
            }
        }
    }

    public Map<TimeOfDay, List<TrainingSession>> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        TreeMap<TimeOfDay, List<TrainingSession>> dayMap = timetable.get(dayOfWeek);
        return dayMap == null ? Collections.emptyNavigableMap() : Collections.unmodifiableNavigableMap(dayMap);

    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        TreeMap<TimeOfDay, List<TrainingSession>> dayMap = timetable.get(dayOfWeek);
        if (dayMap == null) return Collections.emptyList();

        List<TrainingSession> sessions = dayMap.get(timeOfDay);
        return sessions == null ? Collections.emptyList() : Collections.unmodifiableList(sessions);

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
