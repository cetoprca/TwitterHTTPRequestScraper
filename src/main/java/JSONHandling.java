import org.bson.Document;
import org.json.JSONObject;

import javax.print.Doc;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JSONHandling {
    public static List<Document> getTweetsData(String fullJson){
        List<Document> entries = getEntries(fullJson);
        List<Document> tweetsData = new ArrayList<>();

        for (Document entry : entries){
            if (entry.get("entryId").toString().contains("tweet")){
                Document tweetData = entry.getEmbedded(Arrays.asList("content", "itemContent", "tweet_results", "result", "legacy"), Document.class);
                tweetData.put("views", entry.getEmbedded(Arrays.asList("content", "itemContent", "tweet_results", "result", "views", "count"), String.class));
                tweetsData.add(tweetData);
             }
        }

        return tweetsData;
    }

    public static Document getUserData(String fullJson){
        List<Document> entries = getEntries(fullJson);

        for (Document entry : entries){
            if (entry.get("entryId").toString().contains("tweet")){
                return entry.getEmbedded(Arrays.asList("content", "itemContent", "tweet_results", "result", "core", "user_results", "result"), Document.class);
            }
        }

        return null;
    }

    private static List<Document> getEntries(String fullJson){
        Document docFullJson = Document.parse(fullJson);

        Document instructionTag = docFullJson.getEmbedded(Arrays.asList("data", "search_by_raw_query", "search_timeline", "timeline"), Document.class);

        List<Document> instructions = instructionTag.getList("instructions", Document.class);

        Document instruction = instructions.getFirst();

        return instruction.getList("entries", Document.class);
    }
}
