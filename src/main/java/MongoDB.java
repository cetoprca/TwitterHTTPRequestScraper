import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.List;

public class MongoDB {
    public static boolean sendToMongo(String socket, String dbName, String collName, List<Document> documents, boolean upsert){
        Document doc = null;
        try {
            MongoClient client = MongoClients.create("mongodb://" + socket);
            MongoDatabase database = client.getDatabase(dbName);
            MongoCollection<Document> collection = database.getCollection(collName);

            for (Document document : documents){
                doc = document;
                if (!collName.equals("users")){
                    Document filter = Document.parse("{id_str: '" + document.get("id_str").toString() + "'}");
                    Document result = collection.find(filter).first();
                    if (result == null){
                        System.out.println("Insertando tweet");
                        collection.insertOne(document);
                        Main.tweetsProcessed += 1;
                    }else if (upsert){
                        System.out.println("Actualizando tweet");
                        collection.deleteOne(filter);
                        collection.insertOne(document);
                        Main.tweetsProcessed += 1;
                    }
                }else {
                    Document filter = Document.parse("{rest_id: '" + document.get("rest_id").toString() + "'}");
                    Document result = collection.find(filter).first();
                    if (result == null){
                        System.out.println("Insertando usuario");
                        collection.insertOne(document);
                    }else if (upsert){
                        System.out.println("Actualizando usuario");
                        collection.deleteOne(filter);
                        collection.insertOne(document);
                    }
                }
            }
        }catch (Exception e){
            System.out.println("Error: Se ha producido un error enviando el documento a mongo");
            System.out.println(e.getMessage());
            System.out.println(doc);
            return false;
        }
        return true;
    }
}
