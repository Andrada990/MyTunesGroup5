package dk.sea.mytunesgroup5.Util;

public class TimeFormatter {
    public static int toSeconds(String duration) {
        if (duration == null || duration.isBlank()) return 0;
        try {
                int total = 0;
                for (String part : duration.trim().split(":")) {
                    total = total * 60 + Integer.parseInt(part);
                }
                return total;
        } catch (NumberFormatException e) {
                return 0;
            }
        }

    public static String format(int totalSeconds){
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%02d:%02d", minutes, seconds);
    }

}



