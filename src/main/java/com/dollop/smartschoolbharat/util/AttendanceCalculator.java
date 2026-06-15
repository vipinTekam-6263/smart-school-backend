package com.dollop.smartschoolbharat.util;

public class AttendanceCalculator {

    private AttendanceCalculator() {
        // utility class
    }

    public static double calculatePercentage(
            long present,
            long late,
            long halfDay,
            long absent) {

        long totalDays = present + late + halfDay + absent;

        if (totalDays == 0) {
            return 0.0;
        }

        double presentScore =
                (present * 1.0)
              + (late * 1.0)
              + (halfDay * 0.5);

        return Math.round(
                (presentScore / totalDays) * 100 * 100.0
        ) / 100.0;
    }
}
