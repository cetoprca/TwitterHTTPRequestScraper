import net.lightbody.bmp.BrowserMobProxy;
import net.lightbody.bmp.BrowserMobProxyServer;
import net.lightbody.bmp.client.ClientUtil;
import net.lightbody.bmp.core.har.HarEntry;
import net.lightbody.bmp.proxy.CaptureType;
import org.bson.Document;
import org.openqa.selenium.*;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Main {
    public static int tweetsProcessed = 0;
    public static long startTime = System.currentTimeMillis();
    public static void main(String[] args) throws InterruptedException {
        Thread.sleep(1000);
        String user = "shirotakani";
        String url = "https://x.com/search?q=(from%3A" + user + ")&src=typed_query&f=live";
        List<String> botCredentials = List.of("scraperkuro@gmail.com", "KuroScraper", "scraperkuro");

        boolean processFromHistory = true;

        if (processFromHistory){
            List<File> dirs = Arrays.stream(new File("src/main/resources/history").listFiles()).toList();
            for (int i = 0; i < dirs.size(); i++){
                System.out.println("Procesando peticiones de la carpeta " + dirs.get(i).getName());
                Misc.processFromHistory(dirs.get(i).getName());
            }
            return;
        }

        BrowserMobProxy proxy = new BrowserMobProxyServer();
        proxy.start(0);
        proxy.enableHarCaptureTypes(CaptureType.REQUEST_CONTENT, CaptureType.RESPONSE_CONTENT);

        Proxy seleniumProxy = ClientUtil.createSeleniumProxy(proxy);
        WebDriver driver = Driver.createDriver(true, seleniumProxy);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        proxy.newHar("twitter");

        driver.get("https://www.x.com/login");

        Thread.sleep(2000);

        try {
            System.out.println("Iniciando sesion: email");
            WebElement usernameInput = driver.findElement(By.name("text"));
            usernameInput.sendKeys(botCredentials.getFirst());
            usernameInput.sendKeys(Keys.ENTER);
            Thread.sleep(1000);

            System.out.println("Iniciando sesion: nombre");
            WebElement verifyInput = driver.findElement(By.name("text"));
            verifyInput.sendKeys(botCredentials.get(1));
            verifyInput.sendKeys(Keys.ENTER);
            Thread.sleep(1000);

            System.out.println("Iniciando sesion: contraseña");
            WebElement passwordInput = driver.findElement(By.name("password"));
            passwordInput.sendKeys(botCredentials.get(2));
            passwordInput.sendKeys(Keys.ENTER);

            Thread.sleep(3000);

            WebElement cookiesButton = driver.findElement(By.xpath("//button//span[contains(text(), 'Refuse non-essential cookies')]"));
            cookiesButton.click();

            System.out.println("Conectando a busqueda avanzada");
            driver.get(url);

            Thread.sleep(2000);

            System.out.println("Haciendo scroll en la pagina");
            int times = 0;
            int tries = 0;
            try {
                while (tries < 4){
                    Long oldHeight = (Long) js.executeScript("return document.body.scrollHeight;");
                    ((JavascriptExecutor) driver).executeScript("window.scrollBy(0,document.body.scrollHeight)");
                    Thread.sleep(500);
                    Long newHeight = (Long) js.executeScript("return document.body.scrollHeight;");

                    System.out.println("Diferencia en altura: " + (newHeight - oldHeight) + " " + newHeight + " " + oldHeight);

                    if (newHeight - oldHeight == 0){
                        tries++;
                        System.out.println("La altura la pagina no ha cambiado, reintentando");
                    }else{
                        times++;
                        System.out.println("Scroleado " + times + " veces");
                    }
                }
            }catch (Exception _){}

            System.out.println("Fin del scroleao");
            List<HarEntry> harList = proxy.getHar().getLog().getEntries().stream().filter(e -> {
                        String requestUrl = e.getRequest().getUrl();

                        return requestUrl.contains("x.com/i/api/graphql/") && requestUrl.contains("SearchTimeline");
                    }
            ).toList();

            System.out.println("Procesando respuestas obtenidas");
            for (int i = 0; i < harList.size(); i++) {
                String response = harList.get(i).getResponse().getContent().getText();
                Misc.export(response, i);
                if (Objects.equals(response, "Rate limit exceeded")){
                    manageTweets(Document.parse(harList.get(i).getResponse().getContent().getText()).toJson());
                }
                System.out.println("Se han procesado " + tweetsProcessed + " tweets");
            }
        } catch (InterruptedException e) {
            System.out.println("Ha ocurrido un error durante el funcionamiento del programa");
            driver.close();
            proxy.stop();
            throw new RuntimeException(e);
        }
        System.out.println("Fin del procesamiento");

        System.out.println("Saliendo del programa");
        driver.quit();
        proxy.stop();
    }

    public static boolean manageTweets(String jsontext){
        try {
            Document userData = JSONHandling.getUserData(jsontext);
            String userId = userData.get("rest_id").toString();
            Document core = (Document) userData.get("core");
            core.put("unix_date", Misc.twitterToUnix(core.get("created_at").toString()));
            core.remove("created_at");
            userData.remove("__typename");
            userData.remove("affiliates_highlighted_label");

            List<Document> tweetsData = JSONHandling.getTweetsData(jsontext);
            System.out.println("Obtenidos " + tweetsData.size() + " tweets");
            for (Document tweet : tweetsData){
                //Convertir formato de fecha de twitter a unix
                tweet.put("unix_date", Misc.twitterToUnix(tweet.get("created_at").toString()));

                //Borrar campos que no me interesan
                tweet.remove("created_at");
                tweet.remove("favorited");
                tweet.remove("retweeted");
                tweet.remove("bookmarked");
                tweet.remove("user_id_str");
            }

            System.out.println("Enviando datos de tweets y datos de usuario a mongo");
            MongoDB.sendToMongo("localhost:27017", "twitter", "users", List.of(userData), true);
            MongoDB.sendToMongo("localhost:27017", "twitter", userId, tweetsData, true);
        }catch (Exception e){
            System.out.println("Error durante las operaciones a los tweets");
            System.out.println(e.getMessage());
            return false;
        }

        return true;
    }
}
