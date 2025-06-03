import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class Misc {
    public static long twitterToUnix(String twitterDateFormat){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss Z yyyy")
                .withLocale(java.util.Locale.ENGLISH);
        ZonedDateTime zonedDateTime = ZonedDateTime.parse(twitterDateFormat, formatter);

        return zonedDateTime.toEpochSecond();
    }

    public static void export(String text, int id){
        try {
            if (!Files.exists(Path.of("src/main/resources/history/" + Main.startTime))){
                Files.createDirectory(Path.of("src/main/resources/history/" + Main.startTime));
            }
            File file = new File("src/main/resources/history/" + Main.startTime + "/Petition" + id + ".json");
            FileWriter fileWriter = new FileWriter(file.getAbsoluteFile());

            fileWriter.write(text);
            fileWriter.close();
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    public static void processFromHistory(String history){
        try {
            List<File> files = Arrays.stream(new File("src/main/resources/history/" + history).listFiles()).toList();
            Scanner scanner = null;

            for (File file : files){
                scanner = new Scanner(file);
                String fileContent = scanner.nextLine().replace("\r\n", "");
                if (!Objects.equals(fileContent, "Rate limit exceeded")){
                    Main.manageTweets(fileContent);
                }
                System.out.println(Main.tweetsProcessed);
            }

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
