import java.io.File;
import java.io.FileWriter;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class Misc {
    public static long twitterToUnix(String twitterDateFormat){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss Z yyyy")
                .withLocale(java.util.Locale.ENGLISH);
        ZonedDateTime zonedDateTime = ZonedDateTime.parse(twitterDateFormat, formatter);

        return zonedDateTime.toEpochSecond();
    }
}
