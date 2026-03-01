package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;

public class TimetableTest {

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        //Проверить, что за понедельник вернулось одно занятие
        Map<TimeOfDay, List<TrainingSession>> monday = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        Assertions.assertEquals(1, monday.size(), "В понедельник должен быть 1 слот времени");
        Assertions.assertTrue(monday.containsKey(new TimeOfDay(13, 0)));
        Assertions.assertEquals(1, monday.get(new TimeOfDay(13, 0)).size(), "В 13:00 должно быть 1 занятие");
        Assertions.assertSame(singleTrainingSession, monday.get(new TimeOfDay(13, 0)).get(0));

        //Проверить, что за вторник не вернулось занятий
        Map<TimeOfDay, List<TrainingSession>> tuesday = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        Assertions.assertNotNull(tuesday);
        Assertions.assertTrue(tuesday.isEmpty(), "Во вторник не должно быть занятий");
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();

        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        TrainingSession thursdayAdultTrainingSession = new TrainingSession(groupAdult, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(20, 0));

        timetable.addNewTrainingSession(thursdayAdultTrainingSession);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        TrainingSession mondayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession thursdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(13, 0));
        TrainingSession saturdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.SATURDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);

        // Проверить, что за понедельник вернулось одно занятие
        Map<TimeOfDay, List<TrainingSession>> monday = timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        Assertions.assertEquals(1, monday.size(), "В понедельник должен быть 1 слот времени");
        Assertions.assertTrue(monday.containsKey(new TimeOfDay(13, 0)));
        Assertions.assertEquals(1, monday.get(new TimeOfDay(13, 0)).size());
        Assertions.assertSame(mondayChildTrainingSession, monday.get(new TimeOfDay(13, 0)).get(0));

        // Проверить, что за четверг вернулось два занятия в правильном порядке: сначала в 13:00, потом в 20:00
        Map<TimeOfDay, List<TrainingSession>> thursday = timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);
        Assertions.assertEquals(2, thursday.size(), "В четверг должно быть 2 слота времени");

        Iterator<Map.Entry<TimeOfDay, List<TrainingSession>>> it = thursday.entrySet().iterator();

        Map.Entry<TimeOfDay, List<TrainingSession>> first = it.next();
        Assertions.assertEquals(new TimeOfDay(13, 0), first.getKey(), "Первым временем в четверг должно быть 13:00");
        Assertions.assertEquals(1, first.getValue().size());
        Assertions.assertSame(thursdayChildTrainingSession, first.getValue().get(0));

        Map.Entry<TimeOfDay, List<TrainingSession>> second = it.next();
        Assertions.assertEquals(new TimeOfDay(20, 0), second.getKey(), "Вторым временем в четверг должно быть 20:00");
        Assertions.assertEquals(1, second.getValue().size());
        Assertions.assertSame(thursdayAdultTrainingSession, second.getValue().get(0));

        Assertions.assertFalse(it.hasNext(), "В четверг должно быть ровно 2 слота времени");

        // Проверить, что за вторник не вернулось занятий
        Map<TimeOfDay, List<TrainingSession>> tuesday = timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);
        Assertions.assertNotNull(tuesday);
        Assertions.assertTrue(tuesday.isEmpty(), "Во вторник не должно быть занятий");
    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        //Проверить, что за понедельник в 13:00 вернулось одно занятие
        List<TrainingSession> monday1300 = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        Assertions.assertNotNull(monday1300);
        Assertions.assertEquals(1, monday1300.size());
        Assertions.assertSame(singleTrainingSession, monday1300.get(0));

        //Проверить, что за понедельник в 14:00 не вернулось занятий
        List<TrainingSession> monday1400 = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(14, 0));
        Assertions.assertNotNull(monday1400);
        Assertions.assertTrue(monday1400.isEmpty(), "В 14:00 в понедельник занятий быть не должно");
    }

    @Test
    void testGetTrainingSessionsForDayAndTimeMultipleSessionsSameTime() {
        Timetable timetable = new Timetable();

        TimeOfDay time = new TimeOfDay(13, 0);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);

        Coach coach1 = new Coach("Васильев", "Николай", "Сергеевич");
        Coach coach2 = new Coach("Петров", "Пётр", "Петрович");

        TrainingSession s1 = new TrainingSession(groupChild, coach1, DayOfWeek.MONDAY, time);
        TrainingSession s2 = new TrainingSession(groupAdult, coach2, DayOfWeek.MONDAY, time);

        timetable.addNewTrainingSession(s1);
        timetable.addNewTrainingSession(s2);

        List<TrainingSession> sessions = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        Assertions.assertNotNull(sessions);
        Assertions.assertEquals(2, sessions.size(), "В понедельник в 13:00 должно быть 2 занятия");
        Assertions.assertTrue(sessions.contains(s1), "Должно содержать первое занятие");
        Assertions.assertTrue(sessions.contains(s2), "Должно содержать второе занятие");
    }

    // ---------- tests for getCountByCoaches() ----------

    @Test
    void testGetCountByCoachesEmptyTimetable() {
        Timetable timetable = new Timetable();

        Map<Coach, Integer> result = timetable.getCountByCoaches();

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty(), "Для пустого расписания результат должен быть пустым");
    }

    @Test
    void testGetCountByCoachesSingleCoachMultipleSessions() {
        Timetable timetable = new Timetable();

        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        Group group = new Group("Акробатика для детей", Age.CHILD, 60);

        timetable.addNewTrainingSession(new TrainingSession(group, coach, DayOfWeek.MONDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, coach, DayOfWeek.WEDNESDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, coach, DayOfWeek.FRIDAY, new TimeOfDay(10, 0)));

        Map<Coach, Integer> result = timetable.getCountByCoaches();

        Assertions.assertEquals(1, result.size(), "Должен быть один тренер в результате");
        Assertions.assertTrue(result.containsKey(coach));
        Assertions.assertEquals(3, result.get(coach));
    }

    @Test
    void testGetCountByCoachesMultipleCoachesOrderedDesc() {
        Timetable timetable = new Timetable();

        Coach coachA = new Coach("Иванов", "Иван", "Иванович");       // 3 занятия
        Coach coachB = new Coach("Петров", "Пётр", "Петрович");       // 1 занятие
        Coach coachC = new Coach("Сидоров", "Сидор", "Сидорович");    // 2 занятия

        Group group = new Group("Акробатика", Age.ADULT, 60);

        // coachA: 3
        timetable.addNewTrainingSession(new TrainingSession(group, coachA, DayOfWeek.MONDAY, new TimeOfDay(9, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, coachA, DayOfWeek.TUESDAY, new TimeOfDay(9, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, coachA, DayOfWeek.WEDNESDAY, new TimeOfDay(9, 0)));

        // coachC: 2
        timetable.addNewTrainingSession(new TrainingSession(group, coachC, DayOfWeek.THURSDAY, new TimeOfDay(9, 0)));
        timetable.addNewTrainingSession(new TrainingSession(group, coachC, DayOfWeek.FRIDAY, new TimeOfDay(9, 0)));

        // coachB: 1
        timetable.addNewTrainingSession(new TrainingSession(group, coachB, DayOfWeek.SATURDAY, new TimeOfDay(9, 0)));

        Map<Coach, Integer> result = timetable.getCountByCoaches();

        Assertions.assertEquals(3, result.size());
        Assertions.assertEquals(3, result.get(coachA));
        Assertions.assertEquals(2, result.get(coachC));
        Assertions.assertEquals(1, result.get(coachB));

        // Проверяем порядок: A (3), C (2), B (1)
        Iterator<Map.Entry<Coach, Integer>> it = result.entrySet().iterator();
        Map.Entry<Coach, Integer> first = it.next();
        Map.Entry<Coach, Integer> second = it.next();
        Map.Entry<Coach, Integer> third = it.next();

        Assertions.assertEquals(coachA, first.getKey());
        Assertions.assertEquals(3, first.getValue());

        Assertions.assertEquals(coachC, second.getKey());
        Assertions.assertEquals(2, second.getValue());

        Assertions.assertEquals(coachB, third.getKey());
        Assertions.assertEquals(1, third.getValue());
    }
}
